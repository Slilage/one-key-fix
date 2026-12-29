package com.yeh.mzmix2024.displayfix.refactor.ble;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

/** Single source for the Bluetooth runtime-permission rules. */
public final class BlePermissions {
    private BlePermissions() {}
    public static String[] required() {
        if (Build.VERSION.SDK_INT >= 31) {
            return new String[]{Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT};
        }
        return new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
    }
    public static boolean has(Context context) {
        for (String p : required()) {
            if (context.checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }
}
