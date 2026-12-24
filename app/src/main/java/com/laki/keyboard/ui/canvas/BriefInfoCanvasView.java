package com.laki.keyboard.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.Graphs;

public class BriefInfoCanvasView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float density;
    private int color = Graphs.COLOR_BLUE;
    private String title = "";
    private float animProgress = 0f;
    private long startTime;

    public BriefInfoCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.density = getResources().getDisplayMetrics().density;
        this.startTime = System.currentTimeMillis();
    }

    public void setData(String title, int color) {
        this.title = title != null ? title : "";
        this.color = color;
        this.startTime = System.currentTimeMillis();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w == 0 || h == 0) return;

        long elapsed = System.currentTimeMillis() - startTime;
        animProgress = Math.min(1.0f, elapsed / 800f);
        float t = animProgress * animProgress * (3 - 2 * animProgress);

        RectF rect = new RectF(0, 0, w, h);
        int endColor = (color & 0x00FFFFFF) | 0x22000000;
        int[] gradientColors = {color, endColor};
        PaintUtils.setGradient(paint, 0, 0, w, h, gradientColors, Shader.TileMode.CLAMP);
        canvas.drawRoundRect(rect, 32 * density, 32 * density, paint);
        paint.setShader(null);

        PaintUtils.setupStrokePaint(getContext(), paint, Color.WHITE, 1f);
        paint.setAlpha(40);
        canvas.drawRoundRect(rect, 32 * density, 32 * density, paint);

        paint.setAlpha((int) (20 * t));
        paint.setStrokeWidth(1.5f * density);
        path.reset();
        for (int i = 0; i < 5; i++) {
            float startX = (w * 0.4f) + (i * 30 * density * t);
            path.moveTo(startX, 0);
            path.lineTo(w, (h * 0.2f) + (i * 20 * density));
        }
        canvas.drawPath(path, paint);

        PaintUtils.setupTextPaint(getContext(), paint, Color.WHITE, 120f, PaintUtils.TF_BLACK, Paint.Align.LEFT);
        paint.setAlpha((int) (30 * t));
        if (!title.isEmpty()) {
            String initial = title.substring(0, 1).toUpperCase();
            canvas.drawText(initial, w - 80 * density, h / 2 + 40 * density, paint);
        }

        PaintUtils.setupTextPaint(getContext(), paint, Color.WHITE, 24f, PaintUtils.TF_BLACK, Paint.Align.LEFT);
        canvas.drawText(title.toUpperCase(), 32 * density, h / 2 + 8 * density, paint);

        PaintUtils.setupTextPaint(getContext(), paint, Color.WHITE, 12f, PaintUtils.TF_MEDIUM, Paint.Align.LEFT);
        paint.setAlpha(180);
        canvas.drawText("ANALYTICS INSIGHT", 32 * density, h / 2 - 20 * density, paint);

        if (animProgress < 1.0f) invalidate();
    }
}
