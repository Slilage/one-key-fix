package com.yeh.mzmix2024.displayfix.refactor.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Home screen with native recreations of the reference motion set:
 * Liquid Glass state card, Motion spring layout, NumberFlow digits,
 * React Bits staggered title + slow background arcs, Animate UI
 * switch bounce / waiting state, Magic UI press + progress shimmer,
 * Bezier Easing curves throughout. Drag-sort (dnd kit) is not used:
 * this screen has no sortable list.
 */
public final class HomeView extends ScrollView {
    public final TextView statusView;
    public final TextView deviceView;
    public final TextView heroState;
    public final TextView heroSub;
    public final ThickToggleView toggle;
    public final View scanButton;
    public final View pairButton;
    public final View disconnectButton;

    private final NumberFlowView numberFlow;
    private final View progressLine;
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator progressAnim;

    public HomeView(Context context) {
        super(context);
        setBackgroundColor(Theme.BG);
        setFillViewport(true);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(28), dp(42), dp(28), dp(28));
        addView(root, new LayoutParams(-1, -2));

        LinearLayout header = row(context);
        TextView wordmark = text(context, "MZMIX 2024", 13, Theme.GREY, true);
        wordmark.setLetterSpacing(0.32f);
        header.addView(wordmark, new LinearLayout.LayoutParams(0, -2, 1f));
        header.addView(new FormMarkView(context),
                new LinearLayout.LayoutParams(dp(36), dp(36)));
        root.addView(header);
        root.addView(rule(context, 4, 20, 0));

        // React Bits: title characters rise in one by one.
        LinearLayout titleRow = row(context);
        titleRow.setPadding(0, dp(20), 0, dp(4));
        String title = "一键修复";
        for (int i = 0; i < title.length(); i++) {
            TextView ch = text(context, String.valueOf(title.charAt(i)),
                    46, Theme.INK, true);
            ch.setAlpha(0f);
            ch.setTranslationY(dp(26));
            titleRow.addView(ch);
            final int index = i;
            ch.postDelayed(() -> ch.animate().alpha(1f).translationY(0f)
                    .setDuration(480)
                    .setInterpolator(Motion.EASE_OUT_EXPO)
                    .start(), 60L + index * 60L);
        }
        root.addView(titleRow);
        root.addView(text(context, "取消 25 km/h 显示上限 · 车辆重启后关闭",
                15, Theme.GREY, false));

        // Liquid Glass state card.
        GlassPanel card = new GlassPanel(context);
        card.setPadding(dp(22), dp(20), dp(22), dp(20));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.setMargins(0, dp(26), 0, 0);
        card.setLayoutParams(cardLp);

        TextView stateLabel = text(context, "当前状态", 13, Theme.GREY, true);
        stateLabel.setLetterSpacing(0.24f);
        card.addView(stateLabel);

        LinearLayout heroRow = row(context);
        heroRow.setPadding(0, dp(8), 0, 0);
        numberFlow = new NumberFlowView(context);
        heroRow.addView(numberFlow);
        TextView unit = text(context, " km/h", 17, Theme.GREY, true);
        unit.setPadding(dp(6), dp(26), 0, 0);
        heroRow.addView(unit);
        card.addView(heroRow);

        heroState = text(context, "状态未知", 24, Theme.INK, true);
        heroState.setPadding(0, dp(6), 0, 0);
        card.addView(heroState);
        heroSub = text(context, "连接车辆后自动读取当前状态", 15, Theme.GREY, false);
        heroSub.setPadding(0, dp(6), 0, 0);
        card.addView(heroSub);

        LinearLayout switchRow = row(context);
        switchRow.setPadding(0, dp(18), 0, dp(2));
        switchRow.addView(text(context, "一键 25 km/h", 21, Theme.INK, true),
                new LinearLayout.LayoutParams(0, -2, 1f));
        toggle = new ThickToggleView(context);
        switchRow.addView(toggle, new LinearLayout.LayoutParams(dp(86), dp(50)));
        card.addView(switchRow);
        root.addView(card);

