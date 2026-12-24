package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import com.laki.keyboard.utils.ui.PaintUtils;

/**
 * Rhythm Wave Graph - displays typing rhythm with wavy animation and professional styling.
 * Features multi-layer waves, gradient fills, and animated effects.
 */
public class RhythmWaveGraph {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    public static void draw(Canvas canvas, RectF bounds, float progress, int color, float density) {
        float w = bounds.width();
        float h = bounds.height();
        float cy = bounds.centerY();
        float x_offset = bounds.left;
        float y_offset = bounds.top;
        
        // Draw background grid
        drawWaveGrid(canvas, bounds, density);
        
        // Draw multiple wave layers
        drawWaveLayers(canvas, x_offset, y_offset, w, cy, h, progress, color, density);
        
        // Draw center baseline
        drawBaseline(canvas, bounds, density);
        
        // Draw statistics and labels
        drawWaveStatistics(canvas, bounds, progress, color, density);
    }
    
    private static void drawWaveGrid(Canvas canvas, RectF bounds, float density) {
        paint.setColor(0x10FFFFFF);
        paint.setStrokeWidth(0.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        
        // Horizontal divisions
        for (int i = 0; i <= 4; i++) {
            float y = bounds.top + (i / 4f) * bounds.height();
            canvas.drawLine(bounds.left, y, bounds.right, y, paint);
        }
        
        // Vertical divisions
        for (int i = 0; i <= 8; i++) {
            float x = bounds.left + (i / 8f) * bounds.width();
            canvas.drawLine(x, bounds.top, x, bounds.bottom, paint);
        }
    }
    
    private static void drawWaveLayers(Canvas canvas, float x_offset, float y_offset, float w, float cy, float h, float progress, int color, float density) {
        long currentTime = System.currentTimeMillis();
        
        // Draw outer glow wave
        drawWave(canvas, x_offset, y_offset, w, cy, h, progress, color, currentTime, 0.15f, 1.5f * density, 80, 2.5f);
        
        // Draw mid-tone wave
        drawWave(canvas, x_offset, y_offset, w, cy, h, progress, color, currentTime, 0.25f, 2.2f * density, 140, 1.5f);
        
        // Draw main wave
        drawWave(canvas, x_offset, y_offset, w, cy, h, progress, color, currentTime, 0.35f, 2.8f * density, 180, 2.0f);
    }
    
    private static void drawWave(Canvas canvas, float x_offset, float y_offset, float w, float cy, float h, float progress, int color, long currentTime, float intensity, float strokeWidth, int alpha, float frequency) {
        Path path = new Path();
        float[] wavePoints = new float[202]; // x, y pairs for 101 points
        
        for (int i = 0; i < 101; i++) {
            float x = x_offset + (i / 100f) * w;
            
            // Multi-frequency wave for natural motion
            float noise = (float) (Math.sin((i / 5f) + (currentTime / (150f * frequency))) * (h / 3f) * intensity +
                          Math.sin((i / 8f) + (currentTime / (300f * frequency))) * (h / 6f) * intensity * 0.7f);
            
            float y = cy + noise * progress;
            
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        
        // Draw wave with stroke
        paint.setColor(color);
        paint.setAlpha(alpha);
        paint.setStrokeWidth(strokeWidth);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(path, paint);
    }
    
    private static void drawBaseline(Canvas canvas, RectF bounds, float density) {
        paint.setColor(0x20FFFFFF);
        paint.setStrokeWidth(1 * density);
        paint.setStyle(Paint.Style.STROKE);
        float cy = bounds.centerY();
        canvas.drawLine(bounds.left, cy, bounds.right, cy, paint);
        
        // Add center indicator dots
        paint.setColor(0x30FFFFFF);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i <= 4; i++) {
            float x = bounds.left + (i / 4f) * bounds.width();
            canvas.drawCircle(x, cy, 1.5f * density, paint);
        }
    }
    
    private static void drawWaveStatistics(Canvas canvas, RectF bounds, float progress, int color, float density) {
        if (progress > 0.7f) {
            // Sync status label
            String syncLabel = "SYNC: STABLE";
            paint.setColor(0x70000000);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextSize(9 * density);
            float syncWidth = paint.measureText(syncLabel);
            
            canvas.drawRoundRect(bounds.left + 3 * density, bounds.bottom - 15 * density, bounds.left + syncWidth + 8 * density, bounds.bottom - 3 * density, 2 * density, 2 * density, paint);
            
            PaintUtils.setupTextPaint(null, paint, Color.WHITE, 9f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
            paint.setTextSize(9 * density);
            paint.setColor(Color.WHITE);
            canvas.drawText(syncLabel, bounds.left + 5 * density, bounds.bottom - 5 * density, paint);
            
            // Flow timing label
            String flowLabel = "FLOW: 142ms";
            float flowWidth = paint.measureText(flowLabel);
            
            paint.setColor(0x70000000);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(bounds.right - flowWidth - 8 * density, bounds.bottom - 15 * density, bounds.right - 3 * density, bounds.bottom - 3 * density, 2 * density, 2 * density, paint);
            
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.RIGHT);
            PaintUtils.setupTextPaint(null, paint, Color.WHITE, 9f, PaintUtils.TF_BOLD, Paint.Align.RIGHT);
            paint.setTextSize(9 * density);
            canvas.drawText(flowLabel, bounds.right - 5 * density, bounds.bottom - 5 * density, paint);
            
            // Wave amplitude indicator
            if (progress > 0.85f) {
                paint.setColor(color);
                paint.setAlpha(100);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawRoundRect(bounds.left + 3 * density, bounds.top + 3 * density, bounds.left + 50 * density, bounds.top + 12 * density, 2 * density, 2 * density, paint);
                
                paint.setColor(Color.WHITE);
                paint.setTextAlign(Paint.Align.CENTER);
                PaintUtils.setupTextPaint(null, paint, Color.WHITE, 8f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
                paint.setTextSize(8 * density);
                canvas.drawText("ACTIVE", bounds.left + 26.5f * density, bounds.top + 10 * density, paint);
            }
        }
    }
}
