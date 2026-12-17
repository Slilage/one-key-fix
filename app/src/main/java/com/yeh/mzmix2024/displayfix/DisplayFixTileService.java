package com.yeh.mzmix2024.displayfix;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

// The tile used to connect directly with the pairing key saved on first
// connect; the vehicle rejects that saved key on the second connection, so
// the tile could never toggle. Keys are no longer saved: tapping the tile
// opens the app with auto_toggle, which scans, pairs fresh (vehicle button
// confirm), reads the state, toggles it and reads it back, then syncs the
// result here through DisplayFixPrefs.saveState.
public final class DisplayFixTileService extends TileService {

    @Override public void onStartListening() {
        super.onStartListening();
        DisplayFixPrefs.clearLegacyKeys(this);
        updateTile();
    }

    @Override public void onTileAdded() {
        super.onTileAdded();
        updateTile();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean known = DisplayFixPrefs.known(this);
        boolean enabled = DisplayFixPrefs.enabled(this);
        tile.setLabel("一键25km/h");
        tile.setIcon(Icon.createWithResource(this, R.drawable.ic_tile));
        tile.setState(known && enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(!known ? "点按自动配对切换"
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
        Runnable action = this::openAppAutoToggle;
        if (isLocked()) unlockAndRun(action);
        else action.run();
    }

    private void openAppAutoToggle() {
        DisplayFixPrefs.clearLegacyKeys(this);
        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("auto_toggle", true);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pending = PendingIntent.getActivity(this, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            startActivityAndCollapse(pending);
        } else {
            startActivityAndCollapse(intent);
        }
    }
}
