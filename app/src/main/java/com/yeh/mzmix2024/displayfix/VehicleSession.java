package com.yeh.mzmix2024.displayfix;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

// One shared vehicle connection for the whole process. The QS tile sync
// runs in a foreground service and the app UI observes the same session,
// so the tile and the app never open competing connections to the vehicle
// and opening the app mid-sync shows the live state instead of rescanning.
//
// Desired-state semantics (unchanged from v1.0.2): the tile and the in-app
// switch persist a desired state that flips immediately, connected or not.
// Sync writes that target to the vehicle and reads it back; it never reads
// the actual state and inverts it. A passive detection with no pending
// command overwrites desired, so the tile mirrors the vehicle.
final class VehicleSession implements VehicleBleClient.Listener {
    interface Observer {
        void onSessionChanged();
    }

    interface SyncCompletion {
        void onSyncFinished(boolean success);
    }

    static final class Hit {
        final BluetoothDevice device;
        final String name;
        int rssi;

        Hit(BluetoothDevice d, String n, int r) {
            device = d;
            name = n;
            rssi = r;
        }
    }

    private static VehicleSession instance;

    static synchronized VehicleSession get(Context context) {
        if (instance == null) instance = new VehicleSession(context);
        return instance;
    }

    private final Context context;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final BluetoothAdapter adapter;
    private final VehicleBleClient client;
    private final Map<String, Hit> hits = new LinkedHashMap<>();
    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private final List<SyncCompletion> completions = new CopyOnWriteArrayList<>();

    private VehicleBleClient.Identity identity;
    private boolean scanning;
    private boolean busy;
    private boolean syncing;
    private boolean selectionPending;
    private Boolean lastState;
    private String status = "请扫描并连接 Mzmix2024";
    private String deviceLabel = "未连接车辆";

    private VehicleSession(Context context) {
        this.context = context.getApplicationContext();
        BluetoothManager bm = this.context.getSystemService(BluetoothManager.class);
        adapter = bm == null ? null : bm.getAdapter();
        DisplayFixPrefs.clearLegacyKeys(this.context);
        client = new VehicleBleClient(this.context, this);
        if (DisplayFixPrefs.known(this.context)) {
            lastState = DisplayFixPrefs.enabled(this.context);
        }
    }

    // ---- observers / state accessors (main thread) ----

    void addObserver(Observer o) {
        if (!observers.contains(o)) observers.add(o);
    }

    void removeObserver(Observer o) {
        observers.remove(o);
    }

    private void notifyChanged() {
        for (Observer o : observers) o.onSessionChanged();
    }

    boolean isAuthenticated() {
        return client.isAuthenticated();
    }

    boolean isConnected() {
        return identity != null || client.isAuthenticated();
    }

    boolean isScanning() {
        return scanning;
    }

    boolean isBusy() {
        return busy;
    }

    boolean isSyncing() {
        return syncing;
    }

    boolean hasIdentity() {
        return identity != null;
    }

    boolean selectionPending() {
        return selectionPending;
    }

    String status() {
        return status;
    }

    String deviceLabel() {
        return deviceLabel;
    }

    List<Hit> hits() {
        List<Hit> list = new ArrayList<>(hits.values());
        list.sort(Comparator.comparingInt((Hit h) -> h.rssi).reversed());
        return list;
    }

