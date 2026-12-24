package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Error Scatter Graph - displays error patterns as scattered points with professional styling.
 * Features clustered point rendering, intensity-based coloring, and statistical annotations.
 */
public class ErrorScatterGraph {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    public static void draw(Canvas canvas, RectF bounds, Map<String, Integer> data, float progress, int color, float density) {
        if (data == null || data.isEmpty()) {
            GraphUtils.drawNoData(canvas, bounds, "No error patterns detected yet.", density);
            return;
        }
        
        List<Map.Entry<String, Integer>> list = new ArrayList<>(data.entrySet());
        int max = 1;
        for (Map.Entry<String, Integer> e : list) if (e.getValue() > max) max = e.getValue();

        float x = bounds.left + 10 * density;
        float y = bounds.top + 5 * density;
        float w = bounds.width() - 20 * density;
        float h = bounds.height() - 15 * density;
        
        // Draw background grid
        drawGrid(canvas, x, y, w, h, density);
        
        // Draw error points
        for (int i = 0; i < list.size(); i++) {
            float ratio = list.get(i).getValue() / (float) max;
            float px = x + (i / (float)list.size()) * w + 20*density;
            float py = y + h/2 + (float)Math.sin(i) * 20 * density;
            float r = (10 + ratio * 20) * density * progress;
            
            // Draw point with glow and clustering effect
            drawErrorPoint(canvas, px, py, r, ratio, color, progress, density);
            
            // Draw label with background
            drawPointLabel(canvas, px, py, r, list.get(i), color, progress, density);
        }
        
        // Draw statistics
        drawStatistics(canvas, x, y, w, h, list, max, color, density);
    }
    
    private static void drawGrid(Canvas canvas, float x, float y, float w, float h, float density) {
        paint.setColor(0x10FFFFFF);
        paint.setStrokeWidth(0.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        
        // Horizontal guide lines
        for (int i = 0; i <= 3; i++) {
            float gy = y + (i / 3f) * h;
            canvas.drawLine(x, gy, x + w, gy, paint);
        }
        
        // Vertical guide lines
        for (int i = 0; i <= 4; i++) {
            float gx = x + (i / 4f) * w;
            canvas.drawLine(gx, y, gx, y + h, paint);
        }
    }
    
    private static void drawErrorPoint(Canvas canvas, float px, float py, float r, float ratio, int color, float progress, float density) {
        // Outer glow layer
        paint.setColor(color);
        paint.setAlpha((int)(50 * progress));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(px, py, r * 2.2f, paint);
        
        // Mid glow layer
        paint.setAlpha((int)(100 * progress));
        canvas.drawCircle(px, py, r * 1.6f, paint);
        
        // Main point with gradient-like effect
        paint.setColor(interpolateColor(color, 0xFFFFFFFF, 0.3f));
        paint.setAlpha((int)(200 * progress));
        canvas.drawCircle(px, py, r, paint);
        
        // High-intensity center
        paint.setColor(color);
        paint.setAlpha(255);
        canvas.drawCircle(px, py, r * 0.7f, paint);
        
        // Highlight
        paint.setColor(Color.WHITE);
        paint.setAlpha((int)(180 * progress));
        canvas.drawCircle(px, py, r * 0.25f, paint);
    }
    
    private static void drawPointLabel(Canvas canvas, float px, float py, float r, Map.Entry<String, Integer> entry, int color, float progress, float density) {
        String label = entry.getKey().toUpperCase();
        String value = FormatterNumber.format(entry.getValue());
        
        // Label background box
        paint.setTextSize(11 * density);
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 11f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
        float textWidth = paint.measureText(label);
        
        paint.setColor(0x80000000);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(px - textWidth / 2 - 4 * density, py - 6 * density, px + textWidth / 2 + 4 * density, py + 6 * density, 2 * density, 2 * density, paint);
        
        // Label text
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 11f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
        paint.setTextSize(11 * density);
        canvas.drawText(label, px, py + 3 * density, paint);
        
        // Value label below if progress is sufficient
        if (progress > 0.7f) {
            paint.setColor(0x701E1E21);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextSize(8 * density);
            float valueWidth = paint.measureText(value);
            
            float val_y = py + r + 10 * density;
            canvas.drawRoundRect(px - valueWidth / 2 - 3 * density, val_y - 5 * density, px + valueWidth / 2 + 3 * density, val_y + 5 * density, 1.5f * density, 1.5f * density, paint);
            
            paint.setColor(GraphUtils.COLOR_TEXT_DIM);
            PaintUtils.setupTextPaint(null, paint, GraphUtils.COLOR_TEXT_DIM, 8f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
            paint.setTextSize(8 * density);
            canvas.drawText(value, px, val_y + 2.5f * density, paint);
        }
    }
    
    private static void drawStatistics(Canvas canvas, float x, float y, float w, float h, List<Map.Entry<String, Integer>> list, int max, int color, float density) {
        // Calculate total errors
        int total = 0;
        for (Map.Entry<String, Integer> e : list) total += e.getValue();
        
        // Draw total count in corner
        paint.setColor(0x40FFFFFF);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x + w - 50 * density, y + 2 * density, x + w - 2 * density, y + 16 * density, 2 * density, 2 * density, paint);
        
        paint.setColor(0xB0FFFFFF);
        paint.setTextSize(9 * density);
        paint.setTextAlign(Paint.Align.CENTER);
        PaintUtils.setupTextPaint(null, paint, 0xB0FFFFFF, 9f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
        paint.setTextSize(9 * density);
        canvas.drawText(String.format("Total: %d", total), x + w - 26 * density, y + 12 * density, paint);
        
        // Draw max count label
        paint.setColor(0x40FFFFFF);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x + 2 * density, y + 2 * density, x + 50 * density, y + 16 * density, 2 * density, 2 * density, paint);
        
        paint.setColor(0xB0FFFFFF);
        paint.setTextSize(9 * density);
        paint.setTextAlign(Paint.Align.CENTER);
        PaintUtils.setupTextPaint(null, paint, 0xB0FFFFFF, 9f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
        paint.setTextSize(9 * density);
        canvas.drawText(String.format("Max: %d", max), x + 26 * density, y + 12 * density, paint);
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
