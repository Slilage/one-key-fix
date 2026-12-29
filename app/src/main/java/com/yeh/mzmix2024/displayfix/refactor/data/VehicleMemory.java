package com.yeh.mzmix2024.displayfix.refactor.data;

import android.content.Context;

/**
 * Last identified vehicle, for direct connect without scanning.
 * Address + advertised name only, never any pairing key; pairing is
 * still done fresh on every connection.
 */
public final class VehicleMemory {
    private VehicleMemory() {}
    public static void save(Context c, String address, String name) {
        if (address == null || name == null) return;
        StateStore.raw(c).edit().putString("vehicle_address", address)
                .putString("vehicle_name", name).apply();
    }
    public static String address(Context c) {
        return StateStore.raw(c).getString("vehicle_address", null);
    }
    public static String name(Context c) {
        return StateStore.raw(c).getString("vehicle_name", null);
    }
    public static void clear(Context c) {
        StateStore.raw(c).edit().remove("vehicle_address").remove("vehicle_name").apply();
    }
}
