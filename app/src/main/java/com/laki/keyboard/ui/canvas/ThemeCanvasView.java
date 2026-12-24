package com.laki.keyboard.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.ViewConfiguration;
import android.widget.OverScroller;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.Safe;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.ArrayList;
import java.util.List;

public class ThemeCanvasView extends BaseCanvasView {

    private final List<ThemeSection> sections = new ArrayList<>();
    private float scrollY = 0;
    private float maxScrollY = 0;
    private final OverScroller scroller;
    private VelocityTracker velocityTracker;
    private final int touchSlop;
    private float lastTouchY;
    private boolean isScrolling = false;

    private int textColor, bgColor, cardColor, accentColor;
    private final float toolbarHeight;
    private final float padding;
    private final float itemHeight;

    public interface OnThemeEventListener {
        void onBackClick();
        void onThemeSelect(String bg, String key, String text);
    }

    private OnThemeEventListener listener;

    public ThemeCanvasView(Context context) {
        this(context, null);
    }

    public ThemeCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        scroller = new OverScroller(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        toolbarHeight = dp(56);
        padding = dp(16);
        itemHeight = dp(90);
        updateColors();
    }

    public void setOnThemeEventListener(OnThemeEventListener listener) {
        this.listener = listener;
    }

    public void setSections(List<ThemeSection> sections) {
        this.sections.clear();
        this.sections.addAll(sections);
        invalidate();
    }

    @Override
    public void updateColors() {
        boolean isDark = isDarkTheme();
        textColor = isDark ? Color.WHITE : Color.BLACK;
        bgColor = isDark ? Color.parseColor("#0F0F11") : Color.parseColor("#F5F5F5");
        cardColor = isDark ? Color.parseColor("#1E1E22") : Color.WHITE;
        accentColor = Color.parseColor("#2196F3");
        invalidate();
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        canvas.drawColor(bgColor);
        
        float topInset = getPaddingTop();
        float fullHeaderHeight = topInset + toolbarHeight;
        
        drawContent(canvas, fullHeaderHeight);
        drawHeader(canvas, topInset, fullHeaderHeight);
    }

    private void drawHeader(Canvas canvas, float topInset, float fullHeaderHeight) {
        keyPaint.setColor(bgColor);
        canvas.drawRect(0, 0, getWidth(), fullHeaderHeight, keyPaint);

        float centerY = topInset + toolbarHeight / 2f;
        float backSize = dp(24);
        
        RectF backRect = new RectF(padding, centerY - backSize/2, padding + backSize, centerY + backSize/2);
        Icons.setTint(textColor);
        Icons.draw(canvas, IconType.BACK, backRect);
        Icons.clearTint();

        textPaint.setColor(textColor);
        textPaint.setTextSize(dp(20));
        textPaint.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        textPaint.setTextAlign(Paint.Align.LEFT);
        
        drawTextCentered(canvas, "Keyboard Themes", padding + backSize + dp(12), centerY, textPaint);
        
        keyPaint.setColor(Method.isColorSimilar(bgColor, Color.BLACK) ? 0x1AFFFFFF : 0x1A000000);
        canvas.drawLine(0, fullHeaderHeight - 1, getWidth(), fullHeaderHeight - 1, keyPaint);
    }

    private void drawContent(Canvas canvas, float headerOffset) {
        canvas.save();
        canvas.clipRect(0, headerOffset, getWidth(), getHeight());
        canvas.translate(0, -scrollY + headerOffset);

        float currentY = padding;
        float availableWidth = getWidth() - 2 * padding;
        float itemWidth = (availableWidth - 2 * padding) / 3f;

        for (ThemeSection section : sections) {
            currentY = drawSection(canvas, section, padding, currentY, availableWidth, itemWidth);
            currentY += dp(24);
        }

        maxScrollY = Math.max(0, currentY - (getHeight() - headerOffset - getPaddingBottom()));
        canvas.restore();
    }