    boolean hasBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= 31) {
            return context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)
                    == PackageManager.PERMISSION_GRANTED
                    && context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    boolean bluetoothEnabled() {
        return adapter != null && adapter.isEnabled();
    }

    private void setStatus(String s) {
        status = s;
        notifyChanged();
    }

    private void setPhase(String phase) {
        DisplayFixPrefs.setPhase(context, phase);
        notifyChanged();
    }

    // ---- entry points ----

    // Sync the latest desired state to the vehicle. Safe to call while a
    // flow is already running: the running flow re-checks the newest
    // desired at each step, so taps during scanning/pairing/writing are
    // never dropped and never start a second scan or connection.
    void syncDesired(SyncCompletion completion) {
        if (completion != null) completions.add(completion);
        if (syncing) {
            setStatus("已记录开关状态，当前操作结束后继续同步");
            return;
        }
        syncing = true;
        if (!hasBluetoothPermissions()) {
            setPhase("无蓝牙权限 · 打开 App 处理");
            setStatus("无蓝牙权限，请打开 App 授予权限后重试");
            finishSync(false);
            return;
        }
        if (!bluetoothEnabled()) {
            setPhase("蓝牙未开启 · 打开 App 处理");
            setStatus("蓝牙未开启，请打开 App 开启蓝牙后重试");
            finishSync(false);
            return;
        }
        if (client.isAuthenticated()) {
            if (!busy) {
                if (DisplayFixPrefs.desiredKnown(context)) {
                    applyToggle(DisplayFixPrefs.desired(context));
                } else {
                    readState();
                }
            }
            // busy: the running read/write completion re-checks pending.
            return;
        }
        if (identity != null) {
            if (!busy) doPair();
            return;
        }
        if (selectionPending && !hits.isEmpty()) {
            selectionPending = false;
            connect(hits().get(0));
            return;
        }
        if (scanning) return;
        startScan();
    }

    void toggleFromApp(boolean checked) {
        DisplayFixPrefs.setDesired(context, checked);
        setPhase(checked ? "已开启 · 待同步" : "已关闭 · 待同步");
        notifyChanged();
        syncDesired(null);
    }

    // Manual app flow: scan and let the user pick when several vehicles
    // answer. Returns false when the activity must handle permission or
    // Bluetooth-off UI first.
    boolean manualScan() {
        if (syncing || scanning || busy || isConnected()) return true;
        if (!hasBluetoothPermissions() || !bluetoothEnabled()) return false;
        startScan();
        return true;
    }

    void connectHit(Hit hit) {
        selectionPending = false;
        connect(hit);
    }

    void pairManual() {
        if (identity == null || busy || client.isAuthenticated()) return;
        doPair();
    }

    void disconnectManual() {
        client.disconnect();
    }

    private void finishSync(boolean success) {
        syncing = false;
        List<SyncCompletion> done = new ArrayList<>(completions);
        completions.clear();
        for (SyncCompletion c : done) c.onSyncFinished(success);
        notifyChanged();
    }

    // ---- scan ----

    private void startScan() {
        if (adapter == null) {
            setPhase("无可用蓝牙 · 打开 App 处理");
            setStatus("此设备没有可用蓝牙");
            if (syncing) finishSync(false);
            return;
        }
        if (scanning) return;
        hits.clear();
        selectionPending = false;
        scanning = true;
        setPhase("扫描中");
        setStatus("扫描中，请让车辆仪表保持通电…");
        try {
            adapter.getBluetoothLeScanner().startScan(null,
                    new ScanSettings.Builder()
                            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),
                    scanCallback);
        } catch (SecurityException e) {
            scanning = false;
            setPhase("无蓝牙权限 · 打开 App 处理");
            setStatus("蓝牙扫描权限被系统拒绝，请打开 App 处理");
            if (syncing) finishSync(false);
            notifyChanged();
            return;
        }
        handler.postDelayed(this::finishScan, 8000);
    }

    private final ScanCallback scanCallback = new ScanCallback() {
        @Override
        public void onScanResult(int type, ScanResult result) {
            String name = result.getScanRecord() == null ? null
                    : result.getScanRecord().getDeviceName();
            if (name == null) {
                try {
                    name = result.getDevice().getName();
                } catch (SecurityException ignored) {
                }
            }
            if (name == null) return;
            name = name.trim();
            // Only Mzmix2024: advertised serial prefix 0WDA, exclude the
            // navigation endpoint.
            if (name.startsWith("NBNavi")) return;
            if (!name.matches("^0WDA[A-Z0-9]{10}$")) return;
            String addr = result.getDevice().getAddress();
            Hit old = hits.get(addr);
            if (old == null) hits.put(addr, new Hit(result.getDevice(), name, result.getRssi()));
            else old.rssi = Math.max(old.rssi, result.getRssi());
        }

        @Override
        public void onScanFailed(int errorCode) {
            handler.post(() -> {
                scanning = false;
                setPhase("扫描失败 · 待同步");
                setStatus("BLE 扫描失败，错误码：" + errorCode);
                if (syncing) finishSync(false);
                notifyChanged();
            });
        }
    };

    private void finishScan() {
        if (!scanning) return;
        scanning = false;
        try {
            adapter.getBluetoothLeScanner().stopScan(scanCallback);
        } catch (Exception ignored) {
        }
        if (hits.isEmpty()) {
            setPhase(DisplayFixPrefs.pending(context) ? "未发现车辆 · 待同步" : "未发现车辆");
            setStatus(DisplayFixPrefs.pending(context)
                    ? "未发现 Mzmix2024，开关状态已保留，待同步"
                    : "未发现 Mzmix2024，请靠近车辆后重试");
            if (syncing) finishSync(false);
            notifyChanged();
            return;
        }
        List<Hit> list = hits();
        if (list.size() == 1 || syncing) {
            connect(list.get(0));
            return;
        }
        selectionPending = true;
        setStatus("发现多辆 Mzmix2024，请选择");
        notifyChanged();
    }

    private void connect(Hit hit) {
        identity = null;
        lastState = null;
        deviceLabel = "MzMix 2024";
        setPhase("连接中");
        setStatus("正在连接…");
        client.connect(hit.device, hit.name);
    }

    // ---- pair / read / write ----

    private void doPair() {
        busy = true;
        setPhase("请按车辆按键确认");
        setStatus("正在配对，请按车辆按键确认…");
        client.pair(identity).whenComplete((key, error) -> handler.post(() -> {
            busy = false;
            if (error != null) {
                setPhase("配对失败 · 待同步");
                setStatus("配对失败，开关状态已保留，待同步：" + safe(error));
                if (syncing) finishSync(false);
                notifyChanged();
                return;
            }
            setStatus("配对及认证成功");
            notifyChanged();
            readState();
        }));
    }

    private void readState() {
        if (!client.isAuthenticated() || busy) return;
        busy = true;
        setPhase("同步中");
        setStatus("正在读取修复状态…");
        client.readDisplayCap().whenComplete((enabled, error) -> handler.post(() -> {
            busy = false;
            if (error != null) {
                // No actual state detected: keep desired/pending as-is.
                setPhase(DisplayFixPrefs.pending(context) ? "同步失败 · 待同步" : "读取失败");
                setStatus(DisplayFixPrefs.pending(context)
                        ? "未检测到车辆状态，开关状态已保留，待同步"
                        : "未收到回执，请确认车辆支持此功能后重试");
                if (syncing) finishSync(false);
                notifyChanged();
                return;
            }
            lastState = enabled;
            // Pushes the detected state to the tile. Without a pending
            // command this also overwrites desired, so a manual connection
            // showing on makes the tile on, and off makes it off.
            DisplayFixPrefs.saveState(context, enabled);
            if (DisplayFixPrefs.pending(context)) {
                notifyChanged();
                applyToggle(DisplayFixPrefs.desired(context));
                return;
            }
            setPhase(enabled ? "已开启 · 无上限" : "已关闭 · 25上限");
            setStatus(enabled ? "修复已开启 · 无显示上限" : "修复已关闭 · 最高 25 km/h");
            if (syncing) finishSync(true);
            notifyChanged();
        }));
    }

    private void applyToggle(boolean target) {
        busy = true;
        setPhase("同步中");
        setStatus(target ? "正在开启并回读确认…" : "正在关闭并回读确认…");
        client.setDisplayCap(target).whenComplete((actual, error) -> handler.post(() -> {
            busy = false;
            if (error != null) {
                boolean latest = DisplayFixPrefs.desired(context);
                if (DisplayFixPrefs.pending(context) && latest != target
                        && lastState != null && latest != lastState
                        && client.isAuthenticated()) {
                    // Tapped again mid-write: sync the newest target.
                    notifyChanged();
                    applyToggle(latest);
                    return;
                }
                if (lastState != null) {
                    // Actual state is known, so the tile falls back to it
                    // instead of showing a target that never landed.
                    DisplayFixPrefs.failSyncToActual(context, lastState);
                    setPhase("同步失败");
                    setStatus("同步失败，车辆当前实际" + (lastState ? "已开启" : "已关闭")
                            + "，可再点磁贴重试");
                } else {
                    setPhase("同步失败 · 待同步");
                    setStatus("同步失败，开关状态已保留，待同步");
                }
                if (syncing) finishSync(false);
                notifyChanged();
                return;
            }
            lastState = actual;
            DisplayFixPrefs.saveState(context, actual);
            if (DisplayFixPrefs.pending(context) && client.isAuthenticated()) {
                // Desired changed while writing: keep syncing the latest.
                notifyChanged();
                applyToggle(DisplayFixPrefs.desired(context));
                return;
            }
            setPhase(actual ? "已开启 · 无上限" : "已关闭 · 25上限");
            setStatus(actual ? "修复已开启 · 无显示上限（已回读确认）"
                    : "修复已关闭 · 最高 25 km/h（已回读确认）");
            if (syncing) finishSync(true);
            notifyChanged();
        }));
    }

    private static String safe(Throwable t) {
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
    }

    // ---- VehicleBleClient.Listener ----

    @Override
    public void onStatus(String message) {
        handler.post(() -> {
            // Keep the pairing prompt phase while waiting for the vehicle
            // button; other client status lines are informational only.
            if (!syncing) setStatus(message);
        });
    }

    @Override
    public void onLog(String message) {
    }

    @Override
    public void onIdentity(VehicleBleClient.Identity id) {
        handler.post(() -> {
            if (id.serial == null || !id.serial.startsWith("0WDA")) {
                setPhase("非 Mzmix2024 · 待同步");
                setStatus("该车辆不是 Mzmix2024，已拒绝连接");
                client.disconnect();
                if (syncing) finishSync(false);
                return;
            }
            identity = id;
            deviceLabel = "MzMix 2024 · SN ****" + id.serial.substring(id.serial.length() - 4);
            if (syncing) {
                notifyChanged();
                doPair();
            } else {
                setStatus("请点击“配对认证”完成连接");
                notifyChanged();
            }
        });
    }

    @Override
    public void onAuthenticated() {
        handler.post(() -> {
            if (busy) return;
            setStatus("认证成功，已就绪");
            readState();
        });
    }

    @Override
    public void onDisconnected(String reason) {
        handler.post(() -> {
            identity = null;
            busy = false;
            scanning = false;
            selectionPending = false;
            deviceLabel = "未连接车辆";
            if (syncing) {
                setPhase(DisplayFixPrefs.pending(context) ? "连接断开 · 待同步" : "连接断开");
                setStatus(reason);
                finishSync(false);
            } else {
                setStatus(reason);
            }
            notifyChanged();
        });
    }
}
