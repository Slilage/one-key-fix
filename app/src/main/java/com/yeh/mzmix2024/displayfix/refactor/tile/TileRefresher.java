package com.yeh.mzmix2024.displayfix.refactor.tile;
import com.yeh.mzmix2024.displayfix.refactor.data.StateStore;

import android.content.ComponentName;
import android.content.Context;
import android.service.quicksettings.TileService;

/**
 * Bridges data -> tile without a package cycle: entry points register
 * the refresh hook, StateStore only invokes it.
 */
public final class TileRefresher {
    private TileRefresher() {}
    public static void register(final Context context) {
        final Context app = context.getApplicationContext();
        StateStore.setTileRefresher(() -> {
            try {
                TileService.requestListeningState(app,
                        new ComponentName(app, FixTileService.class));
            } catch (Exception ignored) {}
        });
    }
}
