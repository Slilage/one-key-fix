package com.yeh.mzmix2024.displayfix.refactor.ble;
import com.yeh.mzmix2024.displayfix.refactor.core.DisplayCapProtocol;
import com.yeh.mzmix2024.displayfix.refactor.core.EncryptedNotificationBuffer;
import com.yeh.mzmix2024.displayfix.refactor.core.Frames;
import com.yeh.mzmix2024.displayfix.refactor.core.NinebotEncryption2;

import android.Manifest;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class GattClient {
    private static final int PROTOCOL2_BT_ID = 0x3E;
    private static final int CMD_READ = 1;
    private static final int CMD_WRITE = 2;
    private static final int CMD_WRITE_NR = 3;
    private static final int CMD_READ_ACK = 4;
    private static final int CMD_WRITE_ACK = 5;

    public interface Listener {
        void onStatus(String message);

        void onLog(String message);

        void onIdentity(Identity identity);

        void onAuthenticated();

        void onDisconnected(String reason);
    }

    private static final UUID SERVICE_NORDIC = UUID.fromString(
            "6e400001-b5a3-f393-e0a9-e50e24dcca9e"
    );
    private static final UUID TX_NORDIC = UUID.fromString(
            "6e400002-b5a3-f393-e0a9-e50e24dcca9e"
    );
    private static final UUID RX_NORDIC = UUID.fromString(
            "6e400003-b5a3-f393-e0a9-e50e24dcca9e"
    );
    private static final UUID SERVICE_NINEBOT = UUID.fromString(
            "6e400001-0000-0000-006e-696e65626f74"
    );
    private static final UUID TX_NINEBOT = UUID.fromString(
            "6e400002-0000-0000-006e-696e65626f74"
    );
    private static final UUID RX_NINEBOT = UUID.fromString(
            "6e400003-0000-0000-006e-696e65626f74"
    );
    private static final UUID CCCD = UUID.fromString(
            "00002902-0000-1000-8000-00805f9b34fb"
    );

    private final Context context;
    private final Listener listener;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final EncryptedNotificationBuffer receiveBuffer = new EncryptedNotificationBuffer();
    private final Object writeLock = new Object();

    private volatile BluetoothGatt gatt;
    private BluetoothGattCharacteristic tx;
    private BluetoothGattCharacteristic rx;
    private NinebotEncryption2 encryption;
    private volatile int counter = 2;
    private volatile int highestReceived = -1;
    private volatile Pending pending;
    private volatile boolean authenticated;
    private volatile boolean writeInProgress;
    private volatile boolean assumeNoResponseCallbacksMissing;
    private volatile int negotiatedMtu = 23;
    private volatile boolean discoveryStarted;
    private volatile boolean discoveryPendingOnMtu;
    private volatile boolean mtuSettled;
    private volatile int handshakeMtuWaits;
    private String deviceName;
    private byte[] authParameter;
    private byte[] serialBytes;
    private String serial;
    private volatile boolean busy;

    public GattClient(Context context, Listener listener) {
        this.context = context.getApplicationContext();
        this.listener = listener;
    }

    public synchronized void connect(BluetoothDevice device, String advertisedName) {
        disconnect("正在重新建立车辆连接", new IllegalStateException("Bluetooth connection replaced"), false);
        receiveBuffer.reset();
        counter = 2;
        highestReceived = -1;
        authenticated = false;
        writeInProgress = false;
        assumeNoResponseCallbacksMissing = false;
        try {
            deviceName = advertisedName;
            if (deviceName == null || deviceName.isEmpty()) {
                deviceName = device.getName();
            }
            if (deviceName == null || deviceName.isEmpty()) {
                fail("蓝牙广播名称不可用，无法派生 Encryption2 初始密钥");
                return;
            }
            listener.onLog(
                    "selected_device_name=" + deviceName
                            + " address=" + maskAddress(device.getAddress())
            );
            discoveryStarted = false;
            discoveryPendingOnMtu = false;
            mtuSettled = false;
            handshakeMtuWaits = 0;
            listener.onStatus("正在建立 GATT 连接…");
            if (Build.VERSION.SDK_INT >= 23) {
                gatt = device.connectGatt(
                        context,
                        false,
                        gattCallback,
                        BluetoothDevice.TRANSPORT_LE
                );
            } else {
                gatt = device.connectGatt(context, false, gattCallback);
            }
        } catch (SecurityException error) {
            handlePermissionRevoked(error);
        }
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public boolean isBusy() {
        return busy;
    }

    public CompletableFuture<Boolean> readDisplayCap() {
        return exchangeDisplayCap(null);
    }

    public CompletableFuture<Boolean> setDisplayCap(boolean enabled) {
        return exchangeDisplayCap(enabled);
    }

    private synchronized CompletableFuture<Boolean> exchangeDisplayCap(Boolean enabled) {
        CompletableFuture<Boolean> result = new CompletableFuture<>();
        if (!authenticated || busy || pending != null) {
            result.completeExceptionally(new IllegalStateException(!authenticated
                    ? "请先完成车辆认证" : "请等待当前操作完成"));
            return result;
        }
        busy = true;
        Pending firstRequest;
        try {
            firstRequest = newPending(DisplayCapProtocol::isReply, 2000, false, false);
        } catch (Throwable error) {
            busy = false;
            result.completeExceptionally(error);
            return result;
        }
        Thread thread = new Thread(() -> {
            Pending request = firstRequest;
            try {
                sendEncryptedRequest(enabled == null ? DisplayCapProtocol.readRequest()
                        : DisplayCapProtocol.setRequest(enabled), request);
                boolean actual = DisplayCapProtocol.readEnabled(request.future.get());
                if (enabled != null) {
                    if (actual != enabled) throw new IllegalStateException("仪表显示修复写入未确认");
                    // Read independently after the write ACK before updating the visible state.
                    synchronized (GattClient.this) {
                        if (!authenticated || gatt != firstRequest.connection) {
                            throw new IllegalStateException("蓝牙连接已改变，请重新读取");
                        }
                        request = newPending(DisplayCapProtocol::isReply, 2000, false, false);
                    }
                    sendEncryptedRequest(DisplayCapProtocol.readRequest(), request);
                    actual = DisplayCapProtocol.readEnabled(request.future.get());
                    if (actual != enabled) throw new IllegalStateException("仪表显示修复读取与写入不一致");
                }
                releaseRequestBusy(request);
                result.complete(actual);
            } catch (Throwable error) {
                completeExceptionally(request, error);
                releaseRequestBusy(request);
                result.completeExceptionally(error);
            }
        }, "dis-display-cap");
        thread.setDaemon(true);
        thread.start();
        return result;
    }



    public String maskedSerial() {
        if (serial == null || serial.length() < 4) {
            return "****";
        }
        return "****" + serial.substring(serial.length() - 4);
    }

    public synchronized void disconnect() {
        disconnect("已断开车辆连接");
    }

    private synchronized void disconnect(String reason) {
        disconnect(reason, new IllegalStateException("Bluetooth disconnected"));
    }

    private synchronized void disconnect(String reason, Throwable error) {
        disconnect(reason, error, true);
    }

    private synchronized void disconnect(String reason, Throwable error, boolean notifyListener) {
        authenticated = false;
        busy = false;
        clearWriteInProgress();
        closeGatt();
        receiveBuffer.reset();
        Pending request = pending;
        pending = null;
        if (request != null) {
            if (request.timeout != null) request.timeout.cancel(false);
            request.future.completeExceptionally(error);
        }
        if (notifyListener) listener.onDisconnected(reason);
    }

    public synchronized void close() {
        disconnect();
        scheduler.shutdownNow();
    }

    public CompletableFuture<Identity> precomm() {
        Pending request = newPending(
                frame -> frame.length >= 37
                        && frame[3] == 0x04
                        && frame[5] == 0x5B,
                6000,
                true
        );
        try {
            sendInitial(Frames.hex("5AA5003E045B00"));
        } catch (Exception exception) {
            completeExceptionally(request, exception);
        }
        return request.future.thenApply(frame -> {
            // frame[6] only says the vehicle holds a BLE password from an
            // earlier pairing; it is never reused here, every connection
            // pairs fresh.
            authParameter = Arrays.copyOfRange(frame, 7, 23);
            serialBytes = Arrays.copyOfRange(frame, 23, 37);
            serial = new String(serialBytes, StandardCharsets.US_ASCII)
                    .replace("\0", "")
                    .trim()
                    .toUpperCase(Locale.US);
            if (!serial.matches("[A-Z0-9]{14}")) {
                throw new IllegalStateException("车辆未返回有效的 14 字节序列号");
            }
            Identity identity = new Identity(authParameter.clone(), serialBytes.clone(), serial);
            listener.onIdentity(identity);
            return identity;
        });
    }


    public CompletableFuture<byte[]> pair() {
        return precomm().thenCompose(this::pair);
    }

    public CompletableFuture<byte[]> pair(Identity identity) {
        if (identity == null) {
            return failedPair("vehicle identity is unavailable");
        }
        CompletableFuture<byte[]> chain = new CompletableFuture<>();
            scheduler.execute(() -> {
                byte[] secret = NinebotEncryption2.randomBytes(32);
                try {
                    encryption.establish(Arrays.copyOfRange(secret, 0, 16), identity.authParameter);
                    counter = 2;
                    highestReceived = -1;
                } catch (Exception exception) {
                    chain.completeExceptionally(exception);
                    return;
                }

                Runnable[] sendAuth = new Runnable[1];
                final int[] index = {0};
                sendAuth[0] = () -> {
                    if (index[0] >= 3) {
                        sendPairingRequest(identity, secret, chain);
                        return;
                    }
                    try {
                        sendEncryptedNoWait(Frames.concat(
                                Frames.hex("5AA50E3E045D00"),
                                identity.serialBytes
                        ));
                    } catch (Exception exception) {
                        chain.completeExceptionally(exception);
                        return;
                    }
                    index[0]++;
                    scheduler.schedule(sendAuth[0], 100, TimeUnit.MILLISECONDS);
                };
                listener.onStatus("正在准备临时配对…");
                sendAuth[0].run();
            });
        return chain;
    }

    private void sendPairingRequest(
            Identity identity,
            byte[] secret,
            CompletableFuture<byte[]> chain
    ) {
        try {
            encryption.establishPairing(identity.authParameter);
            receiveBuffer.reset();
            highestReceived = -1;
        } catch (Exception exception) {
            chain.completeExceptionally(exception);
            return;
        }

        Pending request = newPending(
                frame -> frame.length >= 7
                        && frame[3] == 0x04
                        && frame[5] == 0x5C
                        && frame[6] != 0,
                60000,
                false
        );
        request.ignoreMacMismatch = true;
        request.interim = frame -> {
            if (frame[6] == 0) {
                listener.onStatus("请在车辆按键上确认配对，最多等待 60 秒…");
            }
        };
        request.future.whenComplete((reply, error) -> {
            if (error != null) {
                chain.completeExceptionally(error);
                return;
            }
            if (reply[6] != 1) {
                chain.completeExceptionally(new IllegalStateException("车辆拒绝临时配对"));
                return;
            }
            try {
                encryption.establish(Arrays.copyOfRange(secret, 0, 16), identity.authParameter);
                receiveBuffer.reset();
                authenticate(identity.serialBytes).whenComplete((unused, authError) -> {
                    if (authError != null) {
                        chain.completeExceptionally(authError);
                    } else {
                        chain.complete(Arrays.copyOfRange(secret, 0, 16));
                    }
                });
            } catch (Exception exception) {
                chain.completeExceptionally(exception);
            } finally {
                Arrays.fill(secret, (byte) 0);
            }
        });
        try {
            sendEncryptedRequest(Frames.concat(Frames.hex("5AA5203E045C00"), secret), request);
            listener.onStatus("配对请求已发送，请在车辆按键上确认…");
        } catch (Exception exception) {
            completeExceptionally(request, exception);
        }
    }

    private CompletableFuture<Void> authenticate(byte[] vehicleSerialBytes) {
        Pending request = newPending(
                frame -> frame.length >= 7
                        && frame[3] == 0x04
                        && frame[5] == 0x5D,
                6000,
                false
        );
        request.ignoreMacMismatch = true;
        try {
            sendEncryptedRequest(
                    Frames.concat(Frames.hex("5AA50E3E045D00"), vehicleSerialBytes),
                    request
            );
        } catch (Exception exception) {
            completeExceptionally(request, exception);
        }
        return request.future.thenAccept(frame -> {
            if (frame[6] != 1) {
                throw new IllegalStateException("车辆拒绝认证");
            }
            authenticated = true;
            listener.onAuthenticated();
        });
    }

    private synchronized Pending newPending(FramePredicate predicate, long timeoutMs, boolean initial) {
        return newPending(predicate, timeoutMs, initial, true);
    }

    private synchronized Pending newPending(
            FramePredicate predicate,
            long timeoutMs,
            boolean initial,
            boolean disconnectOnTimeout
    ) {
        if (gatt == null || scheduler.isShutdown()) {
            throw new IllegalStateException("Bluetooth disconnected");
        }
        if (pending != null) {
            throw new IllegalStateException("上一条 BLE 请求尚未完成");
        }
        Pending request = new Pending(predicate, initial, gatt);
        pending = request;
        request.timeout = scheduler.schedule(() -> {
            synchronized (GattClient.this) {
                if (pending == request) {
                    if (disconnectOnTimeout) {
                        listener.onLog("车辆响应超时，已断开连接");
                        disconnect("车辆响应超时，已断开连接",
                                new TimeoutException("车辆响应超时；连接已停止以确保状态确定"));
                    } else {
                        pending = null;
                        listener.onLog("车辆响应超时（保持蓝牙连接）");
                        request.future.completeExceptionally(
                                new TimeoutException("车辆响应超时，请稍后重试"));
                    }
                }
            }
        }, timeoutMs, TimeUnit.MILLISECONDS);
        return request;
    }

    private void sendInitial(byte[] plain) throws Exception {
        writeWire(encryption.encryptInitial(plain));
    }

    private void sendEncryptedNoWait(byte[] plain) throws Exception {
        sendEncryptedNoWait(plain, 1500);
    }

    private void sendEncryptedNoWait(byte[] plain, long gattCallbackWaitMs)
            throws Exception {
        int requestCounter = nextCounter();
        writeWire(encryption.encryptFrame(requestCounter, plain), gattCallbackWaitMs);
    }

    private void sendEncryptedRequest(byte[] plain, Pending request) throws Exception {
        byte[] wire;
        synchronized (this) {
            if (pending != request || request.future.isDone() || gatt != request.connection) {
                throw new IllegalStateException("Bluetooth request belongs to a stopped connection");
            }
            int requestCounter = nextCounter();
            request.requestCounter = requestCounter;
            wire = encryption.encryptFrame(requestCounter, plain);
        }
        writeWire(wire, 1500, request.connection);
    }

    private int nextCounter() {
        int value = counter++;
        if (value > 0xFFFF) {
            throw new IllegalStateException("Encryption2 counter exhausted");
        }
        return value;
    }

    private void writeWire(byte[] wire) {
        writeWire(wire, 1500);
    }

    private void writeWire(byte[] wire, long callbackWaitMs) {
        BluetoothGatt expectedGatt = gatt;
        writeWire(wire, callbackWaitMs, expectedGatt);
    }

    private void writeWire(byte[] wire, long callbackWaitMs, BluetoothGatt expectedGatt) {
        final BluetoothGattCharacteristic channel;
        synchronized (this) {
            if (tx == null || expectedGatt == null || expectedGatt != gatt) {
                throw new IllegalStateException("Bluetooth write channel is unavailable");
            }
            channel = tx;
        }
        int writeType =
                (channel.getProperties()
                        & BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
                        ? BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                        : BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT;
        boolean noResponse =
                writeType == BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE;
        long effectiveWaitMs = noResponse
                ? (assumeNoResponseCallbacksMissing ? 0 : Math.min(callbackWaitMs, 250))
                : callbackWaitMs;
        if (effectiveWaitMs > 0) {
            long deadline = System.currentTimeMillis() + effectiveWaitMs;
            synchronized (writeLock) {
                while (writeInProgress && expectedGatt == gatt) {
                    long remaining = deadline - System.currentTimeMillis();
                    if (remaining <= 0) {
                        break;
                    }
                    try {
                        writeLock.wait(remaining);
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        synchronized (this) {
            if (expectedGatt != gatt || channel != tx) {
                throw new IllegalStateException("Bluetooth connection changed before write");
            }
            if (writeInProgress) {
                // Some Android controllers omit callbacks for write-without-response.
                writeInProgress = false;
                if (noResponse) assumeNoResponseCallbacksMissing = true;
            }
            writeInProgress = true;
            try {
                boolean accepted;
                if (Build.VERSION.SDK_INT >= 33) {
                    accepted = expectedGatt.writeCharacteristic(channel, wire, writeType)
                            == android.bluetooth.BluetoothStatusCodes.SUCCESS;
                } else {
                    channel.setWriteType(writeType);
                    channel.setValue(wire);
                    accepted = expectedGatt.writeCharacteristic(channel);
                }
                if (!accepted) {
                    clearWriteInProgress();
                    throw new IllegalStateException("Android rejected the Bluetooth write");
                }
            } catch (SecurityException error) {
                clearWriteInProgress();
                handlePermissionRevoked(error);
                throw error;
            }
        }
    }

    private void clearWriteInProgress() {
        synchronized (writeLock) {
            writeInProgress = false;
            writeLock.notifyAll();
        }
    }

    private void enableNotifications() {
        if (gatt == null || rx == null) {
            fail("车辆通知通道不可用");
            return;
        }
        try {
            if (!gatt.setCharacteristicNotification(rx, true)) {
                fail("无法启用车辆通知");
                return;
            }
            BluetoothGattDescriptor descriptor = rx.getDescriptor(CCCD);
            if (descriptor == null) {
                fail("车辆通知描述符缺失");
                return;
            }
            boolean indicationOnly =
                    (rx.getProperties() & BluetoothGattCharacteristic.PROPERTY_NOTIFY) == 0
                            && (rx.getProperties()
                            & BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0;
            descriptor.setValue(
                    indicationOnly
                            ? BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
                            : BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            );
            writeInProgress = true;
            if (!gatt.writeDescriptor(descriptor)) {
                writeInProgress = false;
                fail("无法写入通知描述符");
            }
        } catch (SecurityException error) {
            handlePermissionRevoked(error);
        }
    }

    private void startHandshake() {
        if (!mtuSettled && handshakeMtuWaits < 12) {
            handshakeMtuWaits++;
            scheduler.schedule(this::startHandshake, 50, TimeUnit.MILLISECONDS);
            return;
        }
        final BluetoothGatt handshakeGatt = gatt;
        try {
            encryption = new NinebotEncryption2(deviceName);
        } catch (Exception exception) {
            fail("Encryption2 初始化失败: " + exception.getMessage());
            return;
        }
        listener.onStatus("蓝牙通道已连接，正在识别车辆…");
        precomm().whenComplete((identity, error) -> {
            synchronized (GattClient.this) {
                if (error != null && handshakeGatt != null && handshakeGatt == gatt) {
                    fail(error.getMessage());
                }
            }
        });
    }

    private void handleNotification(byte[] value) {
        try {
            for (byte[] wire : receiveBuffer.append(value)) dispatchFrame(wire);
        } catch (Exception exception) {
            fail("处理车辆通知失败: " + exception.getMessage());
        }
    }

    private void dispatchFrame(byte[] wire) throws Exception {
        Pending request = pending;
        if (request == null) {
            return;
        }
        byte[] plain;
        if (request.initial) {
            plain = encryption.decryptInitial(wire);
        } else {
            NinebotEncryption2.DecryptedFrame decoded = encryption.decryptFrame(wire);
            if (!decoded.valid) {
                if (request.ignoreMacMismatch) {
                    listener.onLog("忽略配对/切换密钥期间的旧会话响应帧（MAC 不匹配）");
                    return;
                }
                throw new SecurityException("车辆响应 MAC 校验失败");
            }
            if (decoded.counter <= highestReceived) {
                return;
            }
            highestReceived = decoded.counter;
            counter = Math.max(counter, decoded.counter + 1);
            plain = decoded.plain;
        }
        if (plain.length < 7 || plain.length != (plain[2] & 0xFF) + 7) {
            throw new IllegalStateException("车辆响应长度字段不一致");
        }
        if (request.predicate.matches(plain)) {
            pending = null;
            request.timeout.cancel(false);
            request.future.complete(plain);
        } else if (request.interim != null) {
            request.interim.accept(plain);
        }
    }

    private synchronized void completeExceptionally(Pending request, Throwable throwable) {
        if (pending == request) {
            pending = null;
        }
        request.timeout.cancel(false);
        request.future.completeExceptionally(throwable);
    }

    private synchronized void releaseRequestBusy(Pending request) {
        if (request.connection == gatt) busy = false;
    }

    private CompletableFuture<Void> failedVoid(String message) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        future.completeExceptionally(new IllegalStateException(message));
        return future;
    }

    private CompletableFuture<byte[]> failedPair(String message) {
        CompletableFuture<byte[]> future = new CompletableFuture<>();
        future.completeExceptionally(new IllegalStateException(message));
        return future;
    }

    private synchronized void fail(String message) {
        listener.onLog(message);
        disconnect(message);
    }

    private synchronized void handlePermissionRevoked(SecurityException error) {
        disconnect("蓝牙权限已失效，请重新授权后连接", error);
    }

    private synchronized void closeGatt() {
        BluetoothGatt oldGatt = gatt;
        gatt = null;
        tx = null;
        rx = null;
        if (oldGatt != null) {
            try {
                oldGatt.disconnect();
            } catch (SecurityException ignored) {
            } catch (Exception ignored) {
            }
            try {
                oldGatt.close();
            } catch (SecurityException ignored) {
            } catch (Exception ignored) {
            }
        }
    }

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @Override
        public void onCharacteristicWrite(
                BluetoothGatt callbackGatt,
                BluetoothGattCharacteristic characteristic,
                int status
        ) {
            synchronized (GattClient.this) {
                if (callbackGatt != gatt) return;
                clearWriteInProgress();
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    listener.onLog("GATT write status=" + status);
                }
            }
        }

        @Override
        public void onConnectionStateChange(BluetoothGatt callbackGatt, int status, int newState) {
            synchronized (GattClient.this) {
                if (callbackGatt != gatt) return;
                if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                    negotiatedMtu = 23;
                    listener.onStatus("GATT 已连接，正在发现服务…");
                    try {
                        // Fastest path: high connection priority, MTU 247
                        // (frames are ~50 bytes) and service discovery all
                        // fired together instead of waiting for onMtuChanged.
                        try {
                            callbackGatt.requestConnectionPriority(
                                    BluetoothGatt.CONNECTION_PRIORITY_HIGH);
                        } catch (Exception ignored) {
                        }
                        boolean mtuRequested = false;
                        try {
                            mtuRequested = callbackGatt.requestMtu(247);
                        } catch (Exception ignored) {
                        }
                        mtuSettled = !mtuRequested;
                        discoveryStarted = callbackGatt.discoverServices();
                        // Some stacks reject a second GATT op while MTU is
                        // in flight; then discover from onMtuChanged.
                        discoveryPendingOnMtu = !discoveryStarted && mtuRequested;
                        if (!discoveryStarted && !discoveryPendingOnMtu) {
                            fail("服务发现启动失败");
                        }
                    } catch (SecurityException error) {
                        handlePermissionRevoked(error);
                    }
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    disconnect("车辆蓝牙已断开");
                } else if (status != BluetoothGatt.GATT_SUCCESS) {
                    fail("GATT 连接失败，status=" + status);
                }
            }
        }

        @Override
        public void onMtuChanged(BluetoothGatt callbackGatt, int mtu, int status) {
            synchronized (GattClient.this) {
                if (callbackGatt != gatt) return;
                if (status == BluetoothGatt.GATT_SUCCESS && mtu > 23) {
                    negotiatedMtu = mtu;
                }
                mtuSettled = true;
                listener.onLog("MTU=" + mtu + " status=" + status);
                if (discoveryPendingOnMtu && !discoveryStarted) {
                    discoveryPendingOnMtu = false;
                    try {
                        discoveryStarted = callbackGatt.discoverServices();
                        if (!discoveryStarted) fail("服务发现启动失败");
                    } catch (SecurityException error) {
                        handlePermissionRevoked(error);
                    }
                }
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt callbackGatt, int status) {
            synchronized (GattClient.this) {
                if (callbackGatt != gatt) return;
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    fail("服务发现失败，status=" + status);
                    return;
                }
                BluetoothGattService service = callbackGatt.getService(SERVICE_NORDIC);
                UUID txUuid = TX_NORDIC;
                UUID rxUuid = RX_NORDIC;
                if (service == null) {
                    service = callbackGatt.getService(SERVICE_NINEBOT);
                    txUuid = TX_NINEBOT;
                    rxUuid = RX_NINEBOT;
                }
                if (service == null) {
                    logGattInventory(callbackGatt);
                    fail("该设备没有官方 Ninebot GATT 服务；可能是选错 BLE 设备，未发送握手");
                    return;
                } else {
                    listener.onLog("匹配 Ninebot service=" + service.getUuid());
                    tx = service.getCharacteristic(txUuid);
                    rx = service.getCharacteristic(rxUuid);
                }
                if (tx == null || rx == null) {
                    logGattInventory(callbackGatt);
                    fail("Ninebot GATT 服务存在，但没有预期的写入/通知特征");
                    return;
                }
                listener.onLog(
                        String.format(
                                Locale.US,
                                "tx_properties=0x%02x rx_properties=0x%02x",
                                tx.getProperties(),
                                rx.getProperties()
                        )
                );
                enableNotifications();
            }
        }

        @Override
        public void onDescriptorWrite(BluetoothGatt callbackGatt, BluetoothGattDescriptor descriptor, int status) {
            synchronized (GattClient.this) {
                if (callbackGatt != gatt) return;
                clearWriteInProgress();
                if (status == BluetoothGatt.GATT_SUCCESS && CCCD.equals(descriptor.getUuid())) {
                    startHandshake();
                } else {
                    fail("启用车辆通知失败，status=" + status);
                }
            }
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt callbackGatt, BluetoothGattCharacteristic characteristic) {
            synchronized (GattClient.this) {
                if (callbackGatt != gatt) return;
                clearWriteInProgress();
                if (RX_NORDIC.equals(characteristic.getUuid())
                        || RX_NINEBOT.equals(characteristic.getUuid())) {
                    handleNotification(characteristic.getValue());
                }
            }
        }
    };

    private void logGattInventory(BluetoothGatt callbackGatt) {
        int serviceIndex = 0;
        for (BluetoothGattService service : callbackGatt.getServices()) {
            serviceIndex++;
            listener.onLog(
                    "GATT service[" + serviceIndex + "] " + service.getUuid()
            );
            for (BluetoothGattCharacteristic characteristic : service.getCharacteristics()) {
                listener.onLog(
                        String.format(
                                Locale.US,
                                "  char %s properties=0x%02x",
                                characteristic.getUuid(),
                                characteristic.getProperties()
                        )
                );
            }
        }
    }

    public static final class Identity {
        public final byte[] authParameter;
        public final byte[] serialBytes;
        public final String serial;

        Identity(byte[] authParameter, byte[] serialBytes, String serial) {
            this.authParameter = authParameter;
            this.serialBytes = serialBytes;
            this.serial = serial;
        }
    }

    private static final class Pending {
        final FramePredicate predicate;
        final boolean initial;
        final BluetoothGatt connection;
        final CompletableFuture<byte[]> future = new CompletableFuture<>();
        ScheduledFuture<?> timeout;
        JavaConsumer<byte[]> interim;
        int requestCounter;
        boolean ignoreMacMismatch;

        Pending(FramePredicate predicate, boolean initial, BluetoothGatt connection) {
            this.predicate = predicate;
            this.initial = initial;
            this.connection = connection;
        }
    }

    @FunctionalInterface
    private interface FramePredicate {
        boolean matches(byte[] frame);
    }

    @FunctionalInterface
    private interface JavaConsumer<T> {
        void accept(T value);
    }

    private static String maskAddress(String address) {
        if (address == null || address.length() < 5) {
            return "****";
        }
        return "****" + address.substring(address.length() - 5);
    }
}
