package com.yeh.mzmix2024.displayfix;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.service.quicksettings.TileService;

import java.security.KeyStore;

final class DisplayFixPrefs {
    private static final String PREFS = "mzmix_displayfix_state";
    private DisplayFixPrefs() {}
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    // Old versions persisted the pairing key (and last device) and reused it
    // on the next connection, which the vehicle rejects. Keys are no longer
    // saved at all; wipe anything an old version left behind.
    static void clearLegacyKeys(Context c) {
        try {
            c.getSharedPreferences("mzmix_displayfix_keys", Context.MODE_PRIVATE)
                    .edit().clear().apply();
        } catch (Exception ignored) {}
        try {
            prefs(c).edit().remove("address").remove("name").apply();
        } catch (Exception ignored) {}
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            if (ks.containsAlias("mzmix_displayfix_pairing_v1")) {
                ks.deleteEntry("mzmix_displayfix_pairing_v1");
            }
        } catch (Exception ignored) {}
        ensureDesired(c);
    }
    // The tile and the in-app switch are a real switch: they own a persisted
    // desired state that flips immediately on every tap, connected or not.
    // known/enabled separately record the last state read back from the
    // vehicle, so the UI can tell confirmed from pending-sync. A failed or
    // skipped sync never flips desired back.
    static void ensureDesired(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.contains("desired") && p.getBoolean("known", false)) {
            // Upgrade from versions that only stored the confirmed state.
            p.edit().putBoolean("desired", p.getBoolean("enabled", false)).apply();
        }
    }
    static boolean desiredKnown(Context c) {
        ensureDesired(c);
        return prefs(c).contains("desired");
    }
    static boolean desired(Context c) {
        ensureDesired(c);
        SharedPreferences p = prefs(c);
        return p.contains("desired") ? p.getBoolean("desired", false)
                : p.getBoolean("enabled", false);
    }
    // A user tap (tile or in-app switch) is a pending command until the
    // vehicle readback confirms it.
    static void setDesired(Context c, boolean desired) {
        prefs(c).edit().putBoolean("desired", desired)
                .putBoolean("pending", true).apply();
        requestTileUpdate(c);
    }
    static boolean pending(Context c) {
        return prefs(c).getBoolean("pending", false);
    }
    static boolean toggleDesired(Context c) {
        boolean next = !desiredKnown(c) || !desired(c);
        setDesired(c, next);
        return next;
    }
    static boolean synced(Context c) {
        return !pending(c) && desiredKnown(c) && known(c) && enabled(c) == desired(c);
    }
    // Record a state actually detected/read back from the vehicle and push
    // it to the tile every time. With no pending command the detected state
    // is authoritative: it overwrites desired so the tile shows on when the
    // vehicle is on and off when it is off. With a pending command, desired
    // stays the target (no flicker back to the pre-write state) and pending
    // clears only when readback confirms desired was reached.
    static void saveState(Context c, boolean enabled) {
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor e = p.edit()
                .putBoolean("enabled", enabled).putBoolean("known", true);
        if (!p.getBoolean("pending", false) || !p.contains("desired")) {
            e.putBoolean("desired", enabled).putBoolean("pending", false);
        } else if (p.getBoolean("desired", false) == enabled) {
            e.putBoolean("pending", false);
        }
        e.apply();
        requestTileUpdate(c);
    }
    // Write/readback ultimately failed but the actual state is known: the
    // tile must show that actual state, not the unreachable target.
    static void failSyncToActual(Context c, boolean actual) {
        prefs(c).edit().putBoolean("enabled", actual).putBoolean("known", true)
                .putBoolean("desired", actual).putBoolean("pending", false).apply();
        requestTileUpdate(c);
    }
    // Short sync phase shown as the tile subtitle (scanning, waiting for
    // the vehicle button, syncing, confirmed state, or a failure the user
    // can act on) so progress is visible in the QS panel without opening
    // the app. Every write refreshes the tile.
    static void setPhase(Context c, String phase) {
        prefs(c).edit().putString("phase", phase).apply();
        requestTileUpdate(c);
    }
    static String phase(Context c) {
        return prefs(c).getString("phase", null);
    }
    static void requestTileUpdate(Context c) {
        try {
            TileService.requestListeningState(c,
                new ComponentName(c, DisplayFixTileService.class));
        } catch (Exception ignored) {}
    }
    // Same-process change notification: tile, tile sync service and the
    // activity all write through these prefs, so any write (tile tap,
    // in-app toggle, vehicle readback) immediately re-renders every UI
    // that is listening. The listener must be held strongly by its owner
    // (SharedPreferences keeps only a weak reference).
    static void registerStateListener(Context c,
            SharedPreferences.OnSharedPreferenceChangeListener l) {
        prefs(c).registerOnSharedPreferenceChangeListener(l);
    }
    static void unregisterStateListener(Context c,
            SharedPreferences.OnSharedPreferenceChangeListener l) {
        prefs(c).unregisterOnSharedPreferenceChangeListener(l);
    }
    static boolean known(Context c) { return prefs(c).getBoolean("known", false); }
    static boolean enabled(Context c) { return prefs(c).getBoolean("enabled", false); }
}
