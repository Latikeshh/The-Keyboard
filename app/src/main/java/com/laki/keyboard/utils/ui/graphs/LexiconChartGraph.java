package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Lexicon Chart Graph - displays word frequency in bar chart format with professional styling.
 * Features gradient fills, animations, and enhanced typography.
 */
public class LexiconChartGraph {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    public static void draw(Canvas canvas, RectF bounds, Map<String, Integer> data, float progress, int color, float density) {
        if (data == null || data.isEmpty()) return;
        
        List<Map.Entry<String, Integer>> list = new ArrayList<>(data.entrySet());
        float y = bounds.top + 5 * density;
        float x = bounds.left + 10 * density;
        float w = bounds.width() - 20 * density;
        
        // Draw background grid
        drawBackgroundGrid(canvas, x, y, w, list.size(), density);
        
        for (int i = 0; i < Math.min(list.size(), 5); i++) {
            float rowY = y + i * 45 * density;
            float barW = (w * (list.get(i).getValue() / (float)list.get(0).getValue())) * progress;
            float maxBarW = w * 0.75f;
            barW = Math.min(barW, maxBarW);
            
            // Draw row with Bar
            drawLexiconRow(canvas, x, rowY, barW, list.get(i), color, progress, i, density);
        }
        
        // Draw legend/statistics
        drawLegend(canvas, bounds, list, density);
    }
    
    private static void drawBackgroundGrid(Canvas canvas, float x, float y, float w, int rows, float density) {
        paint.setColor(0x08FFFFFF);
        paint.setStrokeWidth(0.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        
        for (int i = 0; i < rows; i++) {
            float rowY = y + i * 45 * density;
            canvas.drawLine(x, rowY + 32 * density, x + w, rowY + 32 * density, paint);
        }
    }
    
    private static void drawLexiconRow(Canvas canvas, float x, float rowY, float barW, Map.Entry<String, Integer> entry, int color, float progress, int index, float density) {
        // Background bar (container)
        paint.setColor(0x1AFFFFFF);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x, rowY + 20 * density, x + (barW > 0 ? barW : 2 * density), rowY + 32 * density, 4 * density, 4 * density, paint);
        
        // Draw gradient fill bar
        int[] barColors = {color, interpolateColor(color, 0xFF000000, 0.3f)};
        int barStartColor = (int) ((index % 2) == 0 ? barColors[0] : barColors[1]);
        int barEndColor = (int) ((index % 2) == 0 ? barColors[1] : barColors[0]);
        
        if (barW > 0) {
            paint.setShader(new LinearGradient(x, rowY + 20 * density, x + barW, rowY + 32 * density, barStartColor, barEndColor, Shader.TileMode.CLAMP));
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(x, rowY + 20 * density, x + barW, rowY + 32 * density, 4 * density, 4 * density, paint);
            paint.setShader(null);
        }
        
        // Draw glow on bar edges
        paint.setColor(color);
        paint.setAlpha(80);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1 * density);
        canvas.drawRoundRect(x, rowY + 20 * density, x + (barW > 0 ? barW : 2 * density), rowY + 32 * density, 4 * density, 4 * density, paint);
        
        // Draw label text
        String label = entry.getKey();
        String value = FormatterNumber.format(entry.getValue());
        String displayText = String.format("%s (%s)", label, value);
        
        paint.setColor(Color.WHITE);
        paint.setTextSize(12 * density);
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 12.5f, PaintUtils.TF_MEDIUM, Paint.Align.LEFT);
        paint.setTextSize(12.5f * density);
        canvas.drawText(displayText, x + 5 * density, rowY + 15 * density, paint);
        
        // Draw percentage indicator at the end of bar
        if (barW > 10 * density && progress > 0.6f) {
            float percentage = entry.getValue() * 100f / findMaxValue(new ArrayList<>(java.util.Arrays.asList(entry)));
            String percentStr = String.format("%.0f%%", percentage);
            
            paint.setTextSize(9 * density);
            float textW = paint.measureText(percentStr);
            
            // Percentage background
            paint.setColor(0x60000000);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(x + barW - textW - 3 * density, rowY + 21 * density, x + barW - 1 * density, rowY + 31 * density, 2 * density, 2 * density, paint);
            
            // Percentage text
            paint.setColor(Color.WHITE);
            PaintUtils.setupTextPaint(null, paint, Color.WHITE, 9f, PaintUtils.TF_BOLD, Paint.Align.RIGHT);
            paint.setTextSize(9 * density);
            canvas.drawText(percentStr, x + barW - 2 * density, rowY + 28.5f * density, paint);
        }
    }
    
    private static void drawLegend(Canvas canvas, RectF bounds, List<Map.Entry<String, Integer>> list, float density) {
        if (list.isEmpty()) return;
        
        float x = bounds.right - 80 * density;
        float y = bounds.top + 10 * density;
        
        // Background for legend
        paint.setColor(0x40000000);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x - 5 * density, y - 5 * density, bounds.right - 5 * density, y + 35 * density, 3 * density, 3 * density, paint);
        
        // Title
        paint.setColor(0x80FFFFFF);
        paint.setTextSize(9 * density);
        PaintUtils.setupTextPaint(null, paint, 0x80FFFFFF, 9f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
        paint.setTextSize(9 * density);
        canvas.drawText("Top Words", x, y + 8 * density, paint);
        
        // Count
        paint.setColor(0x60FFFFFF);
        paint.setTextSize(8 * density);
        PaintUtils.setupTextPaint(null, paint, 0x60FFFFFF, 8f, PaintUtils.TF_NORMAL, Paint.Align.LEFT);
        paint.setTextSize(8 * density);
        canvas.drawText(String.format("Items: %d", Math.min(list.size(), 5)), x, y + 18 * density, paint);
    }
    
    private static int findMaxValue(List<Map.Entry<String, Integer>> list) {
        int max = 1;
        for (Map.Entry<String, Integer> e : list) if (e.getValue() > max) max = e.getValue();
        return max;
    }
    
    private static int interpolateColor(int color1, int color2, float factor) {
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;
        
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;
        
        int r = (int) (r1 + (r2 - r1) * factor);
        int g = (int) (g1 + (g2 - g1) * factor);
        int b = (int) (b1 + (b2 - b1) * factor);
        
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
