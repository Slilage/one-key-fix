package com.yeh.mzmix2024.displayfix;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

public final class MainActivity extends Activity implements VehicleSession.Observer {
    private static final int REQ_PERM = 1;
    private static final int REQ_BT = 2;
    private static final int REQ_NOTIF = 3;
    private VehicleSession session;
    private boolean selectionShowing;

    private TextView statusView;
    private TextView deviceView;
    private ToggleView toggleSwitch;
    private TextView stateCapsule;
    private TextView heroState;
    private TextView heroSub;
    private LinearLayout scanButton;
    private LinearLayout pairButton;
    private LinearLayout disconnectButton;
    private TextView focusHint;
    // Strong reference required: SharedPreferences holds listeners weakly.
    // Any prefs write (tile tap in the QS panel, vehicle readback, sync
    // phase) re-renders the switch immediately, even while this activity
    // is in the foreground under the QS panel.
    private final SharedPreferences.OnSharedPreferenceChangeListener
            stateListener = (prefs, key) -> runOnUiThread(this::renderState);

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DisplayFixPrefs.clearLegacyKeys(this);
        // Shared with the tile foreground service: opening the app during
        // a tile sync shows the live connection instead of rescanning.
        session = VehicleSession.get(this);
        buildUi();
        // The tile sync service needs the notification permission to stay
        // alive on HyperOS; ask once when the app opens.
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
        }
        session.addObserver(this);
        refresh();
        // Degraded tile taps (system refused the foreground service, no
        // vehicle found, Bluetooth was off) leave a pending desired
        // state; opening the app syncs it now.
        if (DisplayFixPrefs.pending(this) && !session.isSyncing()
                && session.hasBluetoothPermissions() && session.bluetoothEnabled()) {
            session.syncDesired(null);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        // Re-read the single source of truth every time the app returns
        // to the foreground, so a tile tap made while the app was in the
        // background shows correctly on open.
        DisplayFixPrefs.registerStateListener(this, stateListener);
        if (session != null) {
            statusView.setText(session.status());
            deviceView.setText(session.deviceLabel());
        }
        refresh();
    }

    @Override protected void onPause() {
        DisplayFixPrefs.unregisterStateListener(this, stateListener);
        super.onPause();
    }

    @Override public void onSessionChanged() {
        runOnUiThread(() -> {
            statusView.setText(session.status());
            deviceView.setText(session.deviceLabel());
            refresh();
            maybeShowSelection();
        });
    }

    private void maybeShowSelection() {
        if (!session.selectionPending() || selectionShowing || isFinishing()) return;
        List<VehicleSession.Hit> list = session.hits();
        if (list.isEmpty()) return;
        selectionShowing = true;
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            labels[i] = "MzMix 2024\n" + list.get(i).name + "  " + list.get(i).rssi + " dBm";
        }
        new AlertDialog.Builder(this)
                .setTitle("选择 Mzmix2024")
                .setItems(labels, (d, which) -> {
                    selectionShowing = false;
                    session.connectHit(list.get(which));
                })
                .setNegativeButton("取消", (d, w) -> selectionShowing = false)
                .setOnDismissListener(d -> selectionShowing = false)
                .show();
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
        void setChecked(boolean c) {
            if (checked == c && (pos == (c ? 1f : 0f))) { invalidate(); return; }
            checked = c;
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
            // then scan/pair/write to sync it through the shared session.
            session.toggleFromApp(checked);
            renderState();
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

        // HyperOS focus-notification guidance, shown only when the
        // system supports it and the per-app switch is off.
        focusHint = text("在系统设置里给本 App 开启焦点通知并允许通知", 14,
                Color.rgb(255, 149, 0), false);
        focusHint.setPadding(dp(4), 0, dp(4), dp(16));
        focusHint.setVisibility(View.GONE);
        root.addView(focusHint);
        new Thread(() -> {
            boolean show = XiaomiIsland.focusProtocolVersion(this) >= 2
                    && !XiaomiIsland.hasFocusPermission(this);
            runOnUiThread(() -> focusHint.setVisibility(
                    show ? View.VISIBLE : View.GONE));
        }).start();

        // Actions card (iOS settings style rows)
        LinearLayout actions = card(Color.WHITE);
        actions.setPadding(dp(18), dp(8), dp(18), dp(8));
        scanButton = button("扫描 Mzmix2024", "扫", Color.rgb(10,132,255), Color.rgb(28,28,30));
        scanButton.setOnClickListener(v -> onScanClicked());
        actions.addView(scanButton); actions.addView(divider());
        pairButton = button("配对认证", "配", Color.rgb(52,199,123), Color.rgb(28,28,30));
        pairButton.setOnClickListener(v -> confirmPair());
        actions.addView(pairButton); actions.addView(divider());
        disconnectButton = button("断开连接", "断", Color.rgb(255,59,48), Color.rgb(255,59,48));
        disconnectButton.setOnClickListener(v -> session.disconnectManual());
        actions.addView(disconnectButton);         root.addView(actions);

        TextView tileHint = text("下拉控制栏添加「一键25km/h」磁贴，点按即开关，不跳转 App，后台自动同步到车辆", 13, Color.rgb(140,140,150), false);
        tileHint.setGravity(Gravity.CENTER); tileHint.setPadding(dp(12), dp(4), dp(12), dp(10));
        root.addView(tileHint);
        TextView note = text("每次连接都需重新配对（按车辆按键确认），不保存密钥；配对会更新车辆连接密钥，另一 App 若无法认证，在那边重新配对即可", 12, Color.rgb(168,168,176), false);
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
        if (session == null || scanButton == null) return;
        boolean auth = session.isAuthenticated();
        boolean connected = session.isConnected();
        boolean busy = session.isBusy();
        scanButton.setEnabled(!session.isScanning() && !busy && !connected);
        scanButton.setAlpha(scanButton.isEnabled() ? 1f : 0.35f);
        pairButton.setEnabled(connected && !auth && !busy && session.hasIdentity());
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
            if (hasPermissions()) {
                if (DisplayFixPrefs.pending(this)) session.syncDesired(null);
                else session.manualScan();
            } else status("蓝牙权限未授予，无法扫描车辆");
        }
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code == REQ_BT && session.bluetoothEnabled()) {
            if (DisplayFixPrefs.pending(this)) session.syncDesired(null);
            else session.manualScan();
        }
    }

    private void onScanClicked() {
        if (!hasPermissions()) { requestPermissions(requiredPermissions(), REQ_PERM); return; }
        if (!session.bluetoothEnabled()) {
            status("请开启蓝牙后重试");
            try { startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), REQ_BT); }
            catch (Exception ignored) {}
            return;
        }
        session.manualScan();
    }

    private void confirmPair() {
        if (!session.hasIdentity()) return;
        new AlertDialog.Builder(this)
                .setTitle("确认配对认证")
                .setMessage("配对会更新车辆连接密钥 请在 60 秒内按下车辆按键确认")
                .setPositiveButton("开始配对", (d, w) -> session.pairManual())
                .setNegativeButton("取消", null)
                .show();
    }

    @Override protected void onDestroy() {
        // The shared session and its vehicle connection stay alive for
        // the tile; only this UI observer goes away.
        if (session != null) session.removeObserver(this);
        super.onDestroy();
    }
}
