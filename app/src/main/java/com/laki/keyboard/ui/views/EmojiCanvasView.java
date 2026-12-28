package com.laki.keyboard.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;

import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.ui.canvas.BaseCanvasView;
import com.laki.keyboard.ui.theme.KawaiiThemeRenderer;
import com.laki.keyboard.ui.theme.SuaveWhiteThemeRenderer;
import com.laki.keyboard.utils.Category;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EmojiCanvasView extends BaseCanvasView {

    private int keyColor, specialKeyColor, textColor;
    private int selectionColor;

    private int topBarHeight, bottomBarHeight, emojiSize;
    private int columns = 9;

    private final IconType[] categoryIcons = {IconType.RECENT, IconType.EMOJI, IconType.PEOPLE, IconType.NATURE, IconType.FOOD, IconType.TRANSPORT, IconType.EVENT, IconType.OBJECT, IconType.SYMBOL, IconType.FLAG};
    private int selectedCategoryIndex = 0;

    private final List<String> currentEmojis = new ArrayList<>();
    private float scrollY = 0;
    private float maxScrollY = 0;
    private float lastTouchY;
    private float lastTouchX;
    private float startTouchX;
    private float startTouchY;
    private boolean isScrolling = false;
    private boolean isHorizontalSwipe = false;

    private OverallShared prefs;
    private static final String PREF_HISTORY = "historyemoji";
    private static final int MAX_HISTORY = 40;

    public interface OnEmojiEventListener {
        void onEmojiClick(String emoji);
        void onBackToAbc();
        void onBackspace();
    }

    private OnEmojiEventListener listener;

    public EmojiCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            topBarHeight = (int) dp(50);
            bottomBarHeight = (int) dp(60);
            prefs = OverallShared.getInstance(context);
            updateColors();
            loadCategory(selectedCategoryIndex);
        } catch (Exception e) {
            logE("Error in constructor", e);
        }
    }

    @Override
    public void updateColors() {
        try {
            keyColor = getPrimaryColor();
            textColor = getTextColor();
            specialKeyColor = getSecondaryColor();
            selectionColor = keyColor;
            invalidate();
        } catch (Exception e) {
            logE("Error in updateColors", e);
        }
    }

    public void setOnEmojiEventListener(OnEmojiEventListener listener) {
        this.listener = listener;
    }

    private void loadCategory(int index) {
        try {
            currentEmojis.clear();
            switch (index) {
                case 0: loadHistory(); break;
                case 1: currentEmojis.addAll(Arrays.asList(Category.smileys)); break;
                case 2: currentEmojis.addAll(Arrays.asList(Category.people)); break;
                case 3: currentEmojis.addAll(Arrays.asList(Category.nature)); break;
                case 4: currentEmojis.addAll(Arrays.asList(Category.food)); break;
                case 5: currentEmojis.addAll(Arrays.asList(Category.travel)); break;
                case 6: currentEmojis.addAll(Arrays.asList(Category.events)); break;
                case 7: currentEmojis.addAll(Arrays.asList(Category.objects)); break;
                case 8: currentEmojis.addAll(Arrays.asList(Category.symbols)); break;
                case 9: currentEmojis.addAll(Arrays.asList(Category.flags)); break;
            }
            scrollY = 0;
            updateMaxScroll();
            invalidate();
        } catch (Exception e) {
            logE("Error in loadCategory", e);
        }
    }

    private void loadHistory() {
        try {
            String history = prefs.getString(PREF_HISTORY, "");
            if (!history.isEmpty()) {
                currentEmojis.addAll(Arrays.asList(history.split(",")));
            }
        } catch (Exception e) {
            logE("Error in loadHistory", e);
        }
    }

    private void saveToHistory(String emoji) {
        try {
            if (emoji == null || emoji.trim().isEmpty()) return;
            String history = prefs.getString(PREF_HISTORY, "");
            List<String> list = new ArrayList<>();
            if (!history.isEmpty()) list.addAll(Arrays.asList(history.split(",")));
            list.remove(emoji);
            list.add(0, emoji);
            if (list.size() > MAX_HISTORY) list = list.subList(0, MAX_HISTORY);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                sb.append(list.get(i)).append(i < list.size() - 1 ? "," : "");
            }
            prefs.putString(PREF_HISTORY, sb.toString());
        } catch (Exception e) {
            logE("Error in saveToHistory", e);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        try {
            super.onSizeChanged(w, h, oldw, oldh);
            columns = isLandscape() ? 15 : 9;
            emojiSize = w / columns;
            updateMaxScroll();
        } catch (Exception e) {
            logE("Error in onSizeChanged", e);
        }
    }

    private void updateMaxScroll() {
        try {
            if (columns == 0) return;
            int rows = (int) Math.ceil((double) currentEmojis.size() / columns);
            int totalContentHeight = rows * emojiSize;
            int visibleHeight = getHeight() - topBarHeight - bottomBarHeight;
            maxScrollY = Math.max(0, totalContentHeight - visibleHeight);
        } catch (Exception e) {
            logE("Error in updateMaxScroll", e);
        }
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        drawLakiCard(canvas, new RectF(0, 0, getWidth(), getHeight()), Method.getBgClr(), 0);

        drawCategoryBar(canvas);
        drawEmojiGrid(canvas);
        drawBottomBar(canvas);
    }

    private void drawCategoryBar(Canvas canvas) {
        try {
            float backWidth = dp(48);
            float remainingWidth = getWidth() - backWidth;
            float itemWidth = remainingWidth / categoryIcons.length;

            RectF backRect = new RectF(dp(4), dp(4), backWidth - dp(4), topBarHeight - dp(4));

            if (KawaiiThemeRenderer.isKawaiiTheme() || SuaveWhiteThemeRenderer.isSuaveWhiteTheme()) {
                if (KawaiiThemeRenderer.isKawaiiTheme()) {
                    KawaiiThemeRenderer.drawKawaiiButton(canvas, backRect, keyPaint, textPaint, null, IconType.LEFT, getContext(), false);
                } else {
                    SuaveWhiteThemeRenderer.drawSuaveButton(canvas, backRect, keyPaint, textPaint, null, IconType.LEFT, getContext(), false);
                }

                PaintUtils.setupStrokePaint(getContext(), keyPaint, KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : Color.parseColor("#171824"), 1f);
                keyPaint.setAlpha(40);
                float margin = dp(12);
                canvas.drawLine(backWidth, margin, backWidth, topBarHeight - margin, keyPaint);

                for (int i = 0; i < categoryIcons.length; i++) {
                    float inset = dp(2);
                    RectF rect = new RectF(backWidth + i * itemWidth + inset, inset, backWidth + (i + 1) * itemWidth - inset, topBarHeight - inset);
                    boolean isSelected = (i == selectedCategoryIndex);
                    if (KawaiiThemeRenderer.isKawaiiTheme()) {
                        KawaiiThemeRenderer.drawKawaiiButton(canvas, rect, keyPaint, textPaint, null, categoryIcons[i], getContext(), isSelected);
                    } else {
                        SuaveWhiteThemeRenderer.drawSuaveButton(canvas, rect, keyPaint, textPaint, null, categoryIcons[i], getContext(), isSelected);
                    }
                }
                return;
            }

            float iconInset = dp(10);
            RectF backIconRect = new RectF(backRect.left + iconInset, backRect.top + iconInset, backRect.right - iconInset, backRect.bottom - iconInset);
            Icons.setTint(textColor);
            Icons.draw(canvas, IconType.LEFT, backIconRect);
            Icons.clearTint();

            PaintUtils.setupStrokePaint(getContext(), keyPaint, textColor, 1f);
            keyPaint.setAlpha(40);
            float margin = dp(12);
            canvas.drawLine(backWidth, margin, backWidth, topBarHeight - margin, keyPaint);

            for (int i = 0; i < categoryIcons.length; i++) {
                RectF rect = new RectF(backWidth + i * itemWidth, 0, backWidth + (i + 1) * itemWidth, topBarHeight);
                int iconClr = textColor;
                if (i == selectedCategoryIndex) {
                    PaintUtils.setupFillPaint(statePaint, selectionColor);
                    canvas.drawCircle(rect.centerX(), rect.centerY(), Math.min(rect.width(), rect.height()) * 0.45f, statePaint);
                    iconClr = Method.getContrastColor(selectionColor);
                }
                Icons.setTint(iconClr);
                Icons.draw(canvas, categoryIcons[i], rect);
                Icons.clearTint();
            }
        } catch (Exception e) {
            logE("Error in drawCategoryBar", e);
        }
    }


    private void drawEmojiGrid(Canvas canvas) {
        try {
            canvas.save();
            canvas.clipRect(0, topBarHeight, getWidth(), getHeight() - bottomBarHeight);
            canvas.translate(0, -scrollY + topBarHeight);

            textPaint.setTextSize(emojiSize * 0.65f);
            textPaint.setColor(textColor);
            textPaint.setTextAlign(Paint.Align.CENTER);
            float totalGridWidth = columns * emojiSize;
            float offsetX = (getWidth() - totalGridWidth) / 2f;

            for (int i = 0; i < currentEmojis.size(); i++) {
                int row = i / columns;
                int col = i % columns;
                float x = offsetX + col * emojiSize + emojiSize / 2f;
                float y = row * emojiSize + emojiSize / 2f - ((textPaint.descent() + textPaint.ascent()) / 2);
                float absoluteY = row * emojiSize - scrollY + topBarHeight;
                if (absoluteY + emojiSize > topBarHeight && absoluteY < getHeight() - bottomBarHeight) {
                    canvas.drawText(currentEmojis.get(i), x, y, textPaint);
                }
            }
            canvas.restore();
        } catch (Exception e) {
            logE("Error in drawEmojiGrid", e);
        }
    }

    private void drawBottomBar(Canvas canvas) {
        try {
            float yStart = getHeight() - bottomBarHeight;
            float margin = dp(6);
            float btnHeight = bottomBarHeight - margin * 2;
            float abcWidth = isLandscape() ? dp(120) : dp(70);
            float delWidth = isLandscape() ? dp(100) : dp(60);

            RectF abcRect = new RectF(margin, yStart + margin, abcWidth, yStart + margin + btnHeight);
            RectF delRect = new RectF(getWidth() - delWidth - margin, yStart + margin, getWidth() - margin, yStart + margin + btnHeight);
            RectF spaceRect = new RectF(abcWidth + margin * 2, yStart + margin, getWidth() - delWidth - margin * 2, yStart + margin + btnHeight);

            if (KawaiiThemeRenderer.isKawaiiTheme() || SuaveWhiteThemeRenderer.isSuaveWhiteTheme()) {
                if (KawaiiThemeRenderer.isKawaiiTheme()) {
                    KawaiiThemeRenderer.drawKawaiiButton(canvas, abcRect, keyPaint, textPaint, "Abc", null, getContext(), false);
                    KawaiiThemeRenderer.drawKawaiiButton(canvas, delRect, keyPaint, textPaint, null, IconType.BACKSPACE, getContext(), false);
                    KawaiiThemeRenderer.drawKawaiiButton(canvas, spaceRect, keyPaint, textPaint, "", null, getContext(), false);
                } else {
                    SuaveWhiteThemeRenderer.drawSuaveButton(canvas, abcRect, keyPaint, textPaint, "Abc", null, getContext(), false);
                    SuaveWhiteThemeRenderer.drawSuaveButton(canvas, delRect, keyPaint, textPaint, null, IconType.BACKSPACE, getContext(), false);
                    SuaveWhiteThemeRenderer.drawSuaveButton(canvas, spaceRect, keyPaint, textPaint, "", null, getContext(), false);
                }
                return;
            }

            PaintUtils.setupFillPaint(keyPaint, specialKeyColor);
            canvas.drawRoundRect(abcRect, dp(10), dp(10), keyPaint);
            PaintUtils.setupTextPaint(getContext(), textPaint, textColor, 16f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
            canvas.drawText("Abc", abcRect.centerX(), abcRect.centerY() - ((textPaint.descent() + textPaint.ascent()) / 2), textPaint);

            PaintUtils.setupFillPaint(keyPaint, specialKeyColor);
            canvas.drawRoundRect(delRect, dp(10), dp(10), keyPaint);
            Icons.setTint(textColor);
            Icons.draw(canvas, IconType.BACKSPACE, delRect);
            Icons.clearTint();

            PaintUtils.setupFillPaint(keyPaint, keyColor);
            canvas.drawRoundRect(spaceRect, dp(10), dp(10), keyPaint);
        } catch (Exception e) {
            logE("Error in drawBottomBar", e);
        }
    }



    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startTouchX = x; startTouchY = y; lastTouchY = y; lastTouchX = x;
                isScrolling = false; isHorizontalSwipe = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!isHorizontalSwipe && !isScrolling) {
                    if (Math.abs(x - startTouchX) > Math.abs(y - startTouchY) && Math.abs(x - startTouchX) > dp(10)) isHorizontalSwipe = true;
                    else if (Math.abs(y - startTouchY) > dp(10)) isScrolling = true;
                }
                if (isScrolling && y > topBarHeight && y < getHeight() - bottomBarHeight) {
                    scrollY += (lastTouchY - y);
                    scrollY = Math.max(0, Math.min(scrollY, maxScrollY));
                    invalidate();
                }
                lastTouchY = y; lastTouchX = x;
                break;
            case MotionEvent.ACTION_UP:
                if (isHorizontalSwipe) {
                    float totalDeltaX = x - startTouchX;
                    if (Math.abs(totalDeltaX) > getWidth() * 0.2f) {
                        selectedCategoryIndex = (totalDeltaX > 0) ? (selectedCategoryIndex - 1 + categoryIcons.length) % categoryIcons.length : (selectedCategoryIndex + 1) % categoryIcons.length;
                        loadCategory(selectedCategoryIndex);
                    }
                } else if (!isScrolling) {
                    if (y < topBarHeight) handleTopBarClick(x);
                    else if (y > getHeight() - bottomBarHeight) handleBottomBarClick(x);
                    else handleEmojiClick(x, y);
                }
                performClick();
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() { return super.performClick(); }

    private void handleTopBarClick(float x) {
        float backWidth = dp(48);
        if (x < backWidth) {
            if (listener != null) listener.onBackToAbc();
        } else {
            float remainingWidth = getWidth() - backWidth;
            if (remainingWidth > 0) {
                float itemWidth = remainingWidth / categoryIcons.length;
                int index = (int) ((x - backWidth) / itemWidth);
                if (index >= 0 && index < categoryIcons.length) {
                    selectedCategoryIndex = index;
                    loadCategory(index);
                }
            }
        }
    }

    private void handleBottomBarClick(float x) {
        float margin = dp(6);
        float abcWidth = isLandscape() ? dp(120) : dp(70);
        float delWidth = isLandscape() ? dp(100) : dp(60);
        if (x < abcWidth + margin) {
            if (listener != null) listener.onBackToAbc();
        } else if (x > getWidth() - delWidth - margin) {
            if (listener != null) listener.onBackspace();
        } else {
            if (listener != null) listener.onEmojiClick(" ");
        }
    }

    private void handleEmojiClick(float x, float y) {
        if (emojiSize <= 0) return;
        float totalGridWidth = columns * emojiSize;
        float offsetX = (getWidth() - totalGridWidth) / 2f;
        int col = (int) ((x - offsetX) / emojiSize);
        int row = (int) ((y - topBarHeight + scrollY) / emojiSize);
        if (col < 0 || col >= columns) return;
        int index = row * columns + col;
        if (index >= 0 && index < currentEmojis.size()) {
            String emoji = currentEmojis.get(index);
            if (listener != null) listener.onEmojiClick(emoji);
            if (selectedCategoryIndex != 0) saveToHistory(emoji);
        }
    }
}
