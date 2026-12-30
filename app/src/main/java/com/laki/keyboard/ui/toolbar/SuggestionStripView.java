package com.laki.keyboard.ui.toolbar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.Scroller;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.ui.theme.KawaiiThemeRenderer;
import com.laki.keyboard.ui.theme.SuaveWhiteThemeRenderer;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.ArrayList;
import java.util.List;


public class SuggestionStripView extends FrameLayout {

    private List<String> suggestions = new ArrayList<>();
    private List<Float> suggestionWidths = new ArrayList<>();
    private float totalContentWidth = 0;
    
    private Paint textPaint;
    private Paint dividerPaint;
    private final RectF iconDrawRect = new RectF();
    private final RectF loadingBadgeRect = new RectF();
    private final Paint badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int textColor;
    private int dividerColor;
    
    private Scroller scroller;
    private GestureDetector gestureDetector;

    // Paste Button specific
    private boolean showPasteButton = false;
    private float pasteButtonWidth = 0;
    private final String pasteText = "Paste";

    // Loading State specific
    private boolean isLoading = false;
    private String loadingMessage = "Syncing dictionary...";

    public interface OnSuggestionEventListener {
        void onSuggestionClick(String word);
        void onPasteClick();
    }
    
    private OnSuggestionEventListener listener;

