package com.yeh.mzmix2024.displayfix.refactor.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

/**
 * Two-second splash, no text: the form mark rotates 720 degrees about
 * its own centre with ease-in-out (1.65 s), then the splash fades while
 * the home screen settles in (0.35 s). ValueAnimator is vsync-driven,
 * so it runs at the display refresh rate (60 fps).
 */
public final class SplashView extends FrameLayout {
    private static final long TOTAL_MS = 2000;
    private static final float ROTATE_FRACTION = 0.825f;
    private final FormMarkView mark;

    public SplashView(Context context) {
        super(context);
        setBackgroundColor(Theme.BG);
        mark = new FormMarkView(context);
        int size = Math.round(184 * getResources().getDisplayMetrics().density);
        LayoutParams lp = new LayoutParams(size, size);
        lp.gravity = android.view.Gravity.CENTER;
        addView(mark, lp);
    }

    private static float easeInOut(float t) {
        return t < 0.5f ? 4f * t * t * t
                : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
    }

    public void play(final View home, final Runnable onDone) {
        home.setAlpha(0f);
        home.setScaleX(0.985f);
        home.setScaleY(0.985f);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(TOTAL_MS);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            if (t <= ROTATE_FRACTION) {
                float e = easeInOut(t / ROTATE_FRACTION);
                mark.setRotationDeg(720f * e);
                float s = 0.92f + 0.08f * e;
                mark.setScaleX(s);
                mark.setScaleY(s);
            } else {
                float f = (t - ROTATE_FRACTION) / (1f - ROTATE_FRACTION);
                mark.setRotationDeg(720f);
                float s = 1f + 0.05f * f;
                mark.setScaleX(s);
                mark.setScaleY(s);
                setAlpha(1f - f);
                home.setAlpha(f);
                float hs = 0.985f + 0.015f * f;
                home.setScaleX(hs);
                home.setScaleY(hs);
            }
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                home.setAlpha(1f);
                home.setScaleX(1f);
                home.setScaleY(1f);
                setVisibility(GONE);
                if (onDone != null) onDone.run();
            }
        });
        animator.start();
    }
}
