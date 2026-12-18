package com.yeh.mzmix2024.displayfix;

import android.app.Notification;
import android.content.Context;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;

import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicLong;

// Xiaomi Super Island (HyperOS 3) / focus notification (HyperOS 2)
// adaptation for the tile-sync foreground-service notification, following
// the client-side scheme in Xiaomi's official Super Island developer
// guide (dev.mi.com/xiaomihyperos/documentation/detail?pId=2131): build a
// normal notification, attach pictures through the miui.focus.pics extras
// bundle, and put the param_v2 JSON into extras as miui.focus.param.
// Non-Xiaomi systems simply ignore those extras, so the same notification
// degrades to the plain low-key one everywhere else. This is a local
// notification only; no MIPush or remote push is involved.
final class XiaomiIsland {
    private XiaomiIsland() {}

    // Monotonic update counter so rapid phase updates cannot be shown
    // out of order (param_v2.sequence in the guide).
    private static final AtomicLong SEQUENCE = new AtomicLong();

    // Official query: 0 = no focus notifications, 1 = OS1, 2 = OS2 focus
    // templates, 3 = OS3 Super Island templates.
    static int focusProtocolVersion(Context context) {
        try {
            return Settings.System.getInt(context.getContentResolver(),
                    "notification_focus_protocol", 0);
        } catch (Exception e) {
            return 0;
        }
    }

    // Official query for island support (persist.sys.feature.island).
    static boolean isSupportIsland() {
        try {
            Class<?> clazz = Class.forName("android.os.SystemProperties");
            Method method = clazz.getDeclaredMethod(
                    "getBoolean", String.class, boolean.class);
            Object value = method.invoke(null, "persist.sys.feature.island", false);
            return value instanceof Boolean && (Boolean) value;
        } catch (Exception e) {
            return false;
        }
    }

    // Official query for the per-app focus-notification switch. The guide
    // warns this is a slow call; keep it off the UI thread. Any failure
    // (non-Xiaomi system, missing provider) means "not granted" and the
    // caller silently degrades to the plain notification / tile subtitle.
    static boolean hasFocusPermission(Context context) {
        try {
            Uri uri = Uri.parse("content://miui.statusbar.notification.public");
            Bundle extras = new Bundle();
            extras.putString("package", context.getPackageName());
            Bundle result = context.getContentResolver()
                    .call(uri, "canShowFocus", null, extras);
            return result != null && result.getBoolean("canShowFocus", false);
        } catch (Exception e) {
            return false;
        }
    }

    // Short island title for a sync phase; the full phase text stays as
    // the expanded-state content and the tile subtitle.
    private static String shortStatus(String phase) {
        if (phase.contains("请按车辆按键")) return "请按按键";
        if (phase.contains("扫描")) return "扫描中";
        if (phase.contains("连接中")) return "连接中";
        if (phase.contains("同步中")) return "同步中";
        if (phase.startsWith("已开启")) return "已开启";
        if (phase.startsWith("已关闭")) return "已关闭";
        if (phase.contains("未发现车辆")) return "未发现车辆";
        if (phase.contains("失败")) return "同步失败";
        if (phase.contains("断开")) return "连接断开";
        if (phase.contains("待同步")) return "待同步";
        return phase;
    }

    // Attach the island pictures and param_v2 JSON to a built
    // notification. Every phase update reuses the same notification id
    // with updatable=true and reopen=reopen, so the island updates in
    // place and shows again on the next tile tap after it was removed.
    static void attach(Context context, Notification notification, String phase) {
        try {
            boolean urgent = phase.contains("请按车辆按键");
            boolean finished = phase.startsWith("已开启")
                    || phase.startsWith("已关闭") || phase.contains("失败");
            String shortStatus = shortStatus(phase);

            Bundle pics = new Bundle();
            Icon icon = Icon.createWithResource(context, R.mipmap.ic_launcher);
            pics.putParcelable("miui.focus.pic_imageText", icon);
            pics.putParcelable("miui.focus.pic_ticker", icon);
            pics.putParcelable("miui.focus.pic_aod", icon);
            notification.extras.putBundle("miui.focus.pics", pics);

            JSONObject picInfo = new JSONObject()
                    .put("type", 1)
                    .put("pic", "miui.focus.pic_imageText");
            JSONObject textInfo = new JSONObject()
                    .put("frontTitle", "一键25km/h")
                    .put("title", shortStatus)
                    .put("content", phase)
                    .put("useHighLight", urgent);
            JSONObject bigIslandArea = new JSONObject()
                    .put("imageTextInfoLeft", new JSONObject()
                            .put("type", 1)
                            .put("picInfo", picInfo)
                            .put("textInfo", textInfo))
                    .put("picInfo", picInfo);
            JSONObject paramIsland = new JSONObject()
                    // 2 = action-first while waiting for the vehicle
                    // button, 1 = information-first otherwise.
                    .put("islandProperty", urgent ? 2 : 1)
                    .put("islandTimeout", 300)
                    .put("highlightColor", "#0E9F8A")
                    .put("bigIslandArea", bigIslandArea)
                    .put("smallIslandArea", new JSONObject()
                            .put("picInfo", picInfo));
            JSONObject baseInfo = new JSONObject()
                    .put("title", "一键25km/h")
                    .put("content", phase)
                    .put("colorTitle", "#0E9F8A")
                    .put("type", 2);
            JSONObject paramV2 = new JSONObject()
                    .put("protocol", 1)
                    .put("business", "vehicle_sync")
                    // Summary state first; expand when the user must press
                    // the vehicle button or when the result lands.
                    .put("islandFirstFloat", urgent)
                    .put("enableFloat", urgent || finished)
                    // Minutes; a tile sync is short-lived, never the
                    // 720-minute default.
                    .put("timeout", 5)
                    .put("updatable", true)
                    .put("reopen", "reopen")
                    // Focus permission off: degrade to a normal
                    // notification instead of being filtered out.
                    .put("filterWhenNoPermission", false)
                    .put("sequence", SEQUENCE.incrementAndGet())
                    .put("ticker", shortStatus)
                    .put("tickerPic", "miui.focus.pic_ticker")
                    .put("aodTitle", phase)
                    .put("aodPic", "miui.focus.pic_aod")
                    .put("param_island", paramIsland)
                    .put("baseInfo", baseInfo);
            JSONObject root = new JSONObject().put("param_v2", paramV2);
            notification.extras.putString("miui.focus.param", root.toString());
        } catch (Exception ignored) {
            // Island extras are best-effort; the plain notification and
            // the tile subtitle still carry the phase.
        }
    }
}
