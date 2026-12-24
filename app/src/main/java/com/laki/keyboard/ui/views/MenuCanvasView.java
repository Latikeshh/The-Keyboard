package com.laki.keyboard.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Vibrator;
import android.util.AttributeSet;
import android.view.MotionEvent;

import com.laki.keyboard.models.MenuItem;
import com.laki.keyboard.ui.canvas.BaseCanvasView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MenuCanvasView extends BaseCanvasView {

    private int textColor, bgColor, cardColor, stateLayerColor;
    private final List<MenuItem> menuItems = new ArrayList<>();
    private final RectF iconDrawRect = new RectF();

    private MenuItem pressedItem = null;
    private final Vibrator vibrator;

    // Hardcoded menu icons
    private final List<IconType> menuIcons = Arrays.asList(
            IconType.PALETTE, IconType.GAMEICON, IconType.SHARE, IconType.EMOJI, IconType.HELP, IconType.INFO
    );

    public interface OnMenuEventListener {
        void onMenuItemClick(String action);
    }

    private OnMenuEventListener listener;

    public MenuCanvasView(Context context) {
        this(context, null);
    }

    public MenuCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        init();
    }

    private void init() {
        updateColors();
        initMenu();
    }

    public void setOnMenuEventListener(OnMenuEventListener listener) {
        this.listener = listener;
    }

    public void initMenu() {
        try {
            menuItems.clear();
            for (IconType icon : menuIcons) {
                menuItems.add(createMenuItemForIcon(icon));
            }
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in initMenu of MenuCanvasView", e);
        }
    }

    private MenuItem createMenuItemForIcon(IconType icon) {
        switch (icon) {
            case PALETTE: return new MenuItem("Theme", icon, "theme");
            case GAMEICON: return new MenuItem("Games", icon, "games");
            case SHARE: return new MenuItem("Share", icon, "share");
            case EMOJI: return new MenuItem("Emoji", icon, "emoji");
            case HELP: return new MenuItem("Help", icon, "help");
            case INFO: return new MenuItem("About", icon, "about");
            case SETTING: return new MenuItem("Settings", icon, "settings");
            case RESIZER: return new MenuItem("Resize", icon, "resize");
            case CURSOR: return new MenuItem("Text Edit", icon, "text_edit");
            case CLIPBOARD: return new MenuItem("Clipboard", icon, "clipboard");
            case LANGUAGE: return new MenuItem("Languages", icon, "languages");
            default: return new MenuItem("Shortcut", icon, "settings");
        }
    }

    @Override
    public void updateColors() {
        try {
            textColor = getTextColor();
            bgColor = getBackgroundColor();
            if (Method.isDark(bgColor)) {
                cardColor = Method.adjustColor(bgColor, 1.4f, 1.4f);
            } else {
                cardColor = Method.adjustColor(bgColor, 0.9f, 0.9f);
            }
            stateLayerColor = getStateLayerColor(cardColor);
            updateGlassMenuViews();
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in updateColors of MenuCanvasView", e);
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed) {
            updateGlassMenuViews();
        }
    }

    private void updateGlassMenuViews() {
        try {
            removeAllViews();
        } catch (Exception e) {
            LakiLogger.e("Error in updateGlassMenuViews of MenuCanvasView", e);
        }
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        boolean isGlass = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getKeyClr());
        if (!isGlass) {
            canvas.drawColor(bgColor);
        }

        int columns = 4;
        float paddingSide = dp(14);
        float paddingTop = dp(24); 
        float spacingX = dp(10);
        float spacingY = dp(16);
        
        float itemWidth = (getWidth() - (paddingSide * 2) - (spacingX * (columns - 1))) / columns;
        float cardHeight = itemWidth * 0.7f;

        for (int i = 0; i < menuItems.size(); i++) {
            MenuItem item = menuItems.get(i);

            int row = i / columns;
            int col = i % columns;
            float left = paddingSide + col * (itemWidth + spacingX);
            float top = paddingTop + row * ((cardHeight + dp(18)) + spacingY);
            
            item.cardBounds.set(left, top, left + itemWidth, top + cardHeight);
            drawMenuItem(canvas, item, isGlass);
        }
    }

    private void drawMenuItem(Canvas canvas, MenuItem item, boolean isGlass) {
        if (isGlass) {
            com.laki.keyboard.ui.glass.LiquidGlassUtils.drawLiquidGlassKey(getContext(), canvas, item.cardBounds, 12f, item.isPressed, true);
        } else {
            keyPaint.setColor(cardColor);
            float cornerRadius = dp(12);
            canvas.drawRoundRect(item.cardBounds, cornerRadius, cornerRadius, keyPaint);

            if (item.isPressed) {
                statePaint.setColor(stateLayerColor);
                canvas.drawRoundRect(item.cardBounds, cornerRadius, cornerRadius, statePaint);
            }
        }

        float iconSize = dp(38);
        float centerX = item.cardBounds.centerX();
        float centerY = item.cardBounds.centerY();
        
        iconDrawRect.set(centerX - iconSize / 2, centerY - iconSize / 2, 
                        centerX + iconSize / 2, centerY + iconSize / 2);
        
        int itemColor = isGlass ? Color.WHITE : textColor;
        Icons.setTint(itemColor);
        Icons.draw(canvas, item.icon, iconDrawRect);
        Icons.clearTint();

        textPaint.setColor(itemColor);
        textPaint.setTextSize(dp(11.5f));
        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        if (isGlass) com.laki.keyboard.ui.glass.LiquidGlassUtils.applyLegibilityShadow(getContext(), textPaint);
        drawTextCentered(canvas, item.title, centerX, item.cardBounds.bottom + dp(10), textPaint);
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                for (MenuItem item : menuItems) {
                    if (item.cardBounds.contains(x, y)) {
                        pressedItem = item;
                        item.isPressed = true;
                        invalidate();
                        return true;
                    }
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (pressedItem != null) {
                    boolean isInside = pressedItem.cardBounds.contains(x, y);
                    if (pressedItem.isPressed != isInside) {
                        pressedItem.isPressed = isInside;
                        invalidate();
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                if (pressedItem != null) {
                    if (pressedItem.cardBounds.contains(x, y)) {
                        if (listener != null) listener.onMenuItemClick(pressedItem.action);
                    }
                    pressedItem.isPressed = false;
                    pressedItem = null;
                }
                invalidate();
                performClick();
                break;
            case MotionEvent.ACTION_CANCEL:
                if (pressedItem != null) pressedItem.isPressed = false;
                pressedItem = null;
                invalidate();
                break;
        }
        return true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        try {
            com.laki.keyboard.ui.glass.qwea0.LightSourceController.INSTANCE.register(this);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        try {
            com.laki.keyboard.ui.glass.qwea0.LightSourceController.INSTANCE.unregister(this);
        } catch (Exception ignored) {}
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    public void handleToolbarDrop(IconType icon) {
        // Feature disabled
    }
}


