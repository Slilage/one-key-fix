package com.yeh.mzmix2024.displayfix.refactor.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

/**
 * NumberFlow recreation: each character column rolls vertically to
 * its new glyph with a small stagger, clipped to the line height,
 * so "25" rolls into the infinity sign instead of hard-swapping.
 */
public final class NumberFlowView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics fm = new Paint.FontMetrics();
    private final RectF oval = new RectF();
    private String current = "25";
    private String previous = "25";
    private float progress = 1f;
    private android.animation.ValueAnimator animator;

    public NumberFlowView(Context context) {
        super(context);
        paint.setColor(Theme.INK);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(64f * getResources().getDisplayMetrics().scaledDensity);
    }

    public void setValue(String value) {
        if (value.equals(current)) return;
        previous = current;
        current = value;
        if (animator != null) animator.cancel();
        progress = 0f;
        animator = Motion.bezier(0f, 1f, 480, Motion.EASE_OUT_EXPO, v -> {
            progress = v;
            invalidate();
        });
        requestLayout();
    }

    private float charWidth(char c) {
        // MiSans may lack the infinity glyph; draw it manually.
        if (c == '∞') return paint.getTextSize() * 1.05f;
        return paint.measureText(String.valueOf(c));
    }

    private void drawGlyph(Canvas canvas, char c, float x, float baseline, int alpha) {
        paint.setAlpha(alpha);
        if (c != '∞') {
            canvas.drawText(String.valueOf(c), x, baseline, paint);
            return;
        }
        float size = paint.getTextSize();
        float cy = baseline - size * 0.30f;
        float r = size * 0.24f;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(size * 0.10f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setColor(Theme.INK);
        stroke.setAlpha(alpha);
        oval.set(x + size * 0.02f, cy - r * 0.82f,
                x + size * 0.56f, cy + r * 0.82f);
        canvas.drawOval(oval, stroke);
        oval.set(x + size * 0.49f, cy - r * 0.82f,
                x + size * 1.03f, cy + r * 0.82f);
        canvas.drawOval(oval, stroke);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        float w = 0;
        for (int i = 0; i < current.length(); i++) w += charWidth(current.charAt(i));
        paint.getFontMetrics(fm);
        float minW = 96f * getResources().getDisplayMetrics().density;
        setMeasuredDimension((int) Math.ceil(Math.max(w, minW)),
                (int) Math.ceil(fm.descent - fm.ascent));
    }

    @Override protected void onDraw(Canvas canvas) {
        paint.getFontMetrics(fm);
        float baseline = -fm.ascent;
        float lineH = fm.descent - fm.ascent;
        int cols = Math.max(current.length(), previous.length());
        float x = 0;
        canvas.save();
        canvas.clipRect(0, 0, getWidth(), getHeight());
        for (int i = 0; i < cols; i++) {
            char newC = i < current.length() ? current.charAt(i) : ' ';
            char oldC = i < previous.length() ? previous.charAt(i) : ' ';
            float w = charWidth(newC);
            // Stagger: later columns start slightly after earlier ones.
            float local = Math.max(0f, Math.min(1f, progress * 1.25f - i * 0.12f));
            if (oldC != newC && local < 1f) {
                drawGlyph(canvas, oldC, x + (w - charWidth(oldC)) / 2f, baseline - local * lineH * 0.9f,
                        (int) (255 * (1f - local)));
                drawGlyph(canvas, newC, x, baseline + (1f - local) * lineH * 0.9f,
                        (int) (255 * local));
                paint.setAlpha(255);
            } else {
                drawGlyph(canvas, newC, x, baseline, 255);
            }
            x += w;
        }
        canvas.restore();
    }
}