        // Magic UI progress shimmer while syncing.
        progressLine = new View(context);
        progressLine.setBackgroundColor(Theme.INK);
        progressLine.setAlpha(0f);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(72), dp(3));
        plp.setMargins(dp(22), dp(10), 0, 0);
        progressLine.setLayoutParams(plp);
        root.addView(progressLine);

        TextView vehicleLabel = text(context, "车辆", 13, Theme.GREY, true);
        vehicleLabel.setLetterSpacing(0.24f);
        vehicleLabel.setPadding(0, dp(20), 0, dp(6));
        root.addView(vehicleLabel);
        deviceView = text(context, "未连接车辆", 21, Theme.INK, true);
        root.addView(deviceView);
        statusView = text(context, "请扫描并连接 Mzmix2024", 15, Theme.GREY, false);
        statusView.setPadding(0, dp(6), 0, dp(6));
        root.addView(statusView);

        root.addView(rule(context, 2, 16, 0));
        scanButton = action(context, "扫描车辆");
        root.addView(scanButton);
        root.addView(rule(context, 2, 0, 0));
        pairButton = action(context, "配对认证");
        root.addView(pairButton);
        root.addView(rule(context, 2, 0, 0));
        disconnectButton = action(context, "断开连接");
        root.addView(disconnectButton);
        root.addView(rule(context, 2, 0, 0));

        TextView tileHint = text(context,
                "下拉控制栏添加「一键25·重构测试」磁贴，点按即开关，不跳转 App，后台自动同步到车辆",
                13, Theme.DIM, false);
        tileHint.setPadding(0, dp(18), 0, dp(8));
        root.addView(tileHint);
        root.addView(text(context,
                "每次连接都需重新配对（按车辆按键确认），不保存密钥；配对会更新车辆连接密钥，另一 App 若无法认证，在那边重新配对即可",
                13, Theme.DIM, false));

        // Entrance: blocks settle in with spring stagger (Motion layout).
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(dp(18));
            final int index = i;
            child.postDelayed(() -> child.animate().alpha(1f).translationY(0f)
                    .setDuration(520)
                    .setInterpolator(Motion.SPRING_SOFT)
                    .start(), 40L + index * 35L);
        }
    }

    public void renderState(boolean desiredKnown, boolean desired, boolean pending) {
        toggle.setChecked(desiredKnown && desired);
        toggle.setPending(pending);
        numberFlow.setValue(desiredKnown && desired ? "∞" : "25");
        String next = !desiredKnown ? "状态未知"
                : desired ? "已开启 · 无上限" : "已关闭 · 25";
        if (!next.equals(heroState.getText().toString())) {
            heroState.setText(next);
            heroState.setScaleX(0.94f);
            heroState.setScaleY(0.94f);
            heroState.setPivotX(0f);
            heroState.animate().scaleX(1f).scaleY(1f)
                    .setDuration(440)
                    .setInterpolator(Motion.SPRING)
                    .start();
        }
        heroSub.setText(!desiredKnown ? "连接车辆后自动读取当前状态"
                : pending ? "开关状态已记录，等待同步到车辆"
                : "已与车辆回读状态一致");
        setProgress(pending);
    }

    private void setProgress(boolean active) {
        if (progressAnim != null) progressAnim.cancel();
        if (!active) {
            progressLine.animate().alpha(0f).setDuration(240)
                    .setInterpolator(Motion.EASE_IN_OUT).start();
            return;
        }
        progressLine.setAlpha(1f);
        int travel = Math.max(dp(120), getWidth() - dp(180));
        progressAnim = ValueAnimator.ofFloat(0f, 1f);
        progressAnim.setDuration(1100);
        progressAnim.setRepeatCount(ValueAnimator.INFINITE);
        progressAnim.setInterpolator(Motion.EASE_IN_OUT);
        progressAnim.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            progressLine.setTranslationX(t * travel);
            progressLine.setAlpha(0.25f + 0.75f * (float) Math.sin(t * Math.PI));
        });
        progressAnim.start();
    }

    // Background form arcs are static: the old 90 s infinite
    // animator invalidated the whole ScrollView every frame and
    // redrew every child with it - the main source of jank.
    @Override protected void onDetachedFromWindow() {
        if (progressAnim != null) progressAnim.cancel();
        super.onDetachedFromWindow();
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float cx = w * 0.92f, cy = h * 0.16f;
        bgPaint.setStyle(Paint.Style.STROKE);
        bgPaint.setStrokeCap(Paint.Cap.ROUND);
        bgPaint.setColor(android.graphics.Color.argb(9, 17, 19, 24));
        bgPaint.setStrokeWidth(dp(18));
        float outer = w * 0.52f;
        canvas.drawArc(new RectF(cx - outer, cy - outer, cx + outer, cy + outer),
                55f, -272f, false, bgPaint);
        float inner = w * 0.32f;
        canvas.drawArc(new RectF(cx - inner, cy - inner, cx + inner, cy + inner),
                -125f, -272f, false, bgPaint);
        super.dispatchDraw(canvas);
    }

    private LinearLayout row(Context context) {
        LinearLayout r = new LinearLayout(context);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private View action(Context context, String label) {
        LinearLayout r = row(context);
        r.setClickable(true);
        r.setFocusable(true);
        r.setPadding(0, dp(14), 0, dp(14));
        r.addView(text(context, label, 19, Theme.INK, true),
                new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = text(context, "→", 22, Theme.INK, true);
        r.addView(arrow);
        // Magic UI micro-interaction: press compresses, arrow nudges,
        // release springs back.
        r.setOnTouchListener((v, e) -> {
            if (!v.isEnabled()) return false;
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.985f).scaleY(0.96f)
                        .setDuration(160).setInterpolator(Motion.EASE_OUT_EXPO).start();
                arrow.animate().translationX(dp(6))
                        .setDuration(200).setInterpolator(Motion.EASE_OUT_EXPO).start();
            } else if (e.getAction() == MotionEvent.ACTION_UP
                    || e.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f)
                        .setDuration(520).setInterpolator(Motion.SPRING).start();
                arrow.animate().translationX(0f)
                        .setDuration(520).setInterpolator(Motion.SPRING).start();
            }
            return false;
        });
        return r;
    }

    private View rule(Context context, int thicknessDp, int topDp, int bottomDp) {
        View v = new View(context);
        v.setBackgroundColor(thicknessDp >= 4 ? Theme.INK : Theme.LINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(thicknessDp));
        lp.setMargins(0, dp(topDp), 0, dp(bottomDp));
        v.setLayoutParams(lp);
        return v;
    }

    private TextView text(Context context, String value, int sizeSp, int color, boolean bold) {
        TextView v = new TextView(context);
        v.setText(value);
        v.setTextSize(sizeSp);
        v.setTextColor(color);
        v.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        v.setLineSpacing(dp(4), 1f);
        v.setIncludeFontPadding(false);
        return v;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
