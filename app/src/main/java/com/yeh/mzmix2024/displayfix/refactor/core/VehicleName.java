package com.yeh.mzmix2024.displayfix.refactor.core;

/** Advertised-name filter: only Mzmix2024 (serial prefix 0WDA). */
public final class VehicleName {
    private VehicleName() {}
    public static boolean isVehicle(String name) {
        if (name == null || name.length() != 14 || !name.startsWith("0WDA")) return false;
        for (int i = 4; i < 14; i++) {
            char c = name.charAt(i);
            if (!((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) return false;
        }
        return true;
    }
}