    private float drawSection(Canvas canvas, ThemeSection section, float x, float y, float w, float itemW) {
        textPaint.setColor(textColor);
        textPaint.setAlpha(179); // 70%
        textPaint.setTextSize(dp(14));
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textPaint.setTextAlign(Paint.Align.LEFT);
        
        canvas.drawText(section.title.toUpperCase(), x, y + dp(14), textPaint);
        float currentY = y + dp(28);

        List<ThemeItem> items = section.items;
        int rowCount = (int) Math.ceil(items.size() / 3.0);
        
        for (int i = 0; i < items.size(); i++) {
            int row = i / 3;
            int col = i % 3;
            float ix = x + col * (itemW + padding);
            float iy = currentY + row * (itemHeight + padding);
            drawThemeItem(canvas, items.get(i), ix, iy, itemW, itemHeight);
        }

        return currentY + rowCount * (itemHeight + padding);
    }

    private void drawThemeItem(Canvas canvas, ThemeItem item, float x, float y, float w, float h) {
        RectF rect = new RectF(x, y, x + w, y + h);
        
        // Background using BaseCanvasView helper
        drawLakiCard(canvas, rect, item.bg, dp(12));
        
        // Preview dot for key color
        float dotSize = dp(10);
        keyPaint.setColor(Safe.run(() -> {
            if ("rgb".equalsIgnoreCase(item.key)) {
                return Color.DKGRAY;
            }
            if ("liquid_glass".equalsIgnoreCase(item.key) || "glass".equalsIgnoreCase(item.key)) {
                return 0xFF80C0FF;
            }
            return Color.parseColor(item.key);
        }, Color.GRAY));
        canvas.drawCircle(rect.right - dp(12), rect.bottom - dp(12), dotSize/2, keyPaint);


        // Selection border
        keyPaint.setStyle(Paint.Style.STROKE);
        if (item.bg.equalsIgnoreCase(Method.getBgClr()) && item.key.equalsIgnoreCase(Method.getKeyClr())) {
            keyPaint.setColor(accentColor);
            keyPaint.setStrokeWidth(dp(3));
        } else {
            keyPaint.setColor(0x1AFFFFFF);
            keyPaint.setStrokeWidth(dp(1));
        }
        canvas.drawRoundRect(rect, dp(12), dp(12), keyPaint);
        keyPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (velocityTracker == null) velocityTracker = VelocityTracker.obtain();
        velocityTracker.addMovement(event);
        float x = event.getX();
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
                    scroller.fling(0, (int) scrollY, 0, (int) -velocityTracker.getYVelocity(), 0, 0, 0, (int) maxScrollY);
                    postInvalidateOnAnimation();
                } else {
                    handleUp(x, y);
                    performClick();
                }
                break;
        }
        return true;
    }

    private void handleUp(float x, float y) {
        float topInset = getPaddingTop();
        if (y < topInset + toolbarHeight && x < dp(80)) {
            if (listener != null) listener.onBackClick();
            return;
        }

        float contentY = y + scrollY - (topInset + toolbarHeight);
        float currentY = padding;
        float availableWidth = getWidth() - 2 * padding;
        float itemWidth = (availableWidth - 2 * padding) / 3f;

        for (ThemeSection section : sections) {
            float sectionHeaderH = dp(28);
            if (contentY >= currentY + sectionHeaderH) {
                float localY = contentY - (currentY + sectionHeaderH);
                int row = (int) (localY / (itemHeight + padding));
                int col = (int) ((x - padding) / (itemWidth + padding));
                int index = row * 3 + col;
                
                if (index >= 0 && index < section.items.size() && col >= 0 && col < 3) {
                    float itemX = padding + col * (itemWidth + padding);
                    float itemY = currentY + sectionHeaderH + row * (itemHeight + padding);
                    if (x >= itemX && x <= itemX + itemWidth && contentY >= itemY && contentY <= itemY + itemHeight) {
                        ThemeItem item = section.items.get(index);
                        if (listener != null) listener.onThemeSelect(item.bg, item.key, item.text);
                        return;
                    }
                }
            }
            int rows = (int) Math.ceil(section.items.size() / 3.0);
            currentY += sectionHeaderH + rows * (itemHeight + padding) + dp(24);
        }
    }

    @Override
    public boolean performClick() { return super.performClick(); }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollY = scroller.getCurrY();
            invalidate();
            postInvalidateOnAnimation();
        }
    }

    public static class ThemeSection {
        String title;
        List<ThemeItem> items;
        public ThemeSection(String title, List<ThemeItem> items) {
            this.title = title; this.items = items;
        }
    }

    public static class ThemeItem {
        String bg, key, text;
        public ThemeItem(String bg, String key, String text) {
            this.bg = bg; this.key = key; this.text = text;
        }
    }
}


