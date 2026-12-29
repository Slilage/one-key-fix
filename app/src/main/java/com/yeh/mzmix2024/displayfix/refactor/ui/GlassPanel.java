package com.yeh.mzmix2024.displayfix.refactor.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.widget.LinearLayout;

/**
 * Liquid Glass card on a light ground: near-white translucent body,
 * bright specular top edge, thin grey refraction rim, one static
 * diagonal sheen. Everything is cached in onSizeChanged and nothing
 * animates at rest, so the card costs zero redraws between states
 * (the old infinite sheen animator invalidated the whole card and
 * allocated two gradients + a path every frame).
 */
public final class GlassPanel extends LinearLayout {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path clip = new Path();
    private final Path topEdge = new Path();
    private float radius;

    public GlassPanel(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setWillNotDraw(false);
        rim.setStyle(Paint.Style.STROKE);
        sheen.setStyle(Paint.Style.FILL);
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        float density = getResources().getDisplayMetrics().density;
        radius = 30f * density;
        rect.set(1f, 1f, w - 1f, h - 1f);
        fill.setShader(new LinearGradient(0, 0, 0, h,
                Color.argb(235, 255, 255, 255),
                Color.argb(200, 248, 250, 253), Shader.TileMode.CLAMP));
        float cx = w * 0.72f;
        sheen.setShader(new LinearGradient(cx - w * 0.38f, 0, cx + w * 0.38f, h,
                new int[]{Color.TRANSPARENT, Color.argb(90, 255, 255, 255),
                        Color.TRANSPARENT},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        clip.reset();
        clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
        topEdge.reset();
        topEdge.moveTo(rect.left, rect.top + radius);
        topEdge.arcTo(new RectF(rect.left, rect.top,
                rect.left + 2 * radius, rect.top + 2 * radius), 180f, 90f);
        topEdge.lineTo(rect.right - radius, rect.top);
        topEdge.arcTo(new RectF(rect.right - 2 * radius, rect.top,
                rect.right, rect.top + 2 * radius), 270f, 90f);
    }

    @Override protected void onDraw(Canvas canvas) {
        float density = getResources().getDisplayMetrics().density;
        canvas.drawRoundRect(rect, radius, radius, fill);
        canvas.save();
        canvas.clipPath(clip);
        canvas.drawRect(rect, sheen);
        canvas.restore();
        rim.setStrokeWidth(1.2f * density);
        rim.setColor(Color.argb(255, 214, 220, 230));
        canvas.drawRoundRect(rect, radius, radius, rim);
        rim.setStrokeWidth(1.8f * density);
        rim.setColor(Color.WHITE);
        canvas.drawPath(topEdge, rim);
        super.onDraw(canvas);
    }
}
