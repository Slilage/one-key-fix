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
    }
    static void saveState(Context c, boolean enabled) {
        prefs(c).edit().putBoolean("enabled", enabled).putBoolean("known", true).apply();
        try {
            TileService.requestListeningState(c,
                new ComponentName(c, DisplayFixTileService.class));
        } catch (Exception ignored) {}
    }
    static boolean known(Context c) { return prefs(c).getBoolean("known", false); }
    static boolean enabled(Context c) { return prefs(c).getBoolean("enabled", false); }
}
