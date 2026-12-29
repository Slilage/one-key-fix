package com.yeh.mzmix2024.displayfix.refactor.ble;

import android.bluetooth.BluetoothDevice;

/** One scanned vehicle advertisement. */
public final class VehicleHit {
    public final BluetoothDevice device;
    public final String name;
    public int rssi;
    public VehicleHit(BluetoothDevice device, String name, int rssi) {
        this.device = device;
        this.name = name;
        this.rssi = rssi;
    }
}
