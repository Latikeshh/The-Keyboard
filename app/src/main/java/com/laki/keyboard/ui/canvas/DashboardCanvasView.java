package com.laki.keyboard.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.OverScroller;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.ui.activity.BriefInfoActivity;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Premium Interactive Analytics Dashboard for Laki Keyboard.
 * Features a multi-level drill-down system with modern, glowing UI cards.
 */
public class DashboardCanvasView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rectF = new RectF();
    private float density;

    private long totalKeys = 0, totalWords = 0, corrections = 0, backspaces = 0;
    private float accuracy = 0f;
    private int wpm = 0;
    private long hesitation = 0, rapidPress = 0, usageTime = 0;
    private Map<String, Integer> dailyActivity;
    private int[] hourlyActivity;

    private int scrollY = 0, maxScrollY = 0;
    private OverScroller scroller;
    private VelocityTracker velocityTracker;
    private int touchSlop;
    private float lastTouchY;
    private boolean isScrolling = false;

    private float animProgress = 0f;
    private long startTime;

    private final List<ClickRegion> clickRegions = new ArrayList<>();

    private static class ClickRegion {
        RectF rect;
        String title, desc, stats;
        ClickRegion(RectF rect, String title, String desc, String stats) {
            this.rect = new RectF(rect);
            this.title = title;
            this.desc = desc;
            this.stats = stats;
        }
    }

    public DashboardCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        scroller = new OverScroller(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        startTime = System.currentTimeMillis();
        setLayerType(LAYER_TYPE_HARDWARE, null);
    }

    public void updateData(KeyboardAnalyticsTracker tracker) {
        if (tracker == null) return;
        totalKeys = tracker.getTotalKeys();
        totalWords = tracker.getTotalWords();
        corrections = tracker.getCorrections();
        backspaces = tracker.getBackspaceCount();
        accuracy = tracker.getAccuracy();
        wpm = tracker.getWpm();
        hesitation = tracker.getHesitation();
        rapidPress = tracker.getRapidPressCount();
        usageTime = tracker.getUsageMinutes();
        dailyActivity = tracker.getDailyActivity();
        hourlyActivity = tracker.getHourlyActivity();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        clickRegions.clear();
        
        long elapsed = System.currentTimeMillis() - startTime;
        animProgress = Math.min(1.0f, elapsed / 1200f);
        float t = animProgress * animProgress * (3 - 2 * animProgress);

        canvas.save();
        canvas.translate(0, -scrollY);

        float curY = 20 * density;
        float pad = 20 * density;
        float w = getWidth() - 2 * pad;

        if (w <= 0) { canvas.restore(); return; }

        curY += drawHeroSection(canvas, pad, curY, w, t);

        curY += drawSectionHeader(canvas, "Core Performance", pad, curY);
        curY += drawMetricRow(canvas, pad, curY, w, t, 
            new Metric("SPEED", FormatterNumber.format(wpm) + " WPM", Graphs.COLOR_PURPLE, "Typing Speed", "Your velocity insights."),
            new Metric("PRECISION", String.format(Locale.US, "%.1f%%", accuracy), Graphs.COLOR_ORANGE, "Accuracy", "Correctness ratio."),
            new Metric("REPAIRS", FormatterNumber.format(corrections), Graphs.COLOR_CYAN, "Repairs", "Mistakes caught.")
        );

        curY += drawSectionHeader(canvas, "Linguistic & Engagement", pad, curY);
        curY += drawMetricRow(canvas, pad, curY, w, t, 
            new Metric("LEXICON", FormatterNumber.format(totalWords), Graphs.COLOR_BLUE, "Lexicon", "Unique words in your model."),
            new Metric("INTENSITY", FormatterNumber.formatDuration(usageTime), Graphs.COLOR_PURPLE, "Intensity", "Total time spent."),
            new Metric("FLOW", FormatterNumber.format(hesitation), Graphs.COLOR_ORANGE, "Flow", "Hesitation dynamics.")
        );

        curY += drawSectionHeader(canvas, "Temporal Dynamics", pad, curY);
        curY += drawHourlyInsight(canvas, pad, curY, w, t);
        curY += drawTrendInsight(canvas, pad, curY, w, t);

        maxScrollY = (int) Math.max(0, curY - getHeight() + 140 * density);
        canvas.restore();

        if (animProgress < 1.0f) invalidate();
    }

    private float drawHeroSection(Canvas canvas, float x, float y, float w, float t) {
        float h = 260 * density;
        rectF.set(x, y, x + w, y + h);
        
        int[] heroColors = {0xFF1A1A1D, 0xFF080809};
        PaintUtils.setGradient(paint, x, y, x, y + h, heroColors, Shader.TileMode.CLAMP);
        canvas.drawRoundRect(rectF, 44 * density, 44 * density, paint);
        paint.setShader(null);

        PaintUtils.setupStrokePaint(getContext(), paint, Graphs.COLOR_BLUE, 1.5f);
        paint.setAlpha((int)(100 * t));
        canvas.drawRoundRect(rectF, 44 * density, 44 * density, paint);

        RectF graphBounds = new RectF(x + 30 * density, y + 120 * density, x + w - 30 * density, y + h - 20 * density);
        List<Integer> values = dailyActivity != null ? new ArrayList<>(dailyActivity.values()) : null;
        Graphs.drawGlowLine(canvas, graphBounds, values, t, Graphs.COLOR_BLUE, density);

        PaintUtils.setupTextPaint(getContext(), paint, Graphs.COLOR_TEXT_DIM, 12f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
        canvas.drawText("LIFETIME INTELLIGENCE IMPACT", x + 35 * density, y + 50 * density, paint);

        PaintUtils.setupTextPaint(getContext(), paint, Color.WHITE, 76f, PaintUtils.TF_BLACK, Paint.Align.LEFT);
        canvas.drawText(FormatterNumber.format(totalKeys), x + 32 * density, y + 120 * density, paint);

        PaintUtils.setupTextPaint(getContext(), paint, Graphs.COLOR_CYAN, 16f, PaintUtils.TF_NORMAL, Paint.Align.LEFT);
        canvas.drawText("Analyzed Keystrokes", x + 35 * density, y + 155 * density, paint);

        float subY = y + 195 * density;
        drawHeroSubStat(canvas, x + 35 * density, subY, "WORDS", FormatterNumber.format(totalWords), Graphs.COLOR_PURPLE);
        drawHeroSubStat(canvas, x + 135 * density, subY, "CORRECTS", FormatterNumber.format(corrections), Graphs.COLOR_CYAN);
        drawHeroSubStat(canvas, x + 235 * density, subY, "TIME", FormatterNumber.formatDuration(usageTime), Graphs.COLOR_ORANGE);

        clickRegions.add(new ClickRegion(rectF, "Summary", "Your digital profile blueprint.", ""));
        return h + 24 * density;
    }

    private void drawHeroSubStat(Canvas canvas, float x, float y, String label, String val, int color) {
        PaintUtils.setupTextPaint(getContext(), paint, Graphs.COLOR_TEXT_DIM, 9f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
        canvas.drawText(label, x, y, paint);
        PaintUtils.setupTextPaint(getContext(), paint, color, 16f, PaintUtils.TF_BLACK, Paint.Align.LEFT);
        canvas.drawText(val, x, y + 20 * density, paint);
    }

    private float drawMetricRow(Canvas canvas, float x, float y, float w, float t, Metric... metrics) {
        float h = 120 * density; 
        float spacing = 12 * density;
        float itemW = (w - (metrics.length - 1) * spacing) / metrics.length;

        for (int i = 0; i < metrics.length; i++) {
            float itemX = x + i * (itemW + spacing);
            RectF r = new RectF(itemX, y, itemX + itemW, y + h);
            PaintUtils.setupFillPaint(paint, 0xFF161618);
            canvas.drawRoundRect(r, 32 * density, 32 * density, paint);
            
            PaintUtils.setupTextPaint(getContext(), paint, metrics[i].color, 10f, PaintUtils.TF_BLACK, Paint.Align.LEFT);
            canvas.drawText(metrics[i].label, itemX + 20 * density, y + 35 * density, paint);
            
            PaintUtils.setupTextPaint(getContext(), paint, Color.WHITE, 24f, PaintUtils.TF_BLACK, Paint.Align.LEFT);
            canvas.drawText(metrics[i].value, itemX + 20 * density, y + 80 * density, paint);
            clickRegions.add(new ClickRegion(r, metrics[i].title, metrics[i].desc, ""));
        }
        return h + 15 * density;
    }

    private float drawSectionHeader(Canvas canvas, String title, float x, float y) {
        PaintUtils.setupTextPaint(getContext(), paint, Color.WHITE, 18f, PaintUtils.TF_BLACK, Paint.Align.LEFT);
        canvas.drawText(title, x, y + 40 * density, paint);
        return 60 * density;
    }

    private float drawHourlyInsight(Canvas canvas, float x, float y, float w, float t) {
        float h = 200 * density;
        RectF r = new RectF(x, y, x + w, y + h);
        PaintUtils.setupFillPaint(paint, Graphs.COLOR_CARD_BG);
        canvas.drawRoundRect(r, 36 * density, 36 * density, paint);
        Graphs.drawHeatMap(canvas, new RectF(x + 20 * density, y + 30 * density, x + w - 20 * density, y + h - 40 * density), hourlyActivity, t, Graphs.COLOR_CYAN, density);
        clickRegions.add(new ClickRegion(r, "Temporal Insights", "Hourly distribution.", ""));
        return h + 18 * density;
    }

    private float drawTrendInsight(Canvas canvas, float x, float y, float w, float t) {
        float h = 240 * density;
        RectF r = new RectF(x, y, x + w, y + h);
        PaintUtils.setupFillPaint(paint, Graphs.COLOR_CARD_BG);
        canvas.drawRoundRect(r, 36 * density, 36 * density, paint);
        List<Integer> values = dailyActivity != null ? new ArrayList<>(dailyActivity.values()) : null;
        Graphs.drawSpeedTrend(canvas, new RectF(x + 20 * density, y + 45 * density, x + w - 20 * density, y + h - 35 * density), values, t, Graphs.COLOR_BLUE, density);
        clickRegions.add(new ClickRegion(r, "Intensity Usage History", "Daily activity history.", ""));
        return h + 24 * density;
    }

    private static class Metric {
        String label, value, title, desc;
        int color;
        Metric(String label, String value, int color, String title, String desc) {
            this.label = label; this.value = value; this.color = color; this.title = title; this.desc = desc;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (velocityTracker == null) velocityTracker = VelocityTracker.obtain();
        velocityTracker.addMovement(event);
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (!scroller.isFinished()) scroller.abortAnimation();
                lastTouchY = y;
                isScrolling = false;
                break;
            case MotionEvent.ACTION_MOVE:
                float dy = lastTouchY - y;
                if (!isScrolling && Math.abs(dy) > touchSlop) isScrolling = true;
                if (isScrolling) {
                    scrollY += dy;
                    scrollY = Math.max(0, Math.min(scrollY, maxScrollY));
                    lastTouchY = y;
                    invalidate();
                }
                break;
            case MotionEvent.ACTION_UP:
                if (isScrolling) {
                    velocityTracker.computeCurrentVelocity(1000);
                    scroller.fling(0, scrollY, 0, (int)-velocityTracker.getYVelocity(), 0, 0, 0, maxScrollY);
                    postInvalidateOnAnimation();
                } else {
                    checkClick(event.getX(), event.getY() + scrollY);
                    performClick();
                }
                break;
        }
        return true;
    }

    private void checkClick(float x, float y) {
        for (ClickRegion region : clickRegions) {
            if (region.rect.contains(x, y)) {
                Bundle bundle = new Bundle();
                bundle.putString(BriefInfoActivity.EXTRA_TITLE, region.title);
                bundle.putString(BriefInfoActivity.EXTRA_DESC, region.desc);
                bundle.putString(BriefInfoActivity.EXTRA_STATS, region.stats);
                Navigator.launch(getContext(), BriefInfoActivity.class, bundle, false);
                return;
            }
        }
    }

    @Override public boolean performClick() { return super.performClick(); }
    @Override public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollY = scroller.getCurrY();
            invalidate();
            postInvalidateOnAnimation();
        }
    }
}
