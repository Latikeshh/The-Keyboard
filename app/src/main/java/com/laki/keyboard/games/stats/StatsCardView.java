package com.laki.keyboard.games.stats;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.PaintUtils;

import java.util.Locale;

public class StatsCardView extends View {
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    
    private String title = "GAME STATS";
    private GameStats stats = new GameStats();
    private int accentColor = 0xFF00B0FF;
    private boolean isWordBoard = false;

    private float animatedProgress = 0f;
    private final RectF arcRect = new RectF();
    private final RectF cardRect = new RectF();
    private final Path cardPath = new Path();
    
    private LinearGradient bgGradient;
    private final Path iconPath = new Path();
    private final Paint.FontMetrics fontMetrics = new Paint.FontMetrics();

    public StatsCardView(Context context) {
        this(context, null);
    }

    public StatsCardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        PaintUtils.setupStrokePaint(getContext(), iconPaint, accentColor, 2f);
        PaintUtils.setupStrokePaint(getContext(), arcPaint, 0x12FFFFFF, 8f);
        PaintUtils.setupFillPaint(glowPaint, accentColor);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setData(String title, GameStats stats, int accentColor) {
        this.title = title.toUpperCase();
        this.stats = stats != null ? stats : new GameStats();
        this.accentColor = accentColor;
        this.isWordBoard = title.toLowerCase().contains("word");
        startAnimation();
    }

