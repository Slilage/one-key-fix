package com.yeh.mzmix2024.displayfix.refactor.tile;
import com.yeh.mzmix2024.displayfix.refactor.data.StateStore;
import com.yeh.mzmix2024.displayfix.refactor.session.VehicleSession;
import com.yeh.mzmix2024.displayfix.refactor.ui.MainActivity;
import com.yeh.mzmix2024.displayfix.refactortest.R;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

// Foreground service that carries one tile-tap sync (scan, fresh pairing,
// read, write desired, read back) without opening the app. It stops itself
// and removes its notification as soon as the sync finishes, whether it
// succeeded or failed; the tile subtitle keeps the final state.
//
// Android limits, checked against the official docs: on Android 12+ a
// background foreground-service start needs an exemption; a QS tile tap is
// a user action on a UI element related to the app, which is on the
// exemption list, but some Android 14 builds were reported to reject tile
// starts with ForegroundServiceStartNotAllowedException. The tile catches
// that and degrades to desired + pending-sync instead of crashing. On
// Android 14+ the connectedDevice type also requires the
// FOREGROUND_SERVICE_CONNECTED_DEVICE permission plus a granted Bluetooth
// runtime permission, so the tile checks Bluetooth permission before
// starting this service. The notification permission must stay granted:
// without it HyperOS does not keep this service alive long enough for
// the tile switch to sync, which the user confirmed on device.
public final class TileSyncService extends Service implements VehicleSession.Observer {
    private static final String CHANNEL_ID = "tile_sync";
    private static final int NOTIFICATION_ID = 25;
    // Keep the final notification briefly so the result is seen,
    // then remove it; the tile subtitle keeps the final state.
    private static final long RESULT_LINGER_MS = 2500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private VehicleSession session;
    private boolean foregroundStarted;
    private int stopGeneration;

    public static void start(Context context) {
        Intent intent = new Intent(context, TileSyncService.class);
        if (Build.VERSION.SDK_INT >= 26) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // A new tile tap cancels any pending result-linger stop.
        TileRefresher.register(this);
        stopGeneration++;
        handler.removeCallbacksAndMessages(null);
        session = VehicleSession.get(this);
        session.addObserver(this);
        if (!foregroundStarted) {
            try {
                Notification notification = buildNotification(currentText());
                if (Build.VERSION.SDK_INT >= 29) {
                    startForeground(NOTIFICATION_ID, notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
                } else {
                    startForeground(NOTIFICATION_ID, notification);
                }
                foregroundStarted = true;
            } catch (RuntimeException e) {
                // Missing type prerequisite (for example Bluetooth
                // permission revoked between the tile check and here).
                // Keep desired pending and tell the user via the tile.
                StateStore.setPhase(this, "同步失败 · 打开 App 处理");
                session.removeObserver(this);
                stopSelf();
                return START_NOT_STICKY;
            }
        } else {
            updateNotification();
        }
        // If a sync is already running (busy tile taps, or a manual app
        // flow), this only attaches a completion and refreshes the
        // notification; it never starts a second scan or connection.
        session.syncDesired(success -> {
            // Show the confirmed result on the notification for a
            // moment, then take it down; a fresh tile tap in between
            // bumps stopGeneration and keeps the service alive.
            updateNotification();
            int generation = stopGeneration;
            handler.postDelayed(() -> {
                if (generation != stopGeneration) return;
                session.removeObserver(this);
                stopForeground(STOP_FOREGROUND_REMOVE);
                foregroundStarted = false;
                stopSelf();
            }, RESULT_LINGER_MS);
        });
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (session != null) session.removeObserver(this);
        super.onDestroy();
    }

    @Override
    public void onSessionChanged() {
        if (foregroundStarted) updateNotification();
    }

    private String currentText() {
        String phase = StateStore.phase(this);
        if (phase != null && !phase.isEmpty()) return phase;
        boolean desired = StateStore.desired(this);
        return desired ? "已开启 · 待同步" : "已关闭 · 待同步";
    }

    private Notification buildNotification(String text) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26 && nm != null
                && nm.getNotificationChannel(CHANNEL_ID) == null) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "磁贴同步",
                    NotificationManager.IMPORTANCE_LOW);
            channel.setShowBadge(false);
            channel.setSound(null, null);
            channel.enableVibration(false);
            nm.createNotificationChannel(channel);
        }
        // Tapping the notification may open the app; tapping the tile
        // itself never does.
        Intent open = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pending = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        return builder
                .setSmallIcon(Icon.createWithResource(this, R.drawable.ic_tile))
                .setContentTitle("一键25·重构测试")
                .setContentText(text)
                .setContentIntent(pending)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build();
    }

    private void updateNotification() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm == null) return;
        try {
            nm.notify(NOTIFICATION_ID, buildNotification(currentText()));
        } catch (RuntimeException ignored) {
        }
    }
}
