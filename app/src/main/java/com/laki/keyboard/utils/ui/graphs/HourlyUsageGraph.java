package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.List;

public class HourlyUsageGraph {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    private static final String[] HOUR_LABELS = {
            "12am","1am","2am","3am","4am","5am","6am","7am","8am","9am","10am","11am",
            "12pm","1pm","2pm","3pm","4pm","5pm","6pm","7pm","8pm","9pm","10pm","11pm"
    };

    public static void draw(Canvas canvas, RectF bounds, List<Float> hourlyData,
                            float progress, int color, float density) {

        try {
            if (hourlyData == null || hourlyData.isEmpty()) {
                GraphUtils.drawNoData(canvas, bounds, "No hourly usage data available.", density);
                return;
            }

            float gx = bounds.left + 12 * density;
            float gy = bounds.top + 10 * density;
            float gw = bounds.width() - 24 * density;
            float gh = bounds.height() - 65 * density;

            drawBackground(canvas, gx, gy, gw, gh, density);
            drawGrid(canvas, gx, gy, gw, gh, density);

            float maxValue = 1;
            for (float v : hourlyData) {
                maxValue = Math.max(maxValue, v);
            }

            drawHourlyBars(canvas, hourlyData, gx, gy, gw, gh, progress, color, maxValue, density);
            drawHourLabels(canvas, gx, gy + gh + 6 * density, gw, density);
            drawStatistics(canvas, hourlyData, bounds, color, density);

        } catch (Exception ignored) {}
    }

    private static void drawBackground(Canvas canvas, float gx, float gy, float gw, float gh, float density) {
        int[] bgColors = {0x08FFFFFF, 0x02FFFFFF};

        paint.setShader(new LinearGradient(gx, gy, gx, gy + gh,
                bgColors[0], bgColors[1], Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(gx, gy, gx + gw, gy + gh, paint);

        paint.setShader(null);
        paint.setColor(0x15FFFFFF);
        paint.setStrokeWidth(1 * density);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawRect(gx, gy, gx + gw, gy + gh, paint);
    }

    private static void drawGrid(Canvas canvas, float gx, float gy, float gw, float gh, float density) {
        paint.setColor(0x12FFFFFF);
        paint.setStrokeWidth(0.5f * density);

        for (int i = 0; i <= 4; i++) {
            float y = gy + (i / 4f) * gh;
            canvas.drawLine(gx, y, gx + gw, y, paint);
        }
    }

    private static void drawHourlyBars(Canvas canvas, List<Float> data,
                                       float gx, float gy, float gw, float gh,
                                       float progress, int color, float maxValue, float density) {

        int count = Math.min(data.size(), 24);

        float barWidth = gw / 24f;
        float barW = barWidth * 0.75f;
        float margin = (barWidth - barW) / 2f;

        for (int i = 0; i < count; i++) {
            float value = data.get(i);
            float barH = (value / maxValue) * gh * progress;

            float x = gx + i * barWidth + margin;
            float y = gy + gh - barH;

            int barColor = getHourlyColor(i, color);
            drawBar(canvas, x, y, barW, barH, barColor, density);
        }
    }

    private static int getHourlyColor(int hour, int baseColor) {
        if (hour >= 9 && hour <= 18) return interpolateColor(baseColor, 0xFFFFD700, 0.3f);
        if (hour >= 6 && hour < 9) return interpolateColor(baseColor, 0xFFFFAACC, 0.2f);
        if (hour > 18 && hour <= 23) return interpolateColor(baseColor, 0xFFFF9900, 0.2f);
        return interpolateColor(baseColor, 0xFF6699FF, 0.15f);
    }

    private static void drawBar(Canvas canvas, float x, float y, float w, float h, int color, float density) {
        if (h < 0.5f * density) h = 0.5f * density;

        paint.setColor(0x15000000);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x, y + h + 0.5f * density, x + w, y + h + 1.5f * density, 1 * density, 1 * density, paint);

        int[] colors = {color, interpolateColor(color, 0xFF000000, 0.3f)};
        paint.setShader(new LinearGradient(x, y, x, y + h, colors[0], colors[1], Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x, y, x + w, y + h, 1.5f * density, 1.5f * density, paint);
        paint.setShader(null);

        paint.setColor(color);
        paint.setAlpha(100);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.8f * density);
        canvas.drawRoundRect(x, y, x + w, y + h, 1.5f * density, 1.5f * density, paint);

        paint.setColor(0xFFFFFFFF);
        paint.setAlpha(80);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x, y, x + w, y + 1 * density, 1.5f * density, 1.5f * density, paint);
    }

    private static void drawHourLabels(Canvas canvas, float gx, float y, float gw, float density) {
        float barWidth = gw / 24f;

        paint.setColor(0x2AFFFFFF);
        paint.setStrokeWidth(1 * density);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawLine(gx, y - 3 * density, gx + gw, y - 3 * density, paint);

        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(6 * density);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(PaintUtils.TF_NORMAL);

        for (int i = 0; i < 24; i += 4) {
            float x = gx + i * barWidth + barWidth / 2;
            canvas.drawText(HOUR_LABELS[i], x, y + 8 * density, paint);
        }

        paint.setColor(0x50FFFFFF);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 24; i++) {
            float x = gx + i * barWidth + barWidth / 2;
            canvas.drawCircle(x, y - 0.8f * density, 0.5f * density, paint);
        }

        paint.setColor(0x80FFFFFF);
        paint.setTextSize(4.5f * density);
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("Night (12am-6am)   |   Morning (6am-12pm)   |   Evening (12pm-11pm)", gx, y + 18 * density, paint);
    }

    private static void drawStatistics(Canvas canvas, List<Float> data,
                                       RectF bounds, int color, float density) {
        float total = 0, max = 0, avg = 0;
        int peakHour = 0;

        for (int i = 0; i < data.size(); i++) {
            float v = data.get(i);
            total += v;
            if (v > max) { max = v; peakHour = i; }
        }
        avg = total / Math.max(1, data.size());

        float boxW = 105 * density;
        float boxH = 36 * density;
        float statsX = bounds.right - boxW - 10 * density;
        float statsY = bounds.bottom - boxH - 6 * density;

        paint.setColor(0x50000000);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(statsX, statsY, statsX + boxW, statsY + boxH, 4 * density, 4 * density, paint);

        paint.setColor(0x60FFFFFF);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.5f * density);
        canvas.drawRoundRect(statsX, statsY, statsX + boxW, statsY + boxH, 4 * density, 4 * density, paint);

        paint.setColor(0xDDFFFFFF);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(6 * density);
        paint.setTypeface(PaintUtils.TF_BOLD);

        canvas.drawText("Peak: " + HOUR_LABELS[Math.min(peakHour, 23)], statsX + 3 * density, statsY + 10 * density, paint);
        canvas.drawText("Total: " + FormatterNumber.format((long)total), statsX + 3 * density, statsY + 18 * density, paint);
        canvas.drawText("Avg: " + FormatterNumber.format((long)avg), statsX + 3 * density, statsY + 26 * density, paint);
    }

    private static int interpolateColor(int c1, int c2, float f) {
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;

        int r2 = (c2 >> 16) & 0xFF;
        int g2 = (c2 >> 8) & 0xFF;
        int b2 = c2 & 0xFF;

        return 0xFF000000 |
                ((int)(r1 + (r2 - r1) * f) << 16) |
                ((int)(g1 + (g2 - g1) * f) << 8) |
                (int)(b1 + (b2 - b1) * f);
    }
}