    private void startAnimation() {
        ValueAnimator animator = ValueAnimator.ofFloat(0, 1f);
        animator.setDuration(1200);
        animator.setInterpolator(new OvershootInterpolator(0.6f));
        animator.addUpdateListener(animation -> {
            animatedProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(width, (int) Method.dpToPx(getContext(), 230));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float margin = Method.dpToPx(getContext(), 6);
        cardRect.set(margin, margin, w - margin, h - margin);
        
        float corner = Method.dpToPx(getContext(), 28);
        cardPath.reset();
        cardPath.addRoundRect(cardRect, corner, corner, Path.Direction.CW);
        bgGradient = new LinearGradient(0, 0, 0, h, 0xFF28282D, 0xFF161619, Shader.TileMode.CLAMP);

        float arcSize = Method.dpToPx(getContext(), 80);
        float p = Method.dpToPx(getContext(), 24);
        arcRect.set(w - arcSize - p, h/2f - arcSize/2f + Method.dpToPx(getContext(), 10), w - p, h/2f + arcSize/2f + Method.dpToPx(getContext(), 10));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (stats == null) return;

        float w = getWidth();
        float p = Method.dpToPx(getContext(), 24);

        // 1. Background with Shadow
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setShader(bgGradient);
        PaintUtils.applyShadow(getContext(), bgPaint, 15, 0, 8, 0x99000000);
        canvas.drawPath(cardPath, bgPaint);
        bgPaint.clearShadowLayer();
        bgPaint.setShader(null);

        // Glossy Border
        PaintUtils.setupStrokePaint(getContext(), bgPaint, 0x26FFFFFF, 1.2f);
        canvas.drawPath(cardPath, bgPaint);

        // 2. Title & Indicator
        PaintUtils.setupFillPaint(accentPaint, accentColor);
        glowPaint.setAlpha((int)(100 * animatedProgress));
        canvas.drawCircle(p, p + Method.dpToPx(getContext(), 12), Method.dpToPx(getContext(), 7), glowPaint);
        canvas.drawCircle(p, p + Method.dpToPx(getContext(), 12), Method.dpToPx(getContext(), 3.5f), accentPaint);

        PaintUtils.setupTextPaint(getContext(), textPaint, Color.WHITE, 20f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
        canvas.drawText(title, p + Method.dpToPx(getContext(), 18), p + Method.dpToPx(getContext(), 20), textPaint);

        // 3. Win Rate Circle
        float winRate = stats.getWinPercentage();
        arcPaint.setColor(0x12FFFFFF);
        canvas.drawArc(arcRect, 0, 360, false, arcPaint);
        
        arcPaint.setColor(accentColor);
        canvas.drawArc(arcRect, -90, (winRate * animatedProgress / 100f) * 360, false, arcPaint);
        
        PaintUtils.setupTextPaint(getContext(), textPaint, Color.WHITE, 18f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
        canvas.drawText(String.format(Locale.US, "%.0f%%", winRate * animatedProgress), arcRect.centerX(), arcRect.centerY() + Method.dpToPx(getContext(), 6), textPaint);
        
        PaintUtils.setupTextPaint(getContext(), textPaint, 0x80FFFFFF, 9f, PaintUtils.TF_NORMAL, Paint.Align.CENTER);
        canvas.drawText("WIN RATE", arcRect.centerX(), arcRect.bottom + Method.dpToPx(getContext(), 14), textPaint);

        // 4. Stats Content
        float col1 = p;
        float col2 = w * 0.42f; 
        float row1 = p + Method.dpToPx(getContext(), 75);
        float row2 = row1 + Method.dpToPx(getContext(), 65);

        if (isWordBoard) {
            drawStat(canvas, "BEST SCORE", String.format(Locale.US, "%,d", (int)(stats.bestScore * animatedProgress)), col1, row1, "trophy");
            drawStat(canvas, "AVG TIME", formatTime(stats.getAverageTime()), col2, row1, "clock");
            drawStat(canvas, "STREAK", String.valueOf((int)(stats.currentStreak * animatedProgress)), col1, row2, "fire");
            drawStat(canvas, "TOTAL SCORE", formatNumber(stats.totalScore), col2, row2, "chart");
        } else {
            drawStat(canvas, "TOTAL GAMES", String.valueOf((int)(stats.totalGamesPlayed * animatedProgress)), col1, row1, "trophy");
            drawStat(canvas, "BEST TIME", formatTime(stats.bestTime), col2, row1, "clock");
            drawStat(canvas, "STREAK", String.valueOf((int)(stats.currentStreak * animatedProgress)), col1, row2, "fire");
            drawStat(canvas, "AVG TIME", formatTime(stats.getAverageTime()), col2, row2, "chart");
        }
    }

    private void drawStat(Canvas canvas, String label, String value, float x, float y, String icon) {
        float iconSize = Method.dpToPx(getContext(), 16);
        float gap = Method.dpToPx(getContext(), 8);
        float textX = x + iconSize + gap;

        drawIcon(canvas, x, y, iconSize, icon);

        PaintUtils.setupTextPaint(getContext(), textPaint, 0x90FFFFFF, 11f, PaintUtils.TF_NORMAL, Paint.Align.LEFT);
        textPaint.getFontMetrics(fontMetrics);
        float labelY = y + (iconSize / 2f) - (fontMetrics.ascent + fontMetrics.descent) / 2f;
        canvas.drawText(label, textX, labelY, textPaint);

        PaintUtils.setupTextPaint(getContext(), textPaint, Color.WHITE, 20f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
        canvas.drawText(value, textX, y + Method.dpToPx(getContext(), 38), textPaint);
    }

    private void drawIcon(Canvas canvas, float x, float y, float size, String type) {
        iconPaint.setColor(accentColor);
        float cx = x + size/2;
        float cy = y + size/2;
        
        switch (type) {
            case "trophy":
                canvas.drawRect(x + size*0.2f, y + size*0.25f, x + size*0.8f, y + size*0.65f, iconPaint);
                canvas.drawLine(cx, y + size*0.65f, cx, y + size*0.95f, iconPaint);
                break;
            case "clock":
                canvas.drawCircle(cx, cy, size/2, iconPaint);
                canvas.drawLine(cx, cy, cx, cy - size*0.35f, iconPaint);
                canvas.drawLine(cx, cy, cx + size*0.3f, cy, iconPaint);
                break;
            case "fire":
                iconPath.reset();
                iconPath.moveTo(cx, y);
                iconPath.quadTo(x + size*1.1f, cy, cx, y + size);
                iconPath.quadTo(x - size*0.1f, cy, cx, y);
                canvas.drawPath(iconPath, iconPaint);
                break;
            case "chart":
                canvas.drawLine(x, y + size*0.8f, x + size*0.4f, y + size*0.4f, iconPaint);
                canvas.drawLine(x + size*0.4f, y + size*0.4f, x + size*0.7f, y + size*0.6f, iconPaint);
                canvas.drawLine(x + size*0.7f, y + size*0.6f, x + size, y + size*0.2f, iconPaint);
                break;
        }
    }

    private String formatTime(long seconds) {
        if (seconds == 0) return "--:--";
        return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60);
    }

    private String formatNumber(long n) {
        if (n < 1000) return String.valueOf(n);
        if (n < 1000000) return String.format(Locale.US, "%.1fK", n / 1000f);
        return String.format(Locale.US, "%.1fM", n / 1000000f);
    }
}
