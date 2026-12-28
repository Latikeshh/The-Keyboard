package com.laki.keyboard.ui.views;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.ViewConfiguration;
import android.widget.OverScroller;

import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.ui.theme.KawaiiThemeRenderer;
import com.laki.keyboard.ui.theme.SuaveWhiteThemeRenderer;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CanvasClipboardView extends com.laki.keyboard.ui.canvas.BaseCanvasView {

    private List<ClipboardItem> items = new ArrayList<>();
    private Paint cardPaint;
    private TextPaint textPaint;

    private float scrollY = 0;
    private int maxScrollY = 0;
    private OverScroller scroller;
    private VelocityTracker velocityTracker;
    private int touchSlop;
    private float lastTouchY;
    private boolean isScrolling = false;

    private int textColor, cardColor;
    private SharedPreferences prefs;

    private RectF pinnedTitleBounds = new RectF();
    private RectF recentTitleBounds = new RectF();

    private boolean isConfirmingClear = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable resetConfirmRunnable = () -> {
        isConfirmingClear = false;
        invalidate();
    };

    public interface OnClipboardEventListener {
        void onItemClick(String text);
    }

    private OnClipboardEventListener listener;

    public CanvasClipboardView(Context context) {
        this(context, null);
    }

    public CanvasClipboardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        try {
            scroller = new OverScroller(context);
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            prefs = context.getSharedPreferences("clipboard_prefs", Context.MODE_PRIVATE);

            cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setTextSize(14 * density);

            loadItems();
            updateColors();
        } catch (Exception e) {
            LakiLogger.e("Error in init of CanvasClipboardView", e);
        }
    }

    public void setOnClipboardEventListener(OnClipboardEventListener listener) {
        this.listener = listener;
    }

    @Override
    public void updateColors() {
        try {
            int bgColor = getBackgroundColor();
            textColor = getTextColor();

            if (Method.isDark(bgColor)) {
                cardColor = Color.argb(40, 255, 255, 255);
            } else {
                cardColor = Color.argb(40, 0, 0, 0);
            }

            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in updateColors of CanvasClipboardView", e);
        }
    }

    public void updateMargins() {
        calculateLayout();
        invalidate();
    }

    public void addItem(String text) {
        try {
            if (text == null || text.trim().isEmpty()) return;

            boolean wasPinned = false;
            // Check if item already exists
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).text.equals(text)) {
                    wasPinned = items.get(i).isPinned;
                    items.remove(i);
                    break;
                }
            }

            items.add(0, new ClipboardItem(text, wasPinned));

            // Keep only last 30 unpinned items
            int unpinnedCount = 0;
            List<ClipboardItem> toRemove = new ArrayList<>();
            for (ClipboardItem item : items) {
                if (!item.isPinned) {
                    unpinnedCount++;
                    if (unpinnedCount > 30) {
                        toRemove.add(item);
                    }
                }
            }
            items.removeAll(toRemove);

            sortItems();
            saveItems();
            calculateLayout();
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in addItem of CanvasClipboardView", e);
        }
    }

    private void sortItems() {
        try {
            Collections.sort(items, (a, b) -> {
                if (a.isPinned && !b.isPinned) return -1;
                if (!a.isPinned && b.isPinned) return 1;
                return 0;
            });
        } catch (Exception e) {
            LakiLogger.e("Error in sortItems of CanvasClipboardView", e);
        }
    }

    private void calculateLayout() {
        try {
            if (getWidth() == 0) return;
            float margin = 8 * density;
            float padding = 8 * density;
            float iconSize = 30 * density;
            float titleHeight = 40 * density;

            int columns = Method.isLandscape(getContext()) ? 3 : 2;
            float cardWidth = (getWidth() - (columns + 1) * margin) / columns;
            float cardHeight = Method.isLandscape(getContext()) ? 85 * density : 105 * density;

            List<ClipboardItem> pinnedItems = new ArrayList<>();
            List<ClipboardItem> recentItems = new ArrayList<>();
            for (ClipboardItem item : items) {
                if (item.isPinned) pinnedItems.add(item);
                else recentItems.add(item);
            }

            float currentY = margin;

            // Pinned Section
            if (!pinnedItems.isEmpty()) {
                pinnedTitleBounds.set(margin, currentY, getWidth() - margin, currentY + titleHeight);
                currentY += titleHeight;
                for (int i = 0; i < pinnedItems.size(); i++) {
                    int row = i / columns;
                    int col = i % columns;
                    float left = margin + col * (cardWidth + margin);
                    float top = currentY + row * (cardHeight + margin);
                    pinnedItems.get(i).bounds.set(left, top, left + cardWidth, top + cardHeight);
                }
                int rows = (pinnedItems.size() + columns - 1) / columns;
                currentY += rows * (cardHeight + margin) + 15 * density;
            } else {
                pinnedTitleBounds.setEmpty();
            }

            // Recent Section
            if (!recentItems.isEmpty() || items.isEmpty()) {
                recentTitleBounds.set(margin, currentY, getWidth() - margin, currentY + titleHeight);
                currentY += titleHeight;
                for (int i = 0; i < recentItems.size(); i++) {
                    int row = i / columns;
                    int col = i % columns;
                    float left = margin + col * (cardWidth + margin);
                    float top = currentY + row * (cardHeight + margin);
                    recentItems.get(i).bounds.set(left, top, left + cardWidth, top + cardHeight);
                }
                int rows = (recentItems.size() + columns - 1) / columns;
                currentY += rows * (cardHeight + margin);
            } else {
                recentTitleBounds.setEmpty();
            }

            // Finalize per-item layout
            for (ClipboardItem item : items) {
                float textWidth = cardWidth - padding * 2;
                float textHeightLimit = cardHeight - padding * 2.5f - iconSize;

                textPaint.setTextSize(14 * density);
                textPaint.setTypeface(Typeface.DEFAULT);

                item.staticLayout = createStaticLayout(item.text, (int) textWidth);

                if (item.staticLayout.getHeight() > textHeightLimit) {
                    int maxLines = item.staticLayout.getLineCount();
                    for (int l = 0; l < item.staticLayout.getLineCount(); l++) {
                        if (item.staticLayout.getLineBottom(l) > textHeightLimit) {
                            maxLines = l;
                            break;
                        }
                    }
                    
                    if (maxLines > 0) {
                        int lastLineStart = item.staticLayout.getLineStart(maxLines - 1);
                        CharSequence firstPart = item.text.subSequence(0, lastLineStart);
                        CharSequence lastLinePart = item.text.subSequence(lastLineStart, item.text.length());
                        CharSequence ellipsizedLastLine = TextUtils.ellipsize(lastLinePart, textPaint, textWidth, TextUtils.TruncateAt.END);
                        item.staticLayout = createStaticLayout(firstPart.toString() + ellipsizedLastLine.toString(), (int) textWidth);
                    } else {
                        item.staticLayout = createStaticLayout(TextUtils.ellipsize(item.text, textPaint, textWidth, TextUtils.TruncateAt.END).toString(), (int) textWidth);
                    }
                }

                item.deleteBounds.set(item.bounds.right - iconSize - padding,
                                     item.bounds.bottom - iconSize - padding,
                                     item.bounds.right - padding,
                                     item.bounds.bottom - padding);

                item.pinBounds.set(item.deleteBounds.left - iconSize - padding,
                                   item.bounds.bottom - iconSize - padding,
                                   item.deleteBounds.left - padding,
                                   item.bounds.bottom - padding);
            }

            maxScrollY = (int) Math.max(0, currentY - getHeight() + margin);
        } catch (Exception e) {
            LakiLogger.e("Error in calculateLayout of CanvasClipboardView", e);
        }
    }

    private StaticLayout createStaticLayout(String text, int width) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return StaticLayout.Builder.obtain(text, 0, text.length(), textPaint, width)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(0.0f, 1.0f)
                    .setIncludePad(false)
                    .build();
        } else {
            return new StaticLayout(text, textPaint, width, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);
        }
    }

    private void saveItems() {
        try {
            JSONArray array = new JSONArray();
            for (ClipboardItem item : items) {
                JSONObject obj = new JSONObject();
                obj.put("text", item.text);
                obj.put("pinned", item.isPinned);
                array.put(obj);
            }
            prefs.edit().putString("items", array.toString()).apply();
        } catch (Exception e) {
            LakiLogger.e("Error in saveItems of CanvasClipboardView", e);
        }
    }

    private void loadItems() {
        try {
            String json = prefs.getString("items", null);
            if (json != null) {
                JSONArray array = new JSONArray(json);
                items.clear();
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    items.add(new ClipboardItem(obj.getString("text"), obj.getBoolean("pinned")));
                }
                sortItems();
            }
        } catch (Exception e) {
            LakiLogger.e("Error in loadItems of CanvasClipboardView", e);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        calculateLayout();
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        try {
            RectF bgRect = new RectF(0, scrollY, getWidth(), scrollY + getHeight());
            drawLakiCard(canvas, bgRect, Method.getBgClr(), 0);

            canvas.save();
            canvas.translate(0, -scrollY);

            float viewportTop = scrollY;
            float viewportBottom = scrollY + getHeight();

            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            textPaint.setTextSize(13 * density);

            if (!pinnedTitleBounds.isEmpty() && pinnedTitleBounds.bottom > viewportTop && pinnedTitleBounds.top < viewportBottom) {
                textPaint.setColor(KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : (SuaveWhiteThemeRenderer.isSuaveWhiteTheme() ? Color.parseColor("#2D3142") : textColor));
                textPaint.setAlpha(160);
                canvas.drawText("PINNED", pinnedTitleBounds.left + 5 * density, pinnedTitleBounds.bottom - 10 * density, textPaint);
                textPaint.setAlpha(255);
            }

            if (!recentTitleBounds.isEmpty() && recentTitleBounds.bottom > viewportTop && recentTitleBounds.top < viewportBottom) {
                textPaint.setColor(KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : (SuaveWhiteThemeRenderer.isSuaveWhiteTheme() ? Color.parseColor("#2D3142") : textColor));
                textPaint.setAlpha(160);
                String title = isConfirmingClear ? "TAP AGAIN TO CLEAR RECENT" : "RECENT";
                if (isConfirmingClear) {
                    textPaint.setColor(Color.RED);
                    textPaint.setAlpha(200);
                }
                canvas.drawText(title, recentTitleBounds.left + 5 * density, recentTitleBounds.bottom - 10 * density, textPaint);
                textPaint.setAlpha(255);
            }

            for (int i = 0; i < items.size(); i++) {
                ClipboardItem item = items.get(i);
                // Optimization: Only draw items visible in the current scroll viewport
                if (item.bounds.bottom > viewportTop && item.bounds.top < viewportBottom) {
                    drawItem(canvas, item, i);
                }
            }

            canvas.restore();
        } catch (Exception e) {
            LakiLogger.e("Error in onDraw of CanvasClipboardView", e);
        }
    }

    private void drawItem(Canvas canvas, ClipboardItem item, int index) {
        // Card Background
        cardPaint.setStyle(Paint.Style.FILL);
        if (KawaiiThemeRenderer.isKawaiiTheme()) {
            KawaiiThemeRenderer.drawKawaiiCard(canvas, item.bounds, index, getContext());
        } else if (SuaveWhiteThemeRenderer.isSuaveWhiteTheme()) {
            SuaveWhiteThemeRenderer.drawSuaveCard(canvas, item.bounds, index, getContext());
        } else {
            cardPaint.setColor(cardColor);
            canvas.drawRoundRect(item.bounds, 16 * density, 16 * density, cardPaint);

            // Card Border
            cardPaint.setStyle(Paint.Style.STROKE);
            cardPaint.setStrokeWidth(1 * density);
            int borderAlpha = Method.isDark(cardColor) ? 40 : 20;
            cardPaint.setColor(textColor);
            cardPaint.setAlpha(borderAlpha);
            canvas.drawRoundRect(item.bounds, 16 * density, 16 * density, cardPaint);
            cardPaint.setAlpha(255);
            cardPaint.setStyle(Paint.Style.FILL);
        }

        // Card Text
        canvas.save();
        canvas.translate(item.bounds.left + 12 * density, item.bounds.top + 12 * density);
        textPaint.setColor(KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : (SuaveWhiteThemeRenderer.isSuaveWhiteTheme() ? SuaveWhiteThemeRenderer.COLOR_KEY_TEXT : textColor));
        textPaint.setTextSize(14 * density);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        if (item.staticLayout != null) {
            item.staticLayout.draw(canvas);
        }
        canvas.restore();

        // Icon backgrounds
        int iconBgColor = KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : (SuaveWhiteThemeRenderer.isSuaveWhiteTheme() ? SuaveWhiteThemeRenderer.COLOR_KEY_TEXT : textColor);
        cardPaint.setColor(iconBgColor);
        cardPaint.setAlpha(item.isPinned ? 50 : 20);
        canvas.drawCircle(item.pinBounds.centerX(), item.pinBounds.centerY(), item.pinBounds.width() / 2f, cardPaint);

        cardPaint.setAlpha(20);
        canvas.drawCircle(item.deleteBounds.centerX(), item.deleteBounds.centerY(), item.deleteBounds.width() / 2f, cardPaint);
        cardPaint.setAlpha(255);

        // Icons
        Icons.setTint(KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : (SuaveWhiteThemeRenderer.isSuaveWhiteTheme() ? SuaveWhiteThemeRenderer.COLOR_KEY_TEXT : textColor));
        Icons.draw(canvas, item.isPinned ? IconType.PIN : IconType.PIN_OFF, item.pinBounds);
        Icons.draw(canvas, IconType.DELETE, item.deleteBounds);
        Icons.clearTint();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (velocityTracker == null) velocityTracker = VelocityTracker.obtain();
        velocityTracker.addMovement(event);

        float y = event.getY();
        float x = event.getX();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchY = y;
                if (!scroller.isFinished()) scroller.abortAnimation();
                isScrolling = false;
                break;

            case MotionEvent.ACTION_MOVE:
                float deltaY = lastTouchY - y;
                if (!isScrolling && Math.abs(deltaY) > touchSlop) {
                    isScrolling = true;
                }
                if (isScrolling) {
                    scrollY += deltaY;
                    clampScroll();
                    lastTouchY = y;
                    invalidate();
                }
                break;

            case MotionEvent.ACTION_UP:
                if (!isScrolling) {
                    handleTap(x, y + scrollY);
                    performClick();
                } else {
                    velocityTracker.computeCurrentVelocity(1000);
                    int initialVelocity = (int) velocityTracker.getYVelocity();
                    scroller.fling(0, (int) scrollY, 0, -initialVelocity, 0, 0, 0, maxScrollY);
                    postInvalidateOnAnimation();
                }
                recycleVelocityTracker();
                isScrolling = false;
                break;
                
            case MotionEvent.ACTION_CANCEL:
                recycleVelocityTracker();
                isScrolling = false;
                break;
        }
        return true;
    }

    private void recycleVelocityTracker() {
        if (velocityTracker != null) {
            velocityTracker.recycle();
            velocityTracker = null;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void handleTap(float x, float y) {
        for (int i = 0; i < items.size(); i++) {
            ClipboardItem item = items.get(i);
            if (item.bounds.contains(x, y)) {
                if (item.deleteBounds.contains(x, y)) {
                    items.remove(i);
                    saveItems();
                    calculateLayout();
                    invalidate();
                    return;
                }
                if (item.pinBounds.contains(x, y)) {
                    item.isPinned = !item.isPinned;
                    sortItems();
                    saveItems();
                    calculateLayout();
                    invalidate();
                    return;
                }
                if (listener != null) {
                    listener.onItemClick(item.text);
                }
                return;
            }
        }
    }

    private void clampScroll() {
        if (scrollY < 0) scrollY = 0;
        if (scrollY > maxScrollY) scrollY = maxScrollY;
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollY = scroller.getCurrY();
            invalidate();
            postInvalidateOnAnimation();
        }
    }

    public void clearAll() {
        if (!isConfirmingClear) {
            isConfirmingClear = true;
            LakiToast.showInfo(getContext(), "Tap again to clear all recent items");
            invalidate();
            handler.removeCallbacks(resetConfirmRunnable);
            handler.postDelayed(resetConfirmRunnable, 3000);
            return;
        }

        isConfirmingClear = false;
        handler.removeCallbacks(resetConfirmRunnable);

        items.removeIf(item -> !item.isPinned);
        saveItems();
        calculateLayout();
        invalidate();
    }

    private static class ClipboardItem {
        String text;
        boolean isPinned;
        RectF bounds = new RectF();
        RectF pinBounds = new RectF();
        RectF deleteBounds = new RectF();
        StaticLayout staticLayout;

        ClipboardItem(String text, boolean isPinned) {
            this.text = text;
            this.isPinned = isPinned;
        }
    }
}


