package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;

import java.util.Locale;

/**
 * Accuracy Bar Graph - displays accuracy metrics as an animated progress bar.
 * Features gradient fills, smooth animations, and professional styling.
 */
public class AccuracyBarGraph {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    public static void draw(Canvas canvas, RectF bounds, float accuracy, float progress, float density) {
        float margin = 15 * density;
        float h = 16 * density;
        float y = bounds.centerY() - h / 2;
        float x = bounds.left + margin;
        float w = bounds.width() - 2 * margin;
        
        // Draw background bar with gradient
        drawBackgroundBar(canvas, x, y, w, h, density);
        
        // Draw fill with animated effect
        drawFillBar(canvas, x, y, w, h, accuracy, progress, density);
        
        // Draw border and shine
        drawBarBorder(canvas, x, y, w, h, density);
        
        // Draw labels with background boxes
        drawLabels(canvas, x, y, w, h, accuracy, progress, density);
    }
    
    private static void drawBackgroundBar(Canvas canvas, float x, float y, float w, float h, float density) {
        // Gradient background
        int[] colors = {0xFF222224, 0xFF1A1A1C};
        paint.setShader(new LinearGradient(x, y, x, y + h, colors, null, Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x, y, x + w, y + h, h / 2, h / 2, paint);
        paint.setShader(null);
        
        // Shadow
        paint.setColor(0x4D000000);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.5f * density);
        canvas.drawRoundRect(x, y, x + w, y + h, h / 2, h / 2, paint);
    }
    
    private static void drawFillBar(Canvas canvas, float x, float y, float w, float h, float accuracy, float progress, float density) {
        float fillW = (w * (accuracy / 100f) * progress);
        
        // Gradient fill
        int[] fillColors = {GraphUtils.COLOR_CYAN, adjustBrightness(GraphUtils.COLOR_CYAN, 0.7f)};
        paint.setShader(new LinearGradient(x, y, x, y + h, fillColors, null, Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x, y, x + fillW, y + h, h / 2, h / 2, paint);
        paint.setShader(null);
        
        // Highlight shimmer
        if (progress > 0.5f) {
            paint.setColor(Color.WHITE);
            paint.setAlpha((int)(40 * progress));
            canvas.drawRoundRect(x, y, x + fillW, y + h * 0.3f, h / 2, h / 2, paint);
        }
    }
    
    private static void drawBarBorder(Canvas canvas, float x, float y, float w, float h, float density) {
        paint.setColor(0x4DFFFFFF);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.75f * density);
        canvas.drawRoundRect(x, y, x + w, y + h, h / 2, h / 2, paint);
    }
    
    private static void drawLabels(Canvas canvas, float x, float y, float w, float h, float accuracy, float progress, float density) {
        if (progress < 0.6f) return;
        
        // Left label background
        float labelHeight = 14 * density;
        float labelY = y - 18 * density;
        
        paint.setColor(0x801E1E21);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x, labelY, x + 110 * density, labelY + labelHeight, 4 * density, 4 * density, paint);
        
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 10f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
        paint.setTextSize(9 * density);
        canvas.drawText("PRECISION: " + String.format(Locale.US, "%.1f%%", accuracy), x + 4 * density, y - 4 * density, paint);
        
        // Right label background
        paint.setColor(0x801E1E21);
        canvas.drawRoundRect(x + w - 110 * density, labelY, x + w, labelY + labelHeight, 4 * density, 4 * density, paint);
        
        paint.setColor(GraphUtils.COLOR_TEXT_DIM);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(String.format(Locale.US, "ERROR: %.1f%%", 100 - accuracy), x + w - 4 * density, y - 4 * density, paint);
    }
    
    private static int adjustBrightness(int color, float factor) {
        int r = (int) (((color >> 16) & 0xFF) * factor);
        int g = (int) (((color >> 8) & 0xFF) * factor);
        int b = (int) ((color & 0xFF) * factor);
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
