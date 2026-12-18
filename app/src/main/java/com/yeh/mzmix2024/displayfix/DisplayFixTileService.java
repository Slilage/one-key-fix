package com.yeh.mzmix2024.displayfix;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

// The tile is a real switch. Every tap flips and persists the desired state
// immediately and repaints the tile from it, whether or not the vehicle is
// connected; consecutive taps keep flipping (on, off, on). The app is then
// opened only to sync that desired state to the vehicle: scan, pair fresh
// (no key is saved; the vehicle rejects a reused key), read the actual
// state, write desired only if it differs, and read back. If sync fails or
// no vehicle is found, desired stays as the user left it and the tile shows
// pending-sync instead of flipping back.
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
        boolean desiredKnown = DisplayFixPrefs.desiredKnown(this);
        boolean desired = DisplayFixPrefs.desired(this);
        boolean synced = DisplayFixPrefs.synced(this);
        tile.setLabel("一键25km/h");
        tile.setIcon(Icon.createWithResource(this, R.drawable.ic_tile));
        tile.setState(desiredKnown && desired ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(!desiredKnown ? "点按开启"
                    : desired ? (synced ? "已开启 · 无上限" : "已开启 · 待同步")
                    : (synced ? "已关闭 · 25上限" : "已关闭 · 待同步"));
        }
        if (Build.VERSION.SDK_INT >= 30) {
            tile.setStateDescription(!desiredKnown ? "点按开启"
                    : desired ? (synced ? "修复已开启" : "修复已开启，待同步")
                    : (synced ? "修复已关闭" : "修复已关闭，待同步"));
        }
        tile.updateTile();
    }

    @Override public void onClick() {
        super.onClick();
        // Flip first, unconditionally: the switch must work with no
        // connection, while busy, and on every consecutive tap.
        DisplayFixPrefs.clearLegacyKeys(this);
        DisplayFixPrefs.toggleDesired(this);
        updateTile();
        Runnable action = this::openAppSyncDesired;
        if (isLocked()) unlockAndRun(action);
        else action.run();
    }

    private void openAppSyncDesired() {
        // Unique data per tap so each PendingIntent is a fresh intent and
        // onNewIntent fires even when the app is already open; a reused
        // PendingIntent could swallow the tap that should turn it off.
        Intent intent = new Intent(this, MainActivity.class)
                .setData(Uri.parse("displayfix://sync/" + System.nanoTime()))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra("sync_desired", true);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pending = PendingIntent.getActivity(this,
                    (int) (System.nanoTime() & 0x3fffffff), intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            startActivityAndCollapse(pending);
        } else {
            startActivityAndCollapse(intent);
        }
    }
}
