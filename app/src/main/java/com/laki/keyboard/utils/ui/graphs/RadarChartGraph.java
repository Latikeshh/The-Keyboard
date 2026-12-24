package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;

/**
 * Radar Chart Graph - displays multi-dimensional data as radar/spider web chart.
 * Features gradient fills, smooth animations, and professional styling.
 */
public class RadarChartGraph {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    public static void draw(Canvas canvas, RectF bounds, float[] values, String[] labels, float progress, int color, float density) {
        float cx = bounds.centerX();
        float cy = bounds.centerY();
        float radius = Math.min(bounds.width(), bounds.height()) / 2 - 40 * density;
        int count = values.length;
        double step = 2 * Math.PI / count;
        
        // Draw background grid with gradient
        drawBackgroundGrid(canvas, cx, cy, radius, count, step, density);
        
        // Draw data polygon with gradient fill
        drawDataPolygon(canvas, cx, cy, radius, values, progress, step, color, density);
        
        // Draw axis lines
        drawAxisLines(canvas, cx, cy, radius, count, step, density);
        
        // Draw labels
        drawLabels(canvas, cx, cy, radius, labels, step, density);
        
        // Draw data point indicators
        drawDataPoints(canvas, cx, cy, radius, values, progress, step, color, density);
    }
    
    private static void drawBackgroundGrid(Canvas canvas, float cx, float cy, float radius, int count, double step, float density) {
        // Draw concentric circles
        for (int i = 1; i <= 4; i++) {
            float r = radius * (i / 4f);
            paint.setColor(0xFF333336);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(0.5f * density);
            canvas.drawCircle(cx, cy, r, paint);
        }
        
        // Draw radial lines
        for (int i = 0; i < count; i++) {
            float x = (float) (cx + radius * Math.sin(i * step));
            float y = (float) (cy - radius * Math.cos(i * step));
            paint.setColor(0x22FFFFFF);
            paint.setStrokeWidth(0.5f * density);
            canvas.drawLine(cx, cy, x, y, paint);
        }
    }
    
    private static void drawDataPolygon(Canvas canvas, float cx, float cy, float radius, float[] values, float progress, double step, int color, float density) {
        Path dataPath = new Path();
        int count = values.length;
        
        for (int i = 0; i < count; i++) {
            float r = radius * values[i] * progress;
            float x = (float) (cx + r * Math.sin(i * step));
            float y = (float) (cy - r * Math.cos(i * step));
            
            if (i == 0) dataPath.moveTo(x, y);
            else dataPath.lineTo(x, y);
        }
        dataPath.close();
        
        // Gradient fill
        int[] fillColors = {(color & 0x00FFFFFF) | 0x50000000, (color & 0x00FFFFFF) | 0x20000000};
        paint.setShader(new RadialGradient(cx, cy, radius, fillColors, null, Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(dataPath, paint);
        paint.setShader(null);
        
        // Border with glow
        paint.setColor(color);
        paint.setAlpha((int)(120 * progress));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(dataPath, paint);
        
        // Highlight
        paint.setColor(Color.WHITE);
        paint.setAlpha((int)(80 * progress));
        paint.setStrokeWidth(1 * density);
        canvas.drawPath(dataPath, paint);
    }
    
    private static void drawAxisLines(Canvas canvas, float cx, float cy, float radius, int count, double step, float density) {
        paint.setColor(0xFF222224);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1 * density);
        
        for (int i = 0; i < count; i++) {
            float x = (float) (cx + radius * Math.sin(i * step));
            float y = (float) (cy - radius * Math.cos(i * step));
            canvas.drawLine(cx, cy, x, y, paint);
        }
    }
    
    private static void drawLabels(Canvas canvas, float cx, float cy, float radius, String[] labels, double step, float density) {
        int count = labels.length;
        PaintUtils.setupTextPaint(null, paint, GraphUtils.COLOR_TEXT_DIM, 10f, PaintUtils.TF_NORMAL, Paint.Align.CENTER);
        paint.setTextSize(9 * density);
        
        for (int i = 0; i < count; i++) {
            float lx = (float) (cx + (radius + 25 * density) * Math.sin(i * step));
            float ly = (float) (cy - (radius + 25 * density) * Math.cos(i * step));
            canvas.drawText(labels[i], lx, ly, paint);
        }
    }
    
    private static void drawDataPoints(Canvas canvas, float cx, float cy, float radius, float[] values, float progress, double step, int color, float density) {
        if (progress < 0.7f) return;
        
        int count = values.length;
        for (int i = 0; i < count; i++) {
            float r = radius * values[i] * progress;
            float x = (float) (cx + r * Math.sin(i * step));
            float y = (float) (cy - r * Math.cos(i * step));
            
            // Glow
            paint.setColor(color);
            paint.setAlpha((int)(60 * progress));
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(x, y, 6 * density, paint);
            
            // Center
            paint.setColor(Color.WHITE);
            paint.setAlpha(255);
            canvas.drawCircle(x, y, 2.5f * density, paint);
            
            // Border
            paint.setColor(color);
            paint.setAlpha(200);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1 * density);
            canvas.drawCircle(x, y, 4 * density, paint);
        }
    }
}
