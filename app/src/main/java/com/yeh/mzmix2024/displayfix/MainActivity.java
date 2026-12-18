package com.yeh.mzmix2024.displayfix;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.animation.ValueAnimator;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MainActivity extends Activity implements VehicleBleClient.Listener {
    private static final int REQ_PERM = 1;
    private static final int REQ_BT = 2;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, Hit> hits = new LinkedHashMap<>();
    private BluetoothAdapter adapter;
    private VehicleBleClient client;
    private boolean syncRequested;
    private VehicleBleClient.Identity identity;
    private String selectedAddress;
    private String selectedName;
    private boolean scanning;
    private boolean busy;
    private Boolean lastState;

    private TextView statusView;
    private TextView deviceView;
    private ToggleView toggleSwitch;
    private TextView stateCapsule;
    private TextView heroState;
    private TextView heroSub;
    private boolean suppressSwitch;
    private LinearLayout scanButton;
    private LinearLayout pairButton;
    private LinearLayout disconnectButton;

    private static final class Hit {
        final BluetoothDevice device; final String name; int rssi;
        Hit(BluetoothDevice d, String n, int r) { device = d; name = n; rssi = r; }
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BluetoothManager bm = getSystemService(BluetoothManager.class);
        adapter = bm == null ? null : bm.getAdapter();
        DisplayFixPrefs.clearLegacyKeys(this);
        client = new VehicleBleClient(this, this);
        buildUi();
        refresh();
        if (DisplayFixPrefs.known(this)) {
            lastState = DisplayFixPrefs.enabled(this);
            renderState();
        }
        handleSyncIntent(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleSyncIntent(intent);
    }

    // QS tile entry: the tile already flipped and persisted the desired
    // state before opening the app. Here we only sync that target to the
    // vehicle; we never read the actual state and invert it.
    private void handleSyncIntent(Intent intent) {
        if (intent == null || (!intent.getBooleanExtra("sync_desired", false)
                && !intent.getBooleanExtra("auto_toggle", false))) return;
        intent.removeExtra("sync_desired");
        intent.removeExtra("auto_toggle");
        syncRequested = true;
        renderState();
        attemptSync();
    }

    // Sync the latest desired state. Taps that arrive while busy or scanning
    // only update desired/pending in prefs; the running flow re-checks the
    // latest desired when it finishes, so no tap is dropped.
    private void attemptSync() {
        if (busy || scanning) {
            status("已记录开关状态，当前操作结束后继续同步");
            renderState();
            return;
        }
        if (client.isAuthenticated()) {
            // Write the target and read it back even if the last known state
            // already matches, so the tile ends on a freshly detected state.
            if (DisplayFixPrefs.desiredKnown(this)) {
                applyToggle(DisplayFixPrefs.desired(this));
            } else {
                readState();
            }
            return;
        }
        if (identity != null) {
            status("正在配对，请按车辆按键确认…");
            doPair();
            return;
        }
        status("正在扫描车辆…");
        startScan();
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radius)); return g;
    }
    private TextView text(String t, int size, int color, boolean bold) {
        TextView v = new TextView(this); v.setText(t); v.setTextSize(size <= 12 ? size + 3 : size <= 15 ? size + 2 : size);
        v.setTextColor(color); if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setLineSpacing(dp(3), 1f); return v;
    }
    private LinearLayout card(int color) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(rounded(color, 36));
        c.setPadding(dp(22), dp(20), dp(22), dp(20));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(16)); c.setLayoutParams(lp);
        return c;
    }
    private TextView badge(String symbol, int bg, int fg, int sizeDp, int textSize) {
        TextView b = text(symbol, textSize, fg, true);
        b.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL); g.setColor(bg);
        b.setBackground(g);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return b;
    }
    private LinearLayout button(String label, String symbol, int bg, int fg) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(6), dp(8), dp(6), dp(8));
        row.setBackground(rounded(Color.TRANSPARENT, 28));
        row.setClickable(true); row.setFocusable(true);
        row.addView(badge(symbol, bg, Color.WHITE, 42, 17));
        TextView t = text(label, 16, fg, false);
        t.setPadding(dp(14), 0, 0, 0);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(t);
        row.addView(text("›", 22, Color.rgb(199,199,204), false));
        row.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(62)));
        return row;
    }
    private View divider() {
        View v = new View(this); v.setBackgroundColor(Color.rgb(232, 232, 237));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)/2));
        lp.setMargins(dp(4), 0, dp(4), 0); v.setLayoutParams(lp); return v;
    }
    // iOS-style switch
    final class ToggleView extends View {
        private boolean checked; private float pos;
        java.util.function.Consumer<Boolean> listener;
        ToggleView() { super(MainActivity.this); setClickable(true);
            setOnClickListener(v -> { if (isEnabled() && listener != null) listener.accept(!checked); }); }
        void setChecked(boolean c) { checked = c;
            ValueAnimator a = ValueAnimator.ofFloat(pos, c ? 1f : 0f);
            a.setDuration(220); a.addUpdateListener(x -> { pos = (float) x.getAnimatedValue(); invalidate(); });
            a.start(); }
        boolean isChecked() { return checked; }
        @Override protected void onDraw(Canvas cv) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            int on = Color.rgb(52, 199, 123), off = Color.rgb(220, 222, 228);
            int r1=(int)(Color.red(off)+(Color.red(on)-Color.red(off))*pos);
            int g1=(int)(Color.green(off)+(Color.green(on)-Color.green(off))*pos);
            int b1=(int)(Color.blue(off)+(Color.blue(on)-Color.blue(off))*pos);
            p.setColor(isEnabled() ? Color.rgb(r1,g1,b1) : Color.rgb(225,227,232));
            float h = getHeight(), w = getWidth();
            cv.drawRoundRect(0, 0, w, h, h/2, h/2, p);
            float knob = h - dp(6);
            float x = dp(3) + pos * (w - knob - dp(6));
            p.setColor(Color.WHITE);
            cv.drawCircle(x + knob/2, h/2, knob/2, p);
        }
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.rgb(238,243,248), Color.rgb(247,247,250), Color.rgb(255,255,255)});
        scroll.setBackground(bg);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(56), dp(22), dp(32));
        scroll.addView(root);

        TextView capsule = text("  MZMIX 2024 ONLY  ", 11, Color.rgb(10,132,255), true);
        capsule.setBackground(rounded(Color.argb(28,10,132,255), 999));
        capsule.setPadding(dp(10), dp(5), dp(10), dp(5));
        LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(-2,-2);
        capsule.setLayoutParams(capLp); root.addView(capsule);

        TextView title = text("显示修复", 38, Color.rgb(20,20,24), true);
        title.setPadding(0, dp(14), 0, dp(4)); root.addView(title);
        TextView sub = text("修复仪表 25 显示漏洞\n开启后取消 25 km/h 显示上限，车辆重启后关闭", 15, Color.rgb(110,110,118), false);
        sub.setPadding(0, 0, 0, dp(24)); root.addView(sub);

        // Hero card with integrated toggle
        LinearLayout hero = card(Color.WHITE);
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(18,24,38), Color.rgb(16,94,90), Color.rgb(14,159,138)});
        heroBg.setCornerRadius(dp(40)); hero.setBackground(heroBg);
        hero.setPadding(dp(24), dp(24), dp(24), dp(24));
        LinearLayout heroTop = new LinearLayout(this);
        heroTop.setOrientation(LinearLayout.HORIZONTAL);
        heroTop.setGravity(Gravity.CENTER_VERTICAL);
        heroTop.addView(badge("25", Color.argb(55,255,255,255), Color.WHITE, 52, 16));
        TextView heroLabel = text("一键 25 km/h", 13, Color.argb(210,255,255,255), true);
        heroLabel.setPadding(dp(14), 0, 0, 0);
        heroTop.addView(heroLabel);
        hero.addView(heroTop);
        heroState = text("状态未知", 27, Color.WHITE, true);
        heroState.setPadding(0, dp(8), 0, dp(4)); hero.addView(heroState);
        heroSub = text("连接车辆后自动读取当前状态", 14, Color.argb(190,255,255,255), false);
        hero.addView(heroSub);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(20), 0, 0);
        stateCapsule = text("  未连接  ", 12, Color.WHITE, true);
        stateCapsule.setBackground(rounded(Color.argb(45,255,255,255), 999));
        stateCapsule.setPadding(dp(10), dp(5), dp(10), dp(5));
        row.addView(stateCapsule);
        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f)); row.addView(spacer);
        toggleSwitch = new ToggleView();
        toggleSwitch.setLayoutParams(new LinearLayout.LayoutParams(dp(72), dp(44)));
        toggleSwitch.listener = checked -> {
            // The switch works disconnected too: record the target first,
            // then scan/pair/write to sync it.
            DisplayFixPrefs.setDesired(this, checked);
            syncRequested = true;
            renderState();
            attemptSync();
        };
        row.addView(toggleSwitch);
        hero.addView(row);
        root.addView(hero);

        // Device card
        LinearLayout dev = card(Color.WHITE);
        LinearLayout devTop = new LinearLayout(this);
        devTop.setOrientation(LinearLayout.HORIZONTAL);
        devTop.setGravity(Gravity.CENTER_VERTICAL);
        devTop.addView(badge("车", Color.rgb(14,159,138), Color.WHITE, 44, 20));
        TextView devLabel = text("车辆", 13, Color.rgb(140,140,150), true);
        devLabel.setPadding(dp(12), 0, 0, 0);
        devTop.addView(devLabel);
        dev.addView(devTop);
        deviceView = text("未连接车辆", 20, Color.rgb(28,28,30), true);
        deviceView.setPadding(0, dp(6), 0, dp(2)); dev.addView(deviceView);
        statusView = text("请扫描并连接 Mzmix2024", 14, Color.rgb(110,110,118), false);
        dev.addView(statusView);
        root.addView(dev);

        // Actions card (iOS settings style rows)
        LinearLayout actions = card(Color.WHITE);
        actions.setPadding(dp(18), dp(8), dp(18), dp(8));
        scanButton = button("扫描 Mzmix2024", "扫", Color.rgb(10,132,255), Color.rgb(28,28,30));
        scanButton.setOnClickListener(v -> startScan());
        actions.addView(scanButton); actions.addView(divider());
        pairButton = button("配对认证", "配", Color.rgb(52,199,123), Color.rgb(28,28,30));
        pairButton.setOnClickListener(v -> confirmPair());
        actions.addView(pairButton); actions.addView(divider());
        disconnectButton = button("断开连接", "断", Color.rgb(255,59,48), Color.rgb(255,59,48));
        disconnectButton.setOnClickListener(v -> client.disconnect());
        actions.addView(disconnectButton);
        root.addView(actions);

        TextView tileHint = text("下拉控制栏添加「一键25km/h」磁贴，点按即开关并自动同步到车辆", 13, Color.rgb(140,140,150), false);
        tileHint.setGravity(Gravity.CENTER); tileHint.setPadding(dp(12), dp(4), dp(12), dp(10));
        root.addView(tileHint);
        TextView note = text("每次连接都需在此 App 内重新配对（按车辆按键确认），不保存密钥；配对会更新车辆连接密钥，另一 App 若无法认证，在那边重新配对即可", 12, Color.rgb(168,168,176), false);
        note.setGravity(Gravity.CENTER); note.setPadding(dp(16), 0, dp(16), 0);
        root.addView(note);

        setContentView(scroll);
        renderState();
    }

    private void status(String s) { runOnUiThread(() -> statusView.setText(s)); }

    private void renderState() {
        if (toggleSwitch == null) return;
        boolean desiredKnown = DisplayFixPrefs.desiredKnown(this);
        boolean desired = DisplayFixPrefs.desired(this);
        boolean pending = DisplayFixPrefs.pending(this);
        toggleSwitch.setChecked(desiredKnown && desired);
        if (heroState != null) heroState.setText(!desiredKnown ? "状态未知"
                : desired ? "已开启 · 无上限" : "已关闭 · 25 km/h");
        if (heroSub != null) heroSub.setText(!desiredKnown
                ? "连接车辆后自动读取当前状态"
                : pending ? "开关状态已记录，等待同步到车辆"
                : "已与车辆回读状态一致");
        if (stateCapsule != null) stateCapsule.setText(!desiredKnown ? "  待读取  "
                : pending ? (desired ? "  待同步 · 开  " : "  待同步 · 关  ")
                : desired ? "  ● 已开启  " : "  ○ 已关闭  ");
    }

    private void refresh() {
        boolean auth = client != null && client.isAuthenticated();
        boolean connected = identity != null || auth;
        scanButton.setEnabled(!scanning && !busy && !connected);
        scanButton.setAlpha(scanButton.isEnabled() ? 1f : 0.35f);
        pairButton.setEnabled(connected && !auth && !busy && identity != null);
        pairButton.setAlpha(pairButton.isEnabled() ? 1f : 0.35f);
        if (toggleSwitch != null) toggleSwitch.setEnabled(true);
        disconnectButton.setEnabled(connected && !busy);
        disconnectButton.setAlpha(disconnectButton.isEnabled() ? 1f : 0.35f);
        renderState();
    }

    private String[] requiredPermissions() {
        if (Build.VERSION.SDK_INT >= 31) {
            return new String[]{Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT};
        }
        return new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private boolean hasPermissions() {
        for (String p : requiredPermissions()) {
            if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] grants) {
        super.onRequestPermissionsResult(code, perms, grants);
        if (code == REQ_PERM) {
            if (hasPermissions()) startScan();
            else status("蓝牙权限未授予，无法扫描车辆");
        }
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code == REQ_BT && adapter != null && adapter.isEnabled()) startScan();
    }

    private void startScan() {
        if (adapter == null) { status("此设备没有可用蓝牙"); return; }
        if (!hasPermissions()) { requestPermissions(requiredPermissions(), REQ_PERM); return; }
        if (!adapter.isEnabled()) {
            status("请开启蓝牙后重试");
            try { startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), REQ_BT); }
            catch (Exception ignored) {}
            return;
        }
        if (scanning) return;
        hits.clear();
        scanning = true;
        refresh();
        status("扫描中，请让车辆仪表保持通电…");
        try {
            adapter.getBluetoothLeScanner().startScan(null,
                    new ScanSettings.Builder()
                            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),
                    scanCallback);
        } catch (SecurityException e) {
            scanning = false; refresh(); status("蓝牙扫描权限被系统拒绝"); return;
        }
        handler.postDelayed(this::finishScan, 8000);
    }

    private final ScanCallback scanCallback = new ScanCallback() {
        @Override public void onScanResult(int type, ScanResult result) {
            String name = result.getScanRecord() == null ? null
                    : result.getScanRecord().getDeviceName();
            if (name == null) {
                try { name = result.getDevice().getName(); } catch (SecurityException ignored) {}
            }
            if (name == null) return;
            name = name.trim();
            // Only Mzmix2024: advertised serial prefix 0WDA, exclude navigation endpoint.
            if (name.startsWith("NBNavi")) return;
            if (!name.matches("^0WDA[A-Z0-9]{10}$")) return;
            String addr = result.getDevice().getAddress();
            Hit old = hits.get(addr);
            if (old == null) hits.put(addr, new Hit(result.getDevice(), name, result.getRssi()));
            else old.rssi = Math.max(old.rssi, result.getRssi());
        }
        @Override public void onScanFailed(int errorCode) {
            runOnUiThread(() -> {
                scanning = false; refresh();
                status("BLE 扫描失败，错误码：" + errorCode);
            });
        }
    };

    private void finishScan() {
        if (!scanning) return;
        scanning = false;
        try { adapter.getBluetoothLeScanner().stopScan(scanCallback); }
        catch (Exception ignored) {}
        refresh();
        if (hits.isEmpty()) {
            syncRequested = false;
            status(DisplayFixPrefs.pending(this)
                    ? "未发现 Mzmix2024，开关状态已保留，待同步"
                    : "未发现 Mzmix2024，请靠近车辆后重试");
            renderState();
            return;
        }
        List<Hit> list = new ArrayList<>(hits.values());
        list.sort(Comparator.comparingInt((Hit h) -> h.rssi).reversed());
        if (list.size() == 1 || syncRequested) { connect(list.get(0)); return; }
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            labels[i] = "MzMix 2024\n" + list.get(i).name + "  " + list.get(i).rssi + " dBm";
        }
        new AlertDialog.Builder(this)
                .setTitle("选择 Mzmix2024")
                .setItems(labels, (d, which) -> connect(list.get(which)))
                .setNegativeButton("取消", null)
                .show();
    }

    private void connect(Hit hit) {
        identity = null;
        lastState = null;
        selectedAddress = hit.device.getAddress();
        selectedName = hit.name;
        deviceView.setText("MzMix 2024");
        status("正在连接…");
        refresh();
        client.connect(hit.device, hit.name);
    }

    private void confirmPair() {
        if (identity == null) return;
        new AlertDialog.Builder(this)
                .setTitle("确认配对认证")
                .setMessage("配对会更新车辆连接密钥 请在 60 秒内按下车辆按键确认")
                .setPositiveButton("开始配对", (d, w) -> doPair())
                .setNegativeButton("取消", null)
                .show();
    }

    private void doPair() {
        busy = true; refresh();
        status("正在配对，请按车辆按键确认…");
        client.pair(identity).whenComplete((key, error) -> runOnUiThread(() -> {
            busy = false;
            if (error != null) {
                syncRequested = false;
                status("配对失败，开关状态已保留，待同步：" + safe(error));
                renderState();
                refresh(); return;
            }
            status("配对及认证成功");
            refresh();
            readState();
        }));
    }

    private void readState() {
        if (!client.isAuthenticated() || busy) return;
        busy = true; refresh();
        status("正在读取修复状态…");
        client.readDisplayCap().whenComplete((enabled, error) -> runOnUiThread(() -> {
            busy = false;
            if (error != null) {
                // No actual state detected: keep desired/pending as-is.
                syncRequested = false;
                status(DisplayFixPrefs.pending(this)
                        ? "未检测到车辆状态，开关状态已保留，待同步"
                        : "未收到回执，请确认车辆支持此功能后重试");
                refresh();
                return;
            }
            lastState = enabled;
            // Pushes the detected state to the tile. Without a pending
            // command this also overwrites desired, so a manual connection
            // showing on makes the tile on, and off makes it off.
            DisplayFixPrefs.saveState(this, enabled);
            if (DisplayFixPrefs.pending(this)) {
                // Pending target differs from actual: write it, then the
                // readback in applyToggle confirms and clears pending.
                refresh();
                applyToggle(DisplayFixPrefs.desired(this));
                return;
            }
            syncRequested = false;
            status(enabled ? "修复已开启 · 无显示上限" : "修复已关闭 · 最高 25 km/h");
            refresh();
        }));
    }

    private void applyToggle(boolean target) {
        busy = true; refresh();
        status(target ? "正在开启并回读确认…" : "正在关闭并回读确认…");
        client.setDisplayCap(target).whenComplete((actual, error) -> runOnUiThread(() -> {
            busy = false;
            if (error != null) {
                boolean latest = DisplayFixPrefs.desired(this);
                if (DisplayFixPrefs.pending(this) && latest != target
                        && lastState != null && latest != lastState
                        && client.isAuthenticated()) {
                    // Tapped again mid-write: sync the newest target.
                    refresh();
                    applyToggle(latest);
                    return;
                }
                syncRequested = false;
                if (lastState != null) {
                    // Actual state is known, so the tile falls back to it
                    // instead of showing a target that never landed.
                    DisplayFixPrefs.failSyncToActual(this, lastState);
                    status("同步失败，车辆当前实际" + (lastState ? "已开启" : "已关闭")
                            + "，可再点磁贴重试");
                } else {
                    status("同步失败，开关状态已保留，待同步");
                }
                refresh();
                return;
            }
            lastState = actual;
            DisplayFixPrefs.saveState(this, actual);
            if (DisplayFixPrefs.pending(this) && client.isAuthenticated()) {
                // Desired changed while writing: keep syncing the latest.
                refresh();
                applyToggle(DisplayFixPrefs.desired(this));
                return;
            }
            syncRequested = false;
            status(actual ? "修复已开启 · 无显示上限（已回读确认）"
                    : "修复已关闭 · 最高 25 km/h（已回读确认）");
            refresh();
        }));
    }

    private static String safe(Throwable t) {
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
    }

    @Override public void onStatus(String message) { status(message); }
    @Override public void onLog(String message) { }

    @Override public void onIdentity(VehicleBleClient.Identity id) {
        runOnUiThread(() -> {
            if (id.serial == null || !id.serial.startsWith("0WDA")) {
                status("该车辆不是 Mzmix2024，已拒绝连接");
                client.disconnect();
                return;
            }
            identity = id;
            deviceView.setText("MzMix 2024 · SN ****" +
                    id.serial.substring(id.serial.length() - 4));
            if (syncRequested) {
                status("正在配对，请按车辆按键确认…");
                refresh();
                doPair();
            } else {
                status("请点击“配对认证”完成连接");
                refresh();
            }
        });
    }

    @Override public void onAuthenticated() {
        runOnUiThread(() -> {
            status("认证成功，已就绪");
            busy = false;
            refresh();
            readState();
        });
    }

    @Override public void onDisconnected(String reason) {
        runOnUiThread(() -> {
            identity = null;
            busy = false;
            syncRequested = false;
            renderState();
            deviceView.setText("未连接车辆");
            status(reason);
            refresh();
        });
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (scanning && adapter != null) {
            try { adapter.getBluetoothLeScanner().stopScan(scanCallback); }
            catch (Exception ignored) {}
        }
        if (client != null) client.close();
        super.onDestroy();
    }
}
