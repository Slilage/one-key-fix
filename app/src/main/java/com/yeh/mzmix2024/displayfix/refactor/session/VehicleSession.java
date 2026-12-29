package com.yeh.mzmix2024.displayfix.refactor.session;
import com.yeh.mzmix2024.displayfix.refactor.ble.BlePermissions;
import com.yeh.mzmix2024.displayfix.refactor.ble.GattClient;
import com.yeh.mzmix2024.displayfix.refactor.ble.VehicleHit;
import com.yeh.mzmix2024.displayfix.refactor.ble.VehicleScanner;
import com.yeh.mzmix2024.displayfix.refactor.data.VehicleMemory;
import com.yeh.mzmix2024.displayfix.refactor.data.StateStore;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;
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
public final class VehicleSession implements GattClient.Listener {
    public interface Observer {
        void onSessionChanged();
    }

    public interface SyncCompletion {
        void onSyncFinished(boolean success);
    }

    private static VehicleSession instance;

    public static synchronized VehicleSession get(Context context) {
        if (instance == null) instance = new VehicleSession(context);
        return instance;
    }

    private final Context context;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final BluetoothAdapter adapter;
    private final GattClient client;
    private final VehicleScanner scanner;
    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private final List<SyncCompletion> completions = new CopyOnWriteArrayList<>();

    private GattClient.Identity identity;
    private boolean scanning;
    private boolean busy;
    private boolean syncing;
    private boolean selectionPending;
    private Boolean lastState;
    private String currentAddress;
    private String currentName;
    private boolean directAttempt;
    private boolean directFallbackUsed;
    private boolean scanFinishScheduled;
    private boolean ignoreNextDisconnect;
    private final Runnable finishScanRunnable = this::finishScan;
    private final Runnable directTimeoutRunnable = this::directConnectTimeout;
    private SessionState state = SessionState.IDLE;
    private String status = "请扫描并连接 Mzmix2024";
    private String deviceLabel = "未连接车辆";

    private VehicleSession(Context context) {
        this.context = context.getApplicationContext();
        BluetoothManager bm = this.context.getSystemService(BluetoothManager.class);
        adapter = bm == null ? null : bm.getAdapter();
        StateStore.clearLegacyKeys(this.context);
        client = new GattClient(this.context, this);
        scanner = new VehicleScanner(new VehicleScanner.Listener() {
            @Override public void onVehicleSeen(String address) {
                handler.post(() -> VehicleSession.this.onVehicleSeen(address));
            }
            @Override public void onScanFailed(int errorCode) {
                handler.post(() -> {
                    scanning = false;
                    state = SessionState.IDLE;
                    setPhase("扫描失败 · 待同步");
                    setStatus("BLE 扫描失败，错误码：" + errorCode);
                    if (syncing) finishSync(false);
                    notifyChanged();
                });
            }
        });
        if (StateStore.known(this.context)) {
            lastState = StateStore.enabled(this.context);
        }
    }

    // ---- observers / state accessors (main thread) ----

    public void addObserver(Observer o) {
        if (!observers.contains(o)) observers.add(o);
    }

    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    private void notifyChanged() {
        for (Observer o : observers) o.onSessionChanged();
    }

    public boolean isAuthenticated() {
        return client.isAuthenticated();
    }

    public boolean isConnected() {
        return identity != null || client.isAuthenticated();
    }

    public boolean isScanning() {
        return scanning;
    }

    public boolean isBusy() {
        return busy;
    }

    public boolean isSyncing() {
        return syncing;
    }

    public boolean hasIdentity() {
        return identity != null;
    }

    public boolean selectionPending() {
        return selectionPending;
    }

    public String status() {
        return status;
    }

    public String deviceLabel() {
        return deviceLabel;
    }

    public List<VehicleHit> hits() { return scanner.sorted(); }
    public SessionState state() { return state; }

    public boolean hasBluetoothPermissions() {
        return BlePermissions.has(context);
    }

    public boolean bluetoothEnabled() {
        return adapter != null && adapter.isEnabled();
    }

    private void setStatus(String s) {
        status = s;
        notifyChanged();
    }

    private void setPhase(String phase) {
        StateStore.setPhase(context, phase);
        notifyChanged();
    }

    // ---- entry points ----

