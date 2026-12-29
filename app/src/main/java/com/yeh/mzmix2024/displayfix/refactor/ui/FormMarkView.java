package com.yeh.mzmix2024.displayfix.refactor.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * The form mark: two broken concentric arcs in one thick black stroke
 * around a solid centre. Same element as the launcher icon and splash.
 */
public final class FormMarkView extends View {
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float rotationDeg;

    public FormMarkView(Context context) {
        super(context);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setColor(Theme.INK);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(Theme.INK);
    }

    public void setRotationDeg(float deg) {
        rotationDeg = deg;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float thick = size * 0.105f;
        stroke.setStrokeWidth(thick);
        canvas.save();
        canvas.rotate(rotationDeg, cx, cy);
        float outer = size / 2f - thick / 2f;
        canvas.drawArc(new RectF(cx - outer, cy - outer, cx + outer, cy + outer),
                55f, -272f, false, stroke);
        float inner = size * 0.305f;
        canvas.drawArc(new RectF(cx - inner, cy - inner, cx + inner, cy + inner),
                -125f, -272f, false, stroke);
        canvas.drawCircle(cx, cy, size * 0.072f, fill);
        canvas.restore();
    }
}
