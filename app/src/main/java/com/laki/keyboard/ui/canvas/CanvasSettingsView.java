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

import com.laki.keyboard.models.CanvasSettingsItem;
import com.laki.keyboard.models.CanvasSettingsSection;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.ArrayList;
import java.util.List;

public class CanvasSettingsView extends BaseCanvasView {

    private final List<CanvasSettingsSection> sections = new ArrayList<>();
    private float scrollY = 0;
    private float maxScrollY = 0;
    private final OverScroller scroller;
    private VelocityTracker velocityTracker;
    private final int touchSlop;
    private float lastTouchY;
    private boolean isScrolling = false;
    private int textColor, bgColor, cardColor, accentColor, dividerColor;
    private final float toolbarHeight;
    private final float padding;
    private final float itemHeight;

    public interface OnSettingsEventListener {
        void onBackClick();
        void onItemClick(String action);
        void onToggleChange(String action, boolean isChecked);
    }

    private OnSettingsEventListener listener;

    public CanvasSettingsView(Context context) {
        this(context, null);
    }

    public CanvasSettingsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        scroller = new OverScroller(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        toolbarHeight = dp(56);
        padding = dp(16);
        itemHeight = dp(72);
        updateColors();
    }

    public void setOnSettingsEventListener(OnSettingsEventListener listener) {
        this.listener = listener;
    }

    public void setSections(List<CanvasSettingsSection> sections) {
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
        dividerColor = isDark ? 0x1AFFFFFF : 0x1A000000;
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
        
        float titleBaseline = centerY - ((textPaint.descent() + textPaint.ascent()) / 2);
        canvas.drawText("App Settings", padding + backSize + dp(12), titleBaseline, textPaint);
        
        keyPaint.setColor(dividerColor);
        canvas.drawLine(0, fullHeaderHeight - 1, getWidth(), fullHeaderHeight - 1, keyPaint);
    }

    private void drawContent(Canvas canvas, float headerOffset) {
        canvas.save();
        canvas.clipRect(0, headerOffset, getWidth(), getHeight());
        canvas.translate(0, -scrollY + headerOffset);

        float currentY = padding;
        float w = getWidth() - 2 * padding;

        for (CanvasSettingsSection section : sections) {
            currentY = drawSection(canvas, section, padding, currentY, w);
            currentY += dp(24);
        }

        maxScrollY = Math.max(0, currentY - (getHeight() - headerOffset - getPaddingBottom()));
        canvas.restore();
    }

    private float drawSection(Canvas canvas, CanvasSettingsSection section, float x, float y, float w) {
        if (section.title != null && !section.title.isEmpty()) {
            textPaint.setColor(textColor);
            textPaint.setAlpha(179);
            textPaint.setTextSize(dp(13));
            textPaint.setTypeface(Typeface.create("sans-serif-bold", Typeface.NORMAL));
            textPaint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(section.title.toUpperCase(), x + dp(8), y + dp(14), textPaint);
            y += dp(24);
        }

        RectF cardRect = new RectF(x, y, x + w, y + section.items.size() * itemHeight);
        keyPaint.setColor(cardColor);
        canvas.drawRoundRect(cardRect, dp(16), dp(16), keyPaint);

        for (int i = 0; i < section.items.size(); i++) {
            drawItem(canvas, section.items.get(i), x, y + i * itemHeight, w, i == section.items.size() - 1);
        }

        return y + section.items.size() * itemHeight;
    }

    private void drawItem(Canvas canvas, CanvasSettingsItem item, float x, float y, float w, boolean isLast) {
        float innerX = x + dp(16);
        float centerY = y + itemHeight / 2f;
        
        // Icon
        float iconSize = dp(30);
        RectF iconRect = new RectF(innerX, centerY - iconSize/2, innerX + iconSize, centerY + iconSize/2);
        Icons.setTint(accentColor);
        Icons.draw(canvas, item.icon, iconRect);
        Icons.clearTint();

        // Text
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textPaint.setColor(textColor);
        textPaint.setAlpha(255);
        textPaint.setTextSize(dp(16));
        canvas.drawText(item.title, innerX + dp(46), centerY - dp(2), textPaint);

        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        textPaint.setColor(textColor);
        textPaint.setAlpha(153);
        textPaint.setTextSize(dp(13));
        canvas.drawText(item.desc, innerX + dp(46), centerY + dp(18), textPaint);

        // Value or Switch
        if (item.isToggle) {
            drawSwitch(canvas, x + w - dp(56), centerY - dp(12), item.isChecked);
        } else if (item.value != null && !item.value.isEmpty()) {
            textPaint.setTextAlign(Paint.Align.RIGHT);
            textPaint.setColor(accentColor);
            textPaint.setAlpha(255);
            textPaint.setTextSize(dp(14));
            canvas.drawText(item.value, x + w - dp(16), centerY + dp(5), textPaint);
        }

        if (!isLast) {
            keyPaint.setColor(dividerColor);
            canvas.drawLine(innerX + dp(46), y + itemHeight - 1, x + w, y + itemHeight - 1, keyPaint);
        }
    }

    private void drawSwitch(Canvas canvas, float x, float y, boolean isChecked) {
        float w = dp(40);
        float h = dp(24);
        RectF track = new RectF(x, y, x + w, y + h);
        
        keyPaint.setColor(isChecked ? accentColor : (isDarkTheme() ? 0x33FFFFFF : 0x1A000000));
        canvas.drawRoundRect(track, h/2, h/2, keyPaint);
        
        keyPaint.setColor(Color.WHITE);
        float thumbX = isChecked ? x + w - h/2 - dp(2) : x + h/2 + dp(2);
        canvas.drawCircle(thumbX, y + h/2, h/2 - dp(4), keyPaint);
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
        float w = getWidth() - 2 * padding;

        for (CanvasSettingsSection section : sections) {
            float sectionHeaderH = (section.title == null || section.title.isEmpty()) ? 0 : dp(24);
            if (contentY >= currentY + sectionHeaderH && contentY <= currentY + sectionHeaderH + section.items.size() * itemHeight) {
                int index = (int) ((contentY - (currentY + sectionHeaderH)) / itemHeight);
                if (index >= 0 && index < section.items.size() && x >= padding && x <= padding + w) {
                    CanvasSettingsItem item = section.items.get(index);
                    if (item.isToggle) {
                        item.isChecked = !item.isChecked;
                        if (listener != null) listener.onToggleChange(item.action, item.isChecked);
                        invalidate();
                    } else {
                        if (listener != null) listener.onItemClick(item.action);
                    }
                    return;
                }
            }
            currentY += sectionHeaderH + section.items.size() * itemHeight + dp(24);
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
