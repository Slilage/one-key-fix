package com.yeh.mzmix2024.displayfix.refactor.tile;
import com.yeh.mzmix2024.displayfix.refactor.data.StateStore;
import com.yeh.mzmix2024.displayfix.refactor.session.VehicleSession;
import com.yeh.mzmix2024.displayfix.refactortest.R;

import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

// The tile is a real switch and never opens the app. Every tap flips and
// persists the desired state immediately and repaints the tile from it,
// whether or not the vehicle is connected; consecutive taps keep flipping
// (on, off, on). Sync then runs in TileSyncService (foreground service,
// connectedDevice type): scan, pair fresh (no key is saved; the vehicle
// rejects a reused key), read the actual state, write desired only if it
// differs, and read back. Progress and failures show in the tile subtitle.
// If the system refuses the foreground-service start, desired stays
// pending-sync and the subtitle tells the user to open the app; the tap
// itself still never jumps into the app.
public final class FixTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        TileRefresher.register(this);
        StateStore.clearLegacyKeys(this);
        updateTile();
    }

    @Override
    public void onTileAdded() {
        super.onTileAdded();
        updateTile();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean desiredKnown = StateStore.desiredKnown(this);
        boolean desired = StateStore.desired(this);
        boolean synced = StateStore.synced(this);
        String phase = StateStore.phase(this);
        tile.setLabel("一键25·重构测试");
        tile.setIcon(android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_tile));
        tile.setState(desiredKnown && desired ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(phase != null && !phase.isEmpty() ? phase
                    : !desiredKnown ? "点按开启"
                    : desired ? (synced ? "已开启 · 无上限" : "已开启 · 待同步")
                    : (synced ? "已关闭 · 25上限" : "已关闭 · 待同步"));
        }
        if (Build.VERSION.SDK_INT >= 30) {
            tile.setStateDescription(phase != null && !phase.isEmpty() ? phase
                    : !desiredKnown ? "点按开启"
                    : desired ? (synced ? "修复已开启" : "修复已开启，待同步")
                    : (synced ? "修复已关闭" : "修复已关闭，待同步"));
        }
        tile.updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        // Flip first, unconditionally: the switch must work with no
        // connection, while busy, and on every consecutive tap. No
        // unlockAndRun and no activity: the tap stays in the QS panel.
        TileRefresher.register(this);
        StateStore.clearLegacyKeys(this);
        boolean desired = StateStore.toggleDesired(this);
        StateStore.setPhase(this, desired ? "已开启 · 待同步" : "已关闭 · 待同步");
        updateTile();

        VehicleSession session = VehicleSession.get(this);
        if (!session.hasBluetoothPermissions()) {
            // Android 14+ connectedDevice foreground services require a
            // granted Bluetooth runtime permission; without it the start
            // would throw. Keep desired pending and say what to do.
            StateStore.setPhase(this, "无蓝牙权限 · 打开 App 处理");
            updateTile();
            return;
        }
        if (!session.bluetoothEnabled()) {
            StateStore.setPhase(this, "蓝牙未开启 · 打开 App 处理");
            updateTile();
            return;
        }
        try {
            TileSyncService.start(this);
        } catch (RuntimeException e) {
            // ForegroundServiceStartNotAllowedException (Android 12+,
            // reported on some Android 14 builds for tile starts) or a
            // SecurityException. Degrade: desired remains pending-sync
            // and syncs next time the app is opened or a later tap is
            // allowed. Never crash and never jump into the app.
            StateStore.setPhase(this, "系统拦截 · 打开 App 同步");
            updateTile();
        }
    }
}
