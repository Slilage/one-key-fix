package com.yeh.mzmix2024.displayfix.refactor.ui;
import com.yeh.mzmix2024.displayfix.refactor.ble.BlePermissions;
import com.yeh.mzmix2024.displayfix.refactor.ble.VehicleHit;
import com.yeh.mzmix2024.displayfix.refactor.data.StateStore;
import com.yeh.mzmix2024.displayfix.refactor.session.VehicleSession;
import com.yeh.mzmix2024.displayfix.refactor.tile.TileRefresher;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.FrameLayout;

import java.util.List;

/**
 * Thin controller: owns permission/dialog flow and binds the session
 * state machine to HomeView. All rendering lives in HomeView, all
 * vehicle logic lives in the session/ble layers.
 */
public final class MainActivity extends Activity implements VehicleSession.Observer {
    private static final int REQ_PERM = 1;
    private static final int REQ_BT = 2;
    private static final int REQ_NOTIF = 3;
    private VehicleSession session;
    private HomeView home;
    private boolean selectionShowing;
    // Strong reference required: SharedPreferences holds listeners weakly.
    private final SharedPreferences.OnSharedPreferenceChangeListener
            stateListener = (prefs, key) -> runOnUiThread(this::renderState);

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TileRefresher.register(this);
        StateStore.clearLegacyKeys(this);
        session = VehicleSession.get(this);
        home = new HomeView(this);
        home.toggle.listener = checked -> {
            session.toggleFromApp(checked);
            renderState();
        };
        home.scanButton.setOnClickListener(v -> onScanClicked());
        home.pairButton.setOnClickListener(v -> confirmPair());
        home.disconnectButton.setOnClickListener(v -> session.disconnectManual());

        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Theme.BG);
        frame.addView(home, new FrameLayout.LayoutParams(-1, -1));
        SplashView splash = new SplashView(this);
        frame.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        setContentView(frame);
        splash.play(home, null);

        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
        }
        session.addObserver(this);
        refresh();
        if (StateStore.pending(this) && !session.isSyncing()
                && session.hasBluetoothPermissions() && session.bluetoothEnabled()) {
            session.syncDesired(null);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        StateStore.registerStateListener(this, stateListener);
        if (session != null && home != null) {
            home.statusView.setText(session.status());
            home.deviceView.setText(session.deviceLabel());
        }
        refresh();
    }

    @Override protected void onPause() {
        StateStore.unregisterStateListener(this, stateListener);
        super.onPause();
    }

    @Override public void onSessionChanged() {
        runOnUiThread(() -> {
            home.statusView.setText(session.status());
            home.deviceView.setText(session.deviceLabel());
            refresh();
            maybeShowSelection();
        });
    }

    private void maybeShowSelection() {
        if (!session.selectionPending() || selectionShowing || isFinishing()) return;
        List<VehicleHit> list = session.hits();
        if (list.isEmpty()) return;
        selectionShowing = true;
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            labels[i] = "MzMix 2024\n" + list.get(i).name + "  " + list.get(i).rssi + " dBm";
        }
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("选择 Mzmix2024")
                .setItems(labels, (d, which) -> {
                    selectionShowing = false;
                    session.connectHit(list.get(which));
                })
                .setNegativeButton("取消", (d, w) -> selectionShowing = false)
                .setOnDismissListener(d -> selectionShowing = false)
                .show();
    }

    private void renderState() {
        if (home == null) return;
        home.renderState(StateStore.desiredKnown(this),
                StateStore.desired(this), StateStore.pending(this));
    }

    private void refresh() {
        if (session == null || home == null) return;
        boolean auth = session.isAuthenticated();
        boolean connected = session.isConnected();
        boolean busy = session.isBusy();
        setActionEnabled(home.scanButton, !session.isScanning() && !busy && !connected);
        setActionEnabled(home.pairButton, connected && !auth && !busy && session.hasIdentity());
        home.toggle.setEnabled(true);
        setActionEnabled(home.disconnectButton, connected && !busy);
        renderState();
    }

    private void setActionEnabled(android.view.View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : 0.28f);
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] grants) {
        super.onRequestPermissionsResult(code, perms, grants);
        if (code == REQ_PERM) {
            if (BlePermissions.has(this)) {
                if (StateStore.pending(this)) session.syncDesired(null);
                else session.manualScan();
            } else home.statusView.setText("蓝牙权限未授予，无法扫描车辆");
        }
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code == REQ_BT && session.bluetoothEnabled()) {
            if (StateStore.pending(this)) session.syncDesired(null);
            else session.manualScan();
        }
    }

    private void onScanClicked() {
        if (!BlePermissions.has(this)) {
            requestPermissions(BlePermissions.required(), REQ_PERM);
            return;
        }
        if (!session.bluetoothEnabled()) {
            home.statusView.setText("请开启蓝牙后重试");
            try {
                startActivityForResult(
                        new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), REQ_BT);
            } catch (Exception ignored) {}
            return;
        }
        session.manualScan();
    }

    private void confirmPair() {
        if (!session.hasIdentity()) return;
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("确认配对认证")
                .setMessage("配对会更新车辆连接密钥 请在 60 秒内按下车辆按键确认")
                .setPositiveButton("开始配对", (d, w) -> session.pairManual())
                .setNegativeButton("取消", null)
                .show();
    }

    @Override protected void onDestroy() {
        if (session != null) session.removeObserver(this);
        super.onDestroy();
    }
}