    // Sync the latest desired state to the vehicle. Safe to call while a
    // flow is already running: the running flow re-checks the newest
    // desired at each step, so taps during scanning/pairing/writing are
    // never dropped and never start a second scan or connection.
    public void syncDesired(SyncCompletion completion) {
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
                if (StateStore.desiredKnown(context)) {
                    applyToggle(StateStore.desired(context));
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
        if (selectionPending && !scanner.isEmpty()) {
            selectionPending = false;
            connect(hits().get(0));
            return;
        }
        if (scanning) return;
        if (tryDirectConnect()) return;
        startScan();
    }

    // Fastest path: reconnect straight to the last identified vehicle,
    // skipping the scan entirely. Only the address/name are remembered;
    // pairing is still fresh every time. Any failure before identity
    // falls back to a normal scan once per sync.
    private boolean tryDirectConnect() {
        if (directFallbackUsed || adapter == null) return false;
        String address = VehicleMemory.address(context);
        String name = VehicleMemory.name(context);
        if (address == null || name == null) return false;
        BluetoothDevice device;
        try {
            device = adapter.getRemoteDevice(address);
        } catch (IllegalArgumentException e) {
            VehicleMemory.clear(context);
            return false;
        }
        directAttempt = true;
        setPhase("直连中");
        setStatus("正在直连上次车辆…");
        connect(new VehicleHit(device, name, 0));
        // Vehicle off / out of range: don't hang on autoConnect-style
        // waiting, fall back to scanning quickly.
        handler.postDelayed(directTimeoutRunnable, 4000);
        return true;
    }

    private void directConnectTimeout() {
        if (!directAttempt || identity != null || client.isAuthenticated()) return;
        directAttempt = false;
        directFallbackUsed = true;
        ignoreNextDisconnect = true;
        client.disconnect();
        if (syncing && !scanning) startScan();
    }

    public void toggleFromApp(boolean checked) {
        StateStore.setDesired(context, checked);
        setPhase(checked ? "已开启 · 待同步" : "已关闭 · 待同步");
        notifyChanged();
        syncDesired(null);
    }

    // Manual app flow: scan and let the user pick when several vehicles
    // answer. Returns false when the activity must handle permission or
    // Bluetooth-off UI first.
    public boolean manualScan() {
        if (syncing || scanning || busy || isConnected()) return true;
        if (!hasBluetoothPermissions() || !bluetoothEnabled()) return false;
        startScan();
        return true;
    }

    public void connectHit(VehicleHit hit) {
        selectionPending = false;
        connect(hit);
    }

    public void pairManual() {
        if (identity == null || busy || client.isAuthenticated()) return;
        doPair();
    }

    public void disconnectManual() {
        client.disconnect();
    }

    private void finishSync(boolean success) {
        state = SessionState.IDLE;
        syncing = false;
        directAttempt = false;
        directFallbackUsed = false;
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
        scanner.clear();
        selectionPending = false;
        scanFinishScheduled = false;
        scanning = true;
        setPhase("扫描中");
        setStatus("扫描中，请让车辆仪表保持通电…");
        state = SessionState.SCANNING;
        try {
            scanner.start(adapter);
        } catch (SecurityException e) {
            scanning = false;
            setPhase("无蓝牙权限 · 打开 App 处理");
            setStatus("蓝牙扫描权限被系统拒绝，请打开 App 处理");
            if (syncing) finishSync(false);
            notifyChanged();
            return;
        }
        handler.postDelayed(finishScanRunnable, 8000);
    }

    // Scan-to-connect: never wait out the full scan window once the
    // vehicle is seen. Sync (tile/app switch) connects to the first hit
    // immediately, preferring the remembered vehicle if it is the one
    // seen; manual scan collects briefly so several vehicles can be
    // picked from, then finishes.
    private void onVehicleSeen(String addr) {
        if (!scanning) return;
        if (syncing) {
            String remembered = VehicleMemory.address(context);
            if (remembered != null && !remembered.equals(addr)
                    && !scanner.contains(remembered)) {
                // Another vehicle answered first; give the remembered
                // one a brief chance to appear before connecting.
                if (!scanFinishScheduled) {
                    scanFinishScheduled = true;
                    handler.postDelayed(finishScanRunnable, 600);
                }
                return;
            }
            VehicleHit hit = scanner.get(addr);
            if (hit != null) {
                stopScan();
                connect(hit);
            }
            return;
        }
        if (!scanFinishScheduled) {
            scanFinishScheduled = true;
            handler.postDelayed(finishScanRunnable, 1200);
        }
        notifyChanged();
    }

    private void stopScan() {
        scanning = false;
        handler.removeCallbacks(finishScanRunnable);
        if (adapter != null) scanner.stop(adapter);
    }

    private void finishScan() {
        if (!scanning) return;
        stopScan();
        if (scanner.isEmpty()) {
            setPhase(StateStore.pending(context) ? "未发现车辆 · 待同步" : "未发现车辆");
            setStatus(StateStore.pending(context)
                    ? "未发现 Mzmix2024，开关状态已保留，待同步"
                    : "未发现 Mzmix2024，请靠近车辆后重试");
            if (syncing) finishSync(false);
            notifyChanged();
            return;
        }
        List<VehicleHit> list = hits();
        if (list.size() == 1 || syncing) {
            connect(list.get(0));
            return;
        }
        selectionPending = true;
        setStatus("发现多辆 Mzmix2024，请选择");
        notifyChanged();
    }

    private void connect(VehicleHit hit) {
        currentAddress = hit.device.getAddress();
        currentName = hit.name;
        identity = null;
        lastState = null;
        state = SessionState.CONNECTING;
        deviceLabel = "MzMix 2024";
        setPhase("连接中");
        setStatus("正在连接…");
        client.connect(hit.device, hit.name);
    }

    // ---- pair / read / write ----

    private void doPair() {
        state = SessionState.PAIRING;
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
            // Skip the pre-read when a target is pending: write + readback
            // inside setDisplayCap confirms the result in one round trip
            // less. No pending command: read to mirror the vehicle.
            if (SyncCoordinator.afterPair(StateStore.pending(context),
                    StateStore.desiredKnown(context))
                    == SyncCoordinator.Next.APPLY_DESIRED) {
                applyToggle(StateStore.desired(context));
            } else {
                readState();
            }
        }));
    }

    private void readState() {
        if (!client.isAuthenticated() || busy) return;
        state = SessionState.SYNCING;
        busy = true;
        setPhase("同步中");
        setStatus("正在读取修复状态…");
        client.readDisplayCap().whenComplete((enabled, error) -> handler.post(() -> {
            busy = false;
            if (error != null) {
                // No actual state detected: keep desired/pending as-is.
                setPhase(StateStore.pending(context) ? "同步失败 · 待同步" : "读取失败");
                setStatus(StateStore.pending(context)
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
            StateStore.saveState(context, enabled);
            if (StateStore.pending(context)) {
                notifyChanged();
                applyToggle(StateStore.desired(context));
                return;
            }
            setPhase(enabled ? "已开启 · 无上限" : "已关闭 · 25上限");
            setStatus(enabled ? "修复已开启 · 无显示上限" : "修复已关闭 · 最高 25 km/h");
            if (syncing) finishSync(true);
            notifyChanged();
        }));
    }

    private void applyToggle(boolean target) {
        state = SessionState.SYNCING;
        busy = true;
        setPhase("同步中");
        setStatus(target ? "正在开启并回读确认…" : "正在关闭并回读确认…");
        client.setDisplayCap(target).whenComplete((actual, error) -> handler.post(() -> {
            busy = false;
            if (error != null) {
                boolean latest = StateStore.desired(context);
                if (StateStore.pending(context) && latest != target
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
                    StateStore.failSyncToActual(context, lastState);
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
            StateStore.saveState(context, actual);
            if (StateStore.pending(context) && client.isAuthenticated()) {
                // Desired changed while writing: keep syncing the latest.
                notifyChanged();
                applyToggle(StateStore.desired(context));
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

    // ---- GattClient.Listener ----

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
    public void onIdentity(GattClient.Identity id) {
        handler.post(() -> {
            directAttempt = false;
            if (id.serial == null || !id.serial.startsWith("0WDA")) {
                VehicleMemory.clear(context);
                setPhase("非 Mzmix2024 · 待同步");
                setStatus("该车辆不是 Mzmix2024，已拒绝连接");
                client.disconnect();
                if (syncing) finishSync(false);
                return;
            }
            identity = id;
            VehicleMemory.save(context, currentAddress, currentName);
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
            if (ignoreNextDisconnect) {
                ignoreNextDisconnect = false;
                return;
            }
            identity = null;
            busy = false;
            scanning = false;
            selectionPending = false;
            deviceLabel = "未连接车辆";
            if (directAttempt && syncing && !directFallbackUsed) {
                // Remembered vehicle unreachable: scan instead of failing.
                directAttempt = false;
                directFallbackUsed = true;
                startScan();
                notifyChanged();
                return;
            }
            directAttempt = false;
            if (syncing) {
                setPhase(StateStore.pending(context) ? "连接断开 · 待同步" : "连接断开");
                setStatus(reason);
                finishSync(false);
            } else {
                setStatus(reason);
            }
            notifyChanged();
        });
    }
}
