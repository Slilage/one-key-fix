package com.yeh.mzmix2024.displayfix;

import android.Manifest;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class DisplayFixTileService extends TileService
        implements VehicleBleClient.Listener {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private VehicleBleClient client;
    private boolean working;
    private String address;
    private String name;

    @Override public void onStartListening() {
        super.onStartListening();
        updateTile(null);
    }

    @Override public void onTileAdded() {
        super.onTileAdded();
        updateTile(null);
    }

    private void updateTile(String subtitle) {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean known = DisplayFixPrefs.known(this);
        boolean enabled = DisplayFixPrefs.enabled(this);
        tile.setLabel("一键25km/h");
        tile.setIcon(Icon.createWithResource(this, R.drawable.ic_tile));
        tile.setState(working ? Tile.STATE_ACTIVE
                : known && enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(subtitle != null ? subtitle
                    : !known ? "Mzmix2024 · 未知"
                    : enabled ? "已开启 · 无上限" : "已关闭 · 25上限");
        }
        if (Build.VERSION.SDK_INT >= 30) {
            tile.setStateDescription(known
                    ? enabled ? "修复已开启" : "修复已关闭" : "状态未知");
        }
        tile.updateTile();
    }

    @Override public void onClick() {
        super.onClick();
        if (working) return;
        Runnable action = this::toggle;
        if (isLocked()) unlockAndRun(action);
        else action.run();
    }

    private boolean hasPermissions() {
        if (Build.VERSION.SDK_INT >= 31) {
            return checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void toggle() {
        BluetoothManager bm = getSystemService(BluetoothManager.class);
        BluetoothAdapter adapter = bm == null ? null : bm.getAdapter();
        address = DisplayFixPrefs.address(this);
        name = DisplayFixPrefs.name(this);
        PairingKeyStore keyStore = new PairingKeyStore(this);
        if (adapter == null || !adapter.isEnabled() || !hasPermissions()
                || address == null || name == null
                || keyStore.load(address) == null) {
            openApp();
            return;
        }
        working = true;
        updateTile("连接车辆中…");
        client = new VehicleBleClient(this, this);
        BluetoothDevice device;
        try {
            device = adapter.getRemoteDevice(address);
        } catch (Exception e) {
            failToApp();
            return;
        }
        handler.postDelayed(this::timeout, 25000);
        client.connect(device, name);
    }

    private void timeout() {
        if (!working) return;
        failToApp();
    }

    private void finish(boolean openApp) {
        handler.removeCallbacksAndMessages(null);
        working = false;
        if (client != null) {
            try { client.close(); } catch (Exception ignored) {}
            client = null;
        }
        updateTile(null);
        if (openApp) openApp();
    }

    private void failToApp() {
        if (!working && client == null) { openApp(); return; }
        finish(true);
    }

    private void openApp() {
        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pending = PendingIntent.getActivity(this, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            startActivityAndCollapse(pending);
        } else {
            startActivityAndCollapse(intent);
        }
    }

    @Override public void onStatus(String message) { }
    @Override public void onLog(String message) { }

    @Override public void onIdentity(VehicleBleClient.Identity identity) {
        if (!working) return;
        if (identity.serial == null || !identity.serial.startsWith("0WDA")) {
            failToApp(); return;
        }
        byte[] key = new PairingKeyStore(this).load(address);
        if (!identity.savedKey || key == null) { failToApp(); return; }
        client.login(identity, key).whenComplete((v, error) -> {
            if (error != null && working) handler.post(this::failToApp);
        });
    }

    @Override public void onAuthenticated() {
        if (!working || client == null) return;
        updateTile("读取状态中…");
        client.readDisplayCap().whenComplete((enabled, error) -> {
            if (!working) return;
            if (error != null) { handler.post(this::failToApp); return; }
            boolean target = !enabled;
            handler.post(() -> updateTile(target ? "开启中…" : "关闭中…"));
            client.setDisplayCap(target).whenComplete((actual, setError) -> {
                if (!working) return;
                if (setError != null) { handler.post(this::failToApp); return; }
                DisplayFixPrefs.saveState(this, actual);
                handler.post(() -> finish(false));
            });
        });
    }

    @Override public void onDisconnected(String reason) {
        if (working) handler.post(this::failToApp);
    }

    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (client != null) {
            try { client.close(); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }
}
