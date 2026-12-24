package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.List;

public class TrendGraph {
    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public static void draw(Canvas canvas, RectF bounds, List<Integer> data, float progress, int color, float density) {
        if (data == null || data.size() < 2) return;
        float gx = bounds.left, gy = bounds.top + 30 * density, gw = bounds.width(), gh = bounds.height() - 60 * density;
        int max = 1, min = Integer.MAX_VALUE, sum = 0;
        for (int v : data) {
            if (v > max) max = v;
            if (v < min) min = v;
            sum += v;
        }
        float avg = (float) sum / data.size();

        Path path = new Path();
        float step = gw / (data.size() - 1);
        for (int i = 0; i < data.size(); i++) {
            float vx = gx + i * step;
            float vy = gy + gh - (data.get(i) / (float) max * gh * progress);
            if (i == 0) path.moveTo(vx, vy);
            else {
                float px = gx + (i - 1) * step, py = gy + gh - (data.get(i-1) / (float) max * gh * progress);
                path.cubicTo((px + vx) / 2, py, (px + vx) / 2, vy, vx, vy);
            }
        }
        Path fill = new Path(path);
        fill.lineTo(gx + gw, gy + gh);
        fill.lineTo(gx, gy + gh);
        fill.close();
        
        int[] fillColors = {(color & 0x00FFFFFF) | 0x44000000, 0};
        PaintUtils.setGradient(paint, 0, gy, 0, gy + gh, fillColors, Shader.TileMode.CLAMP);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(fill, paint);

        PaintUtils.setupStrokePaint(null, paint, color, 3f);
        paint.setStrokeWidth(3 * density);
        canvas.drawPath(path, paint);

        if (progress > 0.9f) {
            PaintUtils.setupTextPaint(null, paint, Color.WHITE, 10f, PaintUtils.TF_NORMAL, Paint.Align.LEFT);
            paint.setTextSize(10 * density);
            canvas.drawText("MAX: " + FormatterNumber.format(max) + " WPM", gx, gy - 10 * density, paint);
            canvas.drawText("AVG: " + FormatterNumber.format((long)avg) + " WPM", gx + gw/2 - 20*density, gy - 10 * density, paint);
            String minStr = "MIN: " + FormatterNumber.format(min == Integer.MAX_VALUE ? 0 : min);
            canvas.drawText(minStr, gx + gw - paint.measureText(minStr), gy - 10 * density, paint);
        }
    }
}
