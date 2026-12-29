package com.yeh.mzmix2024.displayfix.refactor.ble;
import com.yeh.mzmix2024.displayfix.refactor.core.VehicleName;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BLE scan only: collects Mzmix2024 advertisements and reports each new
 * sighting immediately. Timing/connect decisions stay in the session
 * state machine, which is what makes scan-to-connect fast.
 */
public final class VehicleScanner {
    public interface Listener {
        void onVehicleSeen(String address);
        void onScanFailed(int errorCode);
    }

    private final Listener listener;
    private final Map<String, VehicleHit> hits = new LinkedHashMap<>();

    public VehicleScanner(Listener listener) { this.listener = listener; }

    public void clear() { hits.clear(); }
    public boolean isEmpty() { return hits.isEmpty(); }
    public boolean contains(String address) { return hits.containsKey(address); }
    public VehicleHit get(String address) { return hits.get(address); }
    public List<VehicleHit> sorted() {
        List<VehicleHit> list = new ArrayList<>(hits.values());
        list.sort(Comparator.comparingInt((VehicleHit h) -> h.rssi).reversed());
        return list;
    }

    public void start(BluetoothAdapter adapter) {
        adapter.getBluetoothLeScanner().startScan(null,
                new ScanSettings.Builder()
                        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                        .setReportDelay(0).build(),
                callback);
    }

    public void stop(BluetoothAdapter adapter) {
        try { adapter.getBluetoothLeScanner().stopScan(callback); }
        catch (Exception ignored) {}
    }

    private final ScanCallback callback = new ScanCallback() {
        @Override public void onScanResult(int type, ScanResult result) {
            String name = result.getScanRecord() == null ? null
                    : result.getScanRecord().getDeviceName();
            if (name == null) {
                try { name = result.getDevice().getName(); }
                catch (SecurityException ignored) {}
            }
            if (name == null) return;
            name = name.trim();
            if (!VehicleName.isVehicle(name)) return;
            String addr = result.getDevice().getAddress();
            VehicleHit old = hits.get(addr);
            if (old == null) hits.put(addr, new VehicleHit(result.getDevice(), name, result.getRssi()));
            else old.rssi = Math.max(old.rssi, result.getRssi());
            listener.onVehicleSeen(addr);
        }
        @Override public void onScanFailed(int errorCode) {
            listener.onScanFailed(errorCode);
        }
    };
}
