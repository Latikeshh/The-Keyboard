package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;

import java.util.Locale;

/**
 * Circular Progress Graph - displays progress as an animated circular indicator.
 * Features shadow effects, smooth animations, and professional styling.
 */
public class CircularProgressGraph {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    public static void draw(Canvas canvas, RectF bounds, float current, float target, int color, String label, float density) {
        float cx = bounds.centerX();
        float cy = bounds.centerY();
        float r = Math.min(bounds.width(), bounds.height()) / 2 - 12 * density;
        float progress = current / target;
        
        // Draw shadow
        drawShadow(canvas, cx, cy, r, density);
        
        // Draw background circle
        drawBackgroundCircle(canvas, cx, cy, r, density);
        
        // Draw progress arc with gradient
        drawProgressArc(canvas, cx, cy, r, progress, color, density);
        
        // Draw center content
        drawCenterContent(canvas, cx, cy, r, progress, color, label, density);
        
        // Draw label if provided
        if (label != null && !label.isEmpty()) {
            drawLabel(canvas, bounds, label, density);
        }
    }
    
    private static void drawShadow(Canvas canvas, float cx, float cy, float r, float density) {
        paint.setColor(0x4B000000);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy + 4 * density, r + 2 * density, paint);
    }
    
    private static void drawBackgroundCircle(Canvas canvas, float cx, float cy, float r, float density) {
        // Gradient background
        int[] colors = {0xFF1E1E21, 0xFF15151A};
        paint.setShader(new RadialGradient(cx, cy, r, colors, null, Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, r, paint);
        paint.setShader(null);
        
        // Border
        paint.setColor(0xFF333336);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1 * density);
        canvas.drawCircle(cx, cy, r, paint);
    }
    
    private static void drawProgressArc(Canvas canvas, float cx, float cy, float r, float progress, int color, float density) {
        float strokeWidth = 10 * density;
        float arcRadius = r - strokeWidth / 2;
        
        RectF arcBounds = new RectF(cx - arcRadius, cy - arcRadius, cx + arcRadius, cy + arcRadius);
        
        // Glow layer
        paint.setColor(color);
        paint.setAlpha((int)(50 * progress));
        paint.setStrokeWidth(strokeWidth + 3 * density);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawArc(arcBounds, -90, 360 * progress, false, paint);
        
        // Gradient main arc
        int[] arcColors = {color, adjustBrightness(color, 0.7f)};
        paint.setShader(new LinearGradient(
                cx - arcRadius, cy - arcRadius,
                cx + arcRadius, cy + arcRadius,
                arcColors, null, Shader.TileMode.CLAMP));
        paint.setAlpha(255);
        paint.setStrokeWidth(strokeWidth);
        canvas.drawArc(arcBounds, -90, 360 * progress, false, paint);
        paint.setShader(null);
        
        // Highlight on arc
        paint.setColor(Color.WHITE);
        paint.setAlpha((int)(70 * progress));
        paint.setStrokeWidth(1.5f * density);
        canvas.drawArc(arcBounds, -90, 360 * progress, false, paint);
    }
    
    private static void drawCenterContent(Canvas canvas, float cx, float cy, float r, float progress, int color, String label, float density) {
        // Draw center circle background
        float innerR = r / 2.5f;
        paint.setColor(0xFF0F0F12);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, innerR, paint);
        
        // Border
        paint.setColor(color);
        paint.setAlpha(100);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1 * density);
        canvas.drawCircle(cx, cy, innerR, paint);
        
        // Percentage text
        float percentValue = progress * 100f;
        String percentText = String.format(Locale.US, "%.0f%%", percentValue);
        
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 24f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
        paint.setTextSize(22 * density);
        canvas.drawText(percentText, cx, cy - 4 * density, paint);
        
        // Sub-label text
        PaintUtils.setupTextPaint(null, paint, GraphUtils.COLOR_TEXT_DIM, 11f, PaintUtils.TF_NORMAL, Paint.Align.CENTER);
        paint.setTextSize(9 * density);
        canvas.drawText(label != null ? label.toUpperCase() : "Progress", cx, cy + 10 * density, paint);
    }
    
    private static void drawLabel(Canvas canvas, RectF bounds, String label, float density) {
        PaintUtils.setupTextPaint(null, paint, GraphUtils.COLOR_TEXT_DIM, 10f, PaintUtils.TF_NORMAL, Paint.Align.CENTER);
        paint.setTextSize(9 * density);
        canvas.drawText(label, bounds.centerX(), bounds.bottom - 5 * density, paint);
    }
    
    private static int adjustBrightness(int color, float factor) {
        int r = (int) (((color >> 16) & 0xFF) * factor);
        int g = (int) (((color >> 8) & 0xFF) * factor);
        int b = (int) ((color & 0xFF) * factor);
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
