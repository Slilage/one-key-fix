package com.yeh.mzmix2024.displayfix;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.service.quicksettings.TileService;

final class DisplayFixPrefs {
    private static final String PREFS = "mzmix_displayfix_state";
    private DisplayFixPrefs() {}
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    static void saveDevice(Context c, String address, String name) {
        prefs(c).edit().putString("address", address).putString("name", name).apply();
    }
    static String address(Context c) { return prefs(c).getString("address", null); }
    static String name(Context c) { return prefs(c).getString("name", null); }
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
