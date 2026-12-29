package com.yeh.mzmix2024.displayfix.refactor.ui;

import android.animation.ValueAnimator;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

import java.util.function.Consumer;

/**
 * Native recreations of the reference web motion libraries:
 * Motion (spring), Bezier Easing (cubic-bezier curves),
 * Animate UI (switch bounce), Magic UI (micro-interactions).
 */
public final class Motion {
    /** cubic-bezier(0.16, 1, 0.3, 1) - fast start, long soft landing. */
    public static final Interpolator EASE_OUT_EXPO =
            new PathInterpolator(0.16f, 1f, 0.3f, 1f);
    /** cubic-bezier(0.65, 0, 0.35, 1) - symmetric in/out. */
    public static final Interpolator EASE_IN_OUT =
            new PathInterpolator(0.65f, 0f, 0.35f, 1f);
    /** cubic-bezier(0.34, 1.56, 0.64, 1) - slight overshoot. */
    public static final Interpolator EASE_OUT_BACK =
            new PathInterpolator(0.34f, 1.56f, 0.64f, 1f);

    private Motion() {}

    /**
     * Damped-spring interpolator (Motion-style): overshoots the target
     * then settles, instead of stopping dead like a bezier curve.
     * f(t) = 1 - e^(-5.2t) * (cos(8.5t) + 0.61*sin(8.5t))
     */
    public static final Interpolator SPRING = t -> {
        if (t >= 1f) return 1f;
        double decay = Math.exp(-5.2 * t);
        return (float) (1.0 - decay * (Math.cos(8.5 * t) + 0.61 * Math.sin(8.5 * t)));
    };

    /** Softer spring for layout changes: less overshoot, longer settle. */
    public static final Interpolator SPRING_SOFT = t -> {
        if (t >= 1f) return 1f;
        double decay = Math.exp(-4.2 * t);
        return (float) (1.0 - decay * (Math.cos(6.0 * t) + 0.7 * Math.sin(6.0 * t)));
    };

    public static ValueAnimator spring(float from, float to, long durationMs,
                                       Consumer<Float> onUpdate) {
        ValueAnimator a = ValueAnimator.ofFloat(from, to);
        a.setDuration(durationMs);
        a.setInterpolator(SPRING);
        a.addUpdateListener(x -> onUpdate.accept((float) x.getAnimatedValue()));
        a.start();
        return a;
    }

    public static ValueAnimator bezier(float from, float to, long durationMs,
                                       Interpolator curve, Consumer<Float> onUpdate) {
        ValueAnimator a = ValueAnimator.ofFloat(from, to);
        a.setDuration(durationMs);
        a.setInterpolator(curve);
        a.addUpdateListener(x -> onUpdate.accept((float) x.getAnimatedValue()));
        a.start();
        return a;
    }
}
