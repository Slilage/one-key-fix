package com.yeh.mzmix2024.displayfix.refactor.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import java.util.function.Consumer;

/** Thick black outline switch on light ground: filled black, white knob when on. */
public final class ThickToggleView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean checked;
    private float pos;
    private float lastPos;
    private float stretch;
    private boolean pending;
    private float pendingPhase;
    private ValueAnimator animator;
    private ValueAnimator pendingAnim;
    public Consumer<Boolean> listener;

    public ThickToggleView(Context context) {
        super(context);
        setClickable(true);
        setOnClickListener(v -> {
            if (isEnabled() && listener != null) listener.accept(!checked);
        });
    }

    public void setChecked(boolean c) {
        if (checked == c && Math.abs(pos - (c ? 1f : 0f)) < 0.001f) { invalidate(); return; }
        checked = c;
        if (animator != null) animator.cancel();
        // Animate UI / Motion: spring with overshoot, knob stretches
        // with velocity like liquid, then settles.
        animator = Motion.spring(pos, c ? 1f : 0f, 440, v -> {
            stretch = Math.min(0.45f, Math.abs(v - lastPos) * 6f);
            lastPos = pos;
            pos = v;
            invalidate();
        });
    }

    /** Waiting state: knob pulses while syncing to the vehicle. */
    public void setPending(boolean p) {
        if (pending == p) return;
        pending = p;
        if (pendingAnim != null) pendingAnim.cancel();
        if (p) {
            pendingAnim = ValueAnimator.ofFloat(0f, 1f);
            pendingAnim.setDuration(900);
            pendingAnim.setRepeatCount(ValueAnimator.INFINITE);
            pendingAnim.setRepeatMode(ValueAnimator.REVERSE);
            pendingAnim.setInterpolator(Motion.EASE_IN_OUT);
            pendingAnim.addUpdateListener(x -> {
                pendingPhase = (float) x.getAnimatedValue();
                invalidate();
            });
            pendingAnim.start();
        } else {
            pendingPhase = 0f;
            invalidate();
        }
    }

    private static int mix(int from, int to, float t) {
        return Color.rgb(
                (int) (Color.red(from) + (Color.red(to) - Color.red(from)) * t),
                (int) (Color.green(from) + (Color.green(to) - Color.green(from)) * t),
                (int) (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t));
    }

    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float thick = h * 0.085f;
        // Track fill: black -> white.
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(mix(android.graphics.Color.rgb(228, 232, 238), Theme.INK, Math.max(0f, Math.min(1f, pos))));
        canvas.drawRoundRect(0, 0, w, h, h / 2f, h / 2f, paint);
        // Thick outline.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(thick);
        paint.setColor(Theme.INK);
        float inset = thick / 2f;
        canvas.drawRoundRect(inset, inset, w - inset, h - inset,
                (h - thick) / 2f, (h - thick) / 2f, paint);
        // Knob: white -> black, stretches with spring velocity,
        // breathes while pending.
        float knob = h - thick * 2.6f;
        float clamped = Math.max(0f, Math.min(1f, pos));
        float x = thick * 1.3f + clamped * (w - knob - thick * 2.6f);
        float pulse = pending ? 1f - 0.16f * pendingPhase : 1f;
        float kw = knob * (1f + stretch) * pulse;
        float kh = knob * (1f - stretch * 0.35f) * pulse;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Theme.WHITE);
        canvas.drawRoundRect(x + knob / 2f - kw / 2f, h / 2f - kh / 2f,
                x + knob / 2f + kw / 2f, h / 2f + kh / 2f, kh / 2f, kh / 2f, paint);
        stretch *= 0.82f;
    }
}