    public SuggestionStripView(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            init(context);
        } catch (Exception e) {
            LakiLogger.e("Error in SuggestionStripView constructor", e);
        }
    }

    private void init(Context context) {
        try {
            setWillNotDraw(false);
            textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setTextAlign(Paint.Align.LEFT);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

            dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            dividerPaint.setStrokeWidth(2f);

            scroller = new Scroller(context);
            gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                    try {
                        scrollBy((int) distanceX, 0);
                        return true;
                    } catch (Exception e) {
                        LakiLogger.e("Error in suggestion scroll", e);
                        return false;
                    }
                }

                @Override
                public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                    try {
                        scroller.fling(getScrollX(), 0, (int) -velocityX, 0, 0, Math.max(0, (int) (totalContentWidth - getWidth())), 0, 0);
                        invalidate();
                        return true;
                    } catch (Exception e) {
                        LakiLogger.e("Error in suggestion fling", e);
                        return false;
                    }
                }

                @Override
                public boolean onSingleTapUp(MotionEvent e) {
                    try {
                        handleTap(e.getX() + getScrollX());
                        return true;
                    } catch (Exception f) {
                        LakiLogger.e("Error in suggestion tap", f);
                        return false;
                    }
                }
            });

            updateColors();
        } catch (Exception e) {
            LakiLogger.e("Error in init of SuggestionStripView", e);
        }
    }

    private void handleTap(float x) {
        try {
            float currentX = 0;
            if (totalContentWidth < getWidth()) {
                currentX = (getWidth() - totalContentWidth) / 2f;
            }
            
            // Check Paste Button Click
            if (showPasteButton) {
                if (x >= currentX && x <= currentX + pasteButtonWidth) {
                    if (listener != null) listener.onPasteClick();
                    return;
                }
                currentX += pasteButtonWidth;
            }

            if (suggestions.isEmpty()) return;
            
            float padding = 40 * Variables.density;
            for (int i = 0; i < suggestions.size(); i++) {
                float wordWidth = suggestionWidths.get(i);
                float cellWidth = wordWidth + padding;
                if (x >= currentX && x <= currentX + cellWidth) {
                    if (listener != null) listener.onSuggestionClick(suggestions.get(i));
                    return;
                }
                currentX += cellWidth;
            }
        } catch (Exception e) {
            LakiLogger.e("Error in handleTap of SuggestionStripView", e);
        }
    }

    public void updateColors() {
        updateColors(null);
    }

    public void updateColors(AppThemeManager.ThemeColors theme) {
        try {
            if (KawaiiThemeRenderer.isKawaiiTheme()) {
                textColor = KawaiiThemeRenderer.COLOR_CHARCOAL;
            } else if (SuaveWhiteThemeRenderer.isSuaveWhiteTheme()) {
                textColor = Color.parseColor("#555555");
            } else {
                textColor = Method.textclr();
                String bgClrStr = Method.getBgClr().split(",")[0];
                int bgColor = Color.parseColor(bgClrStr);
                
                if (Math.abs(Color.luminance(textColor) - Color.luminance(bgColor)) < 0.15) {
                    textColor = Method.getContrastColor(bgColor);
                }
            }
            
            String bgClrStr2 = Method.getBgClr().split(",")[0];
            int bgColor2 = Color.parseColor(bgClrStr2);
            dividerColor = Method.isDark(bgColor2) ? 0xFF3C4043 : 0xFFE0E0E0;
            
            textPaint.setColor(textColor);
            textPaint.clearShadowLayer();
            dividerPaint.setColor(dividerColor);
            updateGlassViews();
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in updateColors of SuggestionStripView", e);
        }
    }


    public void setOnSuggestionEventListener(OnSuggestionEventListener listener) {
        this.listener = listener;
    }

    public void setSuggestions(List<String> suggestions) {
        try {
            this.suggestions = suggestions;
            calculateWidths();
            scrollTo(0, 0);
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in setSuggestions of SuggestionStripView", e);
        }
    }

    public void setLoading(boolean loading, String message) {
        try {
            this.isLoading = loading;
            if (message != null && !message.isEmpty()) {
                this.loadingMessage = message;
            }
            calculateWidths();
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in setLoading of SuggestionStripView", e);
        }
    }

    public void setLoading(boolean loading) {
        setLoading(loading, "Syncing dictionary...");
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setPasteButtonVisible(boolean visible) {
        if (this.showPasteButton != visible) {
            this.showPasteButton = visible;
            calculateWidths();
            invalidate();
        }
    }

    private void calculateWidths() {
        try {
            suggestionWidths.clear();
            totalContentWidth = 0;
            
            float height = getHeight();
            if (height <= 0) height = Variables.topHeight;

            // Calculate Paste Button Width
            if (showPasteButton) {
                float density = Variables.density;
                float visualIconSize = 16 * density;
                textPaint.setTextSize(height * 0.35f);
                float textWidth = textPaint.measureText(pasteText);
                float padding = 12 * density;
                // padding + icon + spacing + text + padding
                pasteButtonWidth = padding + visualIconSize + 6 * density + textWidth + padding;
                totalContentWidth += pasteButtonWidth;
            }

            textPaint.setTextSize(height * 0.4f);
            if (suggestions.isEmpty() && isLoading) {
                float badgePadding = 14 * Variables.density;
                float iconSize = 14 * Variables.density;
                textPaint.setTextSize(height * 0.35f);
                float msgWidth = textPaint.measureText(loadingMessage);
                totalContentWidth += (badgePadding + iconSize + 8 * Variables.density + msgWidth + badgePadding);
                return;
            }

            if (suggestions.isEmpty()) return;

            float padding = 40 * Variables.density;
            for (String s : suggestions) {
                float w = textPaint.measureText(s);
                suggestionWidths.add(w);
                totalContentWidth += (w + padding);
            }
            updateGlassViews();
        } catch (Exception e) {
            LakiLogger.e("Error in calculateWidths of SuggestionStripView", e);
        }
    }

    private void updateGlassViews() {
        try {
            removeAllViews();
        } catch (Exception e) {
            LakiLogger.e("Error in updateGlassViews of SuggestionStripView", e);
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        try {
            super.onLayout(changed, left, top, right, bottom);
            if (changed) {
                calculateWidths();
            }
        } catch (Exception e) {
            LakiLogger.e("Error in onLayout of SuggestionStripView", e);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            super.onDraw(canvas);

            float height = getHeight();
            float density = Variables.density;
            float currentX = 0;
            
            // Centering logic: if total content fits in width, offset starting position
            if (totalContentWidth < getWidth()) {
                currentX = (getWidth() - totalContentWidth) / 2f;
            }

            // 1. Draw Paste Button
            if (showPasteButton) {
                if (KawaiiThemeRenderer.isKawaiiTheme()) {
                    RectF pillRect = new RectF(currentX + 4 * density, 6 * density, currentX + pasteButtonWidth - 4 * density, height - 6 * density);
                    float radius = pillRect.height() / 2f;
                    
                    // 3D Shadow
                    badgeBgPaint.setColor(KawaiiThemeRenderer.COLOR_SHADOW);
                    RectF shadowRect = new RectF(pillRect);
                    shadowRect.offset(0, 2f * density);
                    canvas.drawRoundRect(shadowRect, radius, radius, badgeBgPaint);

                    // Pastel background
                    int pastel = KawaiiThemeRenderer.getPastelColorForLabel("paste");
                    badgeBgPaint.setColor(pastel);
                    canvas.drawRoundRect(pillRect, radius, radius, badgeBgPaint);

                    // Highlight
                    badgeBgPaint.setColor(KawaiiThemeRenderer.COLOR_HIGHLIGHT);
                    RectF hiRect = new RectF(pillRect.left + 4f, pillRect.top + 3f, pillRect.right - 4f, pillRect.top + pillRect.height() * 0.4f);
                    canvas.drawRoundRect(hiRect, radius * 0.7f, radius * 0.7f, badgeBgPaint);

                    textPaint.setColor(KawaiiThemeRenderer.COLOR_CHARCOAL);
                }

                textPaint.setTextSize(height * 0.35f);
                float pasteTextY = height / 2f - ((textPaint.descent() + textPaint.ascent()) / 2);
                float padding = 12 * density;
                float visualIconSize = 16 * density;
                float rectSize = visualIconSize * 2;
                
                // Draw Icon
                float iconCenterX = currentX + padding + visualIconSize / 2f;
                iconDrawRect.set(iconCenterX - rectSize/2f, height/2f - rectSize/2f, 
                                iconCenterX + rectSize/2f, height/2f + rectSize/2f);
                
                Icons.setTint(KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : textColor);
                Icons.draw(canvas, IconType.CLIPBOARD, iconDrawRect);
                Icons.clearTint();
                
                // Draw Text
                float textX = currentX + padding + visualIconSize + 6 * density;
                textPaint.setColor(KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : textColor);
                textPaint.clearShadowLayer();
                canvas.drawText(pasteText, textX, pasteTextY, textPaint);
                
                currentX += pasteButtonWidth;
                
                if (!suggestions.isEmpty() && !KawaiiThemeRenderer.isKawaiiTheme()) {
                    canvas.drawLine(currentX, height * 0.2f, currentX, height * 0.8f, dividerPaint);
                }
            }

            // Draw Loading Indicator if suggestions are empty and isLoading is true
            if (suggestions.isEmpty() && isLoading) {
                textPaint.setTextSize(height * 0.35f);
                float textY = height / 2f - ((textPaint.descent() + textPaint.ascent()) / 2);
                float textWidth = textPaint.measureText(loadingMessage);
                float badgePadding = 14 * density;
                float iconSize = 14 * density;

                loadingBadgeRect.set(currentX + 3 * density, 4 * density, currentX + badgePadding + iconSize + 8 * density + textWidth + badgePadding - 3 * density, height - 4 * density);

                if (KawaiiThemeRenderer.isKawaiiTheme()) {
                    float radius = loadingBadgeRect.height() / 2f;
                    // 3D Shadow
                    badgeBgPaint.setColor(KawaiiThemeRenderer.COLOR_SHADOW);
                    RectF shadowRect = new RectF(loadingBadgeRect);
                    shadowRect.offset(0, 2f * density);
                    canvas.drawRoundRect(shadowRect, radius, radius, badgeBgPaint);

                    // Pastel background
                    badgeBgPaint.setColor(KawaiiThemeRenderer.COLOR_CREAM);
                    canvas.drawRoundRect(loadingBadgeRect, radius, radius, badgeBgPaint);

                    // Highlight
                    badgeBgPaint.setColor(KawaiiThemeRenderer.COLOR_HIGHLIGHT);
                    RectF hiRect = new RectF(loadingBadgeRect.left + 4f, loadingBadgeRect.top + 3f, loadingBadgeRect.right - 4f, loadingBadgeRect.top + loadingBadgeRect.height() * 0.4f);
                    canvas.drawRoundRect(hiRect, radius * 0.7f, radius * 0.7f, badgeBgPaint);

                    textPaint.setColor(KawaiiThemeRenderer.COLOR_CHARCOAL);
                } else {
                    badgeBgPaint.setColor(0x20888888);
                    canvas.drawRoundRect(loadingBadgeRect, 12 * density, 12 * density, badgeBgPaint);
                    textPaint.setColor(textColor);
                }

                // Draw Sync Vector Icon
                float iconCenterX = currentX + badgePadding + iconSize / 2f;
                float iconCenterY = height / 2f;
                float rectSize = iconSize * 1.5f;
                iconDrawRect.set(iconCenterX - rectSize / 2f, iconCenterY - rectSize / 2f, iconCenterX + rectSize / 2f, iconCenterY + rectSize / 2f);

                Icons.setTint(KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : textColor);
                Icons.draw(canvas, IconType.SYNC, iconDrawRect);
                Icons.clearTint();

                textPaint.setColor(KawaiiThemeRenderer.isKawaiiTheme() ? KawaiiThemeRenderer.COLOR_CHARCOAL : textColor);
                textPaint.clearShadowLayer();
                canvas.drawText(loadingMessage, currentX + badgePadding + iconSize + 8 * density, textY, textPaint);
                return;
            }

            // 2. Draw Suggestions
            textPaint.setTextSize(height * 0.4f);
            float textY = height / 2f - ((textPaint.descent() + textPaint.ascent()) / 2);

            if (suggestions.isEmpty()) return;

            float padding = 40 * density;
            for (int i = 0; i < suggestions.size(); i++) {
                String s = suggestions.get(i);
                float wordWidth = suggestionWidths.get(i);

                if (KawaiiThemeRenderer.isKawaiiTheme()) {
                    RectF pillRect = new RectF(currentX + 4 * density, 6 * density, currentX + wordWidth + padding - 4 * density, height - 6 * density);
                    float radius = pillRect.height() / 2f;
                    
                    // 3D Shadow
                    badgeBgPaint.setColor(KawaiiThemeRenderer.COLOR_SHADOW);
                    RectF shadowRect = new RectF(pillRect);
                    shadowRect.offset(0, 2f * density);
                    canvas.drawRoundRect(shadowRect, radius, radius, badgeBgPaint);

                    // Pastel background
                    int pastel = KawaiiThemeRenderer.getPastelColorForLabel(s);
                    badgeBgPaint.setColor(pastel);
                    canvas.drawRoundRect(pillRect, radius, radius, badgeBgPaint);

                    // Highlight
                    badgeBgPaint.setColor(KawaiiThemeRenderer.COLOR_HIGHLIGHT);
                    RectF hiRect = new RectF(pillRect.left + 4f, pillRect.top + 3f, pillRect.right - 4f, pillRect.top + pillRect.height() * 0.4f);
                    canvas.drawRoundRect(hiRect, radius * 0.7f, radius * 0.7f, badgeBgPaint);

                    textPaint.setColor(KawaiiThemeRenderer.COLOR_CHARCOAL);
                } else {
                    textPaint.setColor(textColor);
                }

                textPaint.clearShadowLayer();
                canvas.drawText(s, currentX + padding/2f, textY, textPaint);
                currentX += (wordWidth + padding);

                if (i < suggestions.size() - 1 && !KawaiiThemeRenderer.isKawaiiTheme()) {
                    canvas.drawLine(currentX, height * 0.2f, currentX, height * 0.8f, dividerPaint);
                }
            }

        } catch (Exception e) {
            LakiLogger.e("Error in onDraw of SuggestionStripView", e);
        }
    }

    @Override
    public void computeScroll() {
        try {
            if (scroller.computeScrollOffset()) {
                scrollTo(scroller.getCurrX(), 0);
                postInvalidate();
            }
        } catch (Exception e) {
            LakiLogger.e("Error in computeScroll of SuggestionStripView", e);
        }
    }

    @Override
    public void scrollTo(int x, int y) {
        try {
            int maxScroll = (int) Math.max(0, totalContentWidth - getWidth());
            if (x < 0) x = 0;
            if (x > maxScroll) x = maxScroll;
            super.scrollTo(x, y);
        } catch (Exception e) {
            LakiLogger.e("Error in scrollTo of SuggestionStripView", e);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        try {
            boolean handled = gestureDetector.onTouchEvent(event);
            if (!handled && event.getAction() == MotionEvent.ACTION_UP) {
                performClick();
            }
        } catch (Exception e) {
            LakiLogger.e("Error in onTouchEvent of SuggestionStripView", e);
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}


