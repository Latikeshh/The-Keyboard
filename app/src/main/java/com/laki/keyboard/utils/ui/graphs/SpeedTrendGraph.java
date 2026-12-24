package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.List;

/**
 * Speed Trend Graph - displays typing speed trends with smooth curves and professional rendering.
 * Features smooth Bezier curves, gradient fills, shadow effects, and animated transitions.
 */
public class SpeedTrendGraph extends BaseLakiComponent {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);
    private static final SpeedTrendGraph logger = new SpeedTrendGraph();

    public static void draw(Canvas canvas, RectF bounds, List<Integer> data, float progress, int color, float density) {
        try {
            if (data == null || data.size() < 2) {
                GraphUtils.drawNoData(canvas, bounds, "Not enough activity data.", density);
                return;
            }
            
            float gx = bounds.left + 15 * density;
            float gy = bounds.top + 30 * density;
            float gw = bounds.width() - 30 * density;
            float gh = bounds.height() - 60 * density;
            
            int max = 1, min = Integer.MAX_VALUE, sum = 0;
            for (int v : data) {
                if (v > max) max = v;
                if (v < min) min = v;
                sum += v;
            }
            float avg = (float) sum / data.size();
            
            // Draw background grid
            drawGrid(canvas, gx, gy, gw, gh, density);
            
            // Create smooth curve using Catmull-Rom interpolation
            Path path = createSmoothPath(data, gx, gy, gw, gh, max, progress);
            
            if (path != null) {
                // Draw gradient fill with shadow
                drawGradientFill(canvas, path, gx, gy, gw, gh, color, density);
                
                // Draw glow effect
                drawGlowEffect(canvas, path, color, progress, density);
                
                // Draw main line with rounded caps
                drawMainLine(canvas, path, color, density);
                
                // Draw data points
                drawDataPoints(canvas, data, gx, gy, gw, gh, max, progress, color, density);
            }
            
            // Draw statistics labels
            if (progress > 0.85f) {
                drawStatistics(canvas, gx, gy, gw, gh, max, min, avg, density);
            }
            
        } catch (Exception e) { 
            logger.recordError("drawSpeedTrend", e); 
        }
    }
    
    private static Path createSmoothPath(List<Integer> data, float gx, float gy, float gw, float gh, int max, float progress) {
        Path path = new Path();
        float step = gw / (data.size() - 1);
        
        for (int i = 0; i < data.size(); i++) {
            float vx = gx + i * step;
            float vy = gy + gh - (data.get(i) / (float) max * gh * progress);
            
            if (i == 0) {
                path.moveTo(vx, vy);
            } else {
                // Catmull-Rom smoothing for professional curves
                float px = gx + (i - 1) * step;
                float py = gy + gh - (data.get(i - 1) / (float) max * gh * progress);
                
                float nx = (i + 1 < data.size()) ? gx + (i + 1) * step : vx;
                float ny = (i + 1 < data.size()) ? gy + gh - (data.get(i + 1) / (float) max * gh * progress) : vy;
                
                float cp1x = px + (vx - px) / 3f;
                float cp1y = py + (vy - py) / 3f;
                float cp2x = vx - (nx - vx) / 3f;
                float cp2y = vy - (ny - vy) / 3f;
                
                path.cubicTo(cp1x, cp1y, cp2x, cp2y, vx, vy);
            }
        }
        return path;
    }
    
    private static void drawGrid(Canvas canvas, float gx, float gy, float gw, float gh, float density) {
        paint.setColor(0x1AFFFFFF);
        paint.setStrokeWidth(0.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        
        // Horizontal grid lines
        for (int i = 0; i <= 4; i++) {
            float y = gy + (i / 4f) * gh;
            canvas.drawLine(gx, y, gx + gw, y, paint);
        }
        
        // Vertical grid lines
        for (int i = 0; i <= 4; i++) {
            float x = gx + (i / 4f) * gw;
            canvas.drawLine(x, gy, x, gy + gh, paint);
        }
    }
    
    private static void drawGradientFill(Canvas canvas, Path path, float gx, float gy, float gw, float gh, int color, float density) {
        Path fill = new Path(path);
        fill.lineTo(gx + gw, gy + gh);
        fill.lineTo(gx, gy + gh);
        fill.close();
        
        int[] gradColors = {
            (color & 0x00FFFFFF) | 0x60000000,
            (color & 0x00FFFFFF) | 0x30000000,
            (color & 0x00FFFFFF) | 0x08000000
        };
        float[] positions = {0f, 0.5f, 1f};
        
        paint.setShader(new LinearGradient(gx, gy, gx, gy + gh, gradColors, positions, Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(fill, paint);
        paint.setShader(null);
    }
    
    private static void drawGlowEffect(Canvas canvas, Path path, int color, float progress, float density) {
        paint.setColor(color);
        paint.setAlpha((int)(40 * progress));
        paint.setStrokeWidth(12 * density);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(path, paint);
    }
    
    private static void drawMainLine(Canvas canvas, Path path, int color, float density) {
        paint.setColor(color);
        paint.setAlpha(255);
        paint.setStrokeWidth(3.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(path, paint);
    }
    
    private static void drawDataPoints(Canvas canvas, List<Integer> data, float gx, float gy, float gw, float gh, int max, float progress, int color, float density) {
        if (progress < 0.7f) return;
        
        float step = gw / (data.size() - 1);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);
        
        for (int i = 0; i < data.size(); i += Math.max(1, data.size() / 5)) {
            float vx = gx + i * step;
            float vy = gy + gh - (data.get(i) / (float) max * gh * progress);
            
            // Outer circle with color
            paint.setColor(color);
            paint.setAlpha((int)(200 * progress));
            canvas.drawCircle(vx, vy, 5 * density, paint);
            
            // Inner white circle
            paint.setColor(Color.WHITE);
            paint.setAlpha(255);
            canvas.drawCircle(vx, vy, 2.5f * density, paint);
        }
    }
    
    private static void drawStatistics(Canvas canvas, float gx, float gy, float gw, float gh, int max, int min, float avg, float density) {
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeWidth(0);
        
        // Background boxes for stats
        float boxHeight = 16 * density;
        float boxWidth = 90 * density;
        
        // Max label
        paint.setColor(0x801E1E21);
        canvas.drawRoundRect(gx, gy - 18 * density, gx + boxWidth, gy - 2 * density, 4 * density, 4 * density, paint);
        paint.setColor(Color.WHITE);
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 9f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
        paint.setTextSize(9 * density);
        canvas.drawText("MAX: " + FormatterNumber.format(max) + " WPM", gx + 4 * density, gy - 4 * density, paint);
        
        // Avg label
        paint.setColor(0x801E1E21);
        canvas.drawRoundRect(gx + gw/2 - boxWidth/2, gy - 18 * density, gx + gw/2 + boxWidth/2, gy - 2 * density, 4 * density, 4 * density, paint);
        paint.setColor(Color.WHITE);
        canvas.drawText("AVG: " + FormatterNumber.format((long)avg) + " WPM", gx + gw/2 - boxWidth/2 + 4 * density, gy - 4 * density, paint);
        
        // Min label
        paint.setColor(0x801E1E21);
        canvas.drawRoundRect(gx + gw - boxWidth, gy - 18 * density, gx + gw, gy - 2 * density, 4 * density, 4 * density, paint);
        paint.setColor(Color.WHITE);
        String minStr = "MIN: " + FormatterNumber.format(min);
        canvas.drawText(minStr, gx + gw - boxWidth + 4 * density, gy - 4 * density, paint);
    }
}
