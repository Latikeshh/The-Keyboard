package com.laki.keyboard.ui.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.managers.StatsManager;
import com.laki.keyboard.models.Key;
import com.laki.keyboard.models.KeyShow;
import com.laki.keyboard.ui.canvas.BaseCanvasView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.helpers.Safe;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QwertyCanvasKeyboardView extends BaseCanvasView {

    private List<Key> keys = new ArrayList<>();

    private int keyColor;
    private int specialKeyColor;
    private int textColor;
    private int stateLayerColor;
    private boolean isSymbolLayout = false;
    public static final int SHIFT_OFF = 0;
    public static final int SHIFT_ON = 1;
    public static final int SHIFT_CAPS = 2;
    private int shiftState = SHIFT_OFF;
    private boolean isShiftSymbol = false;
    private long lastShiftPressTime = 0;
    private static final long DOUBLE_TAP_TIMEOUT = 300;
    private String highlightKey = "";
    private String highlightKeyLower = "";
    private int highlightColor = Color.YELLOW;

    private String appHighlightKey = "";
    private String appHighlightKeyLower = "";
    private int appHighlightColor = Color.TRANSPARENT;

    private String spacebarText = "SpaceBar";
    private boolean isPreviewMode = false;
    private boolean showBorders = true;

    private Key currentPressedKey = null;
    private KeyShow keyShow;
    private RectF tempRect = new RectF();

    private boolean isLongPressed = false;
    private String selectedPopupValue = null;
    private static final long LONG_PRESS_TIMEOUT = 400;

    private Handler handler = new Handler(Looper.getMainLooper());

    // Optimization fields
    private Bitmap keyboardCache;
    private Canvas cacheCanvas;
    private boolean isCacheDirty = true;

    // RGB Mode Fields
    private boolean isRgbMode = false;
    private boolean isLiquidGlassMode = false;
    private Paint rgbBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);


    // Spacebar Gesture Fields
    private float spacebarTouchStartX;
    private boolean isSpacebarDragging = false;
    private static final float CURSOR_SWIPE_THRESHOLD = 30f; // pixels for one character move

    private Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                if (currentPressedKey != null && currentPressedKey.type == Key.Type.CHARACTER && !isSymbolLayout) {
                    isLongPressed = true;
                    List<String> options = getKeyOptions(currentPressedKey);
                    if (options != null && !options.isEmpty()) {
                        showKeyPopup(currentPressedKey, options);
                    } else {
                        showKeyPopup(currentPressedKey);
                    }
                    invalidate();
                }
            } catch (Exception e) {
                LakiLogger.e("Error in longPressRunnable", e);
            }
        }
    };

    private Runnable backspaceRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                if (listener != null) {
                    Key backspaceKey = findKeyByType(Key.Type.BACKSPACE);
                    if (backspaceKey != null) {
                        listener.onKey(backspaceKey);
                        handler.postDelayed(this, 100);
                    }
                }
            } catch (Exception e) {
                LakiLogger.e("Error in backspaceRunnable", e);
            }
        }
    };

    public interface OnKeyEventListener {
        void onKey(Key key);
        void onCursorMove(int direction); // -1 for left, 1 for right
        void onBackspaceLongPress();
    }

    private OnKeyEventListener listener;

    public QwertyCanvasKeyboardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            Method.init(getContext());
            rgbBorderPaint.setStyle(Paint.Style.STROKE);
            rgbBorderPaint.setStrokeWidth(Method.dpToPx(context, 1.5f));
            updateColors();
        } catch (Exception e) {
            LakiLogger.e("Error in QwertyCanvasKeyboardView constructor", e);
        }
    }

    public void setKeyShow(KeyShow keyShow) {
        this.keyShow = keyShow;
    }

    public void setPreviewMode(boolean preview) {
        this.isPreviewMode = preview;
        if (preview) {
            isRgbMode = false;
            com.laki.keyboard.managers.RgbEffectManager.getInstance().setEnabled(false);
        }
    }

    public boolean isPreviewMode() {
        return isPreviewMode;
    }

    public void setShowBorders(boolean show) {
        this.showBorders = show;
        invalidateCache();
    }

    public void setPreviewColors(String bg, String key, String text) {
        try {
            this.isLiquidGlassMode = "liquid_glass".equalsIgnoreCase(key) || "glass".equalsIgnoreCase(key) || "#glass".equalsIgnoreCase(key) || "#glass".equalsIgnoreCase(bg) || "liquid_glass".equalsIgnoreCase(bg);
            this.isRgbMode = "rgb".equalsIgnoreCase(key) || "rgb".equalsIgnoreCase(bg);

            this.keyColor = Safe.run(() -> {
                if (isLiquidGlassMode || isRgbMode) {
                    return Color.DKGRAY;
                }
                return Color.parseColor(key);
            }, Color.GRAY);

            this.textColor = Safe.run(() -> Color.parseColor(text), Color.WHITE);
            this.specialKeyColor = Method.adjustColor(keyColor, 0.8f, 1.2f);
            this.stateLayerColor = getStateLayerColor(keyColor);
            layoutKeys(getWidth(), getHeight());
            invalidateCache();
        } catch (Exception e) {
            LakiLogger.e("Error in setPreviewColors", e);
        }
    }

    public void resetLayout() {
        try {
            isSymbolLayout = false;
            isShiftSymbol = false;
            shiftState = SHIFT_OFF;
            layoutKeys(getWidth(), getHeight());
            invalidateCache();
        } catch (Exception e) {
            LakiLogger.e("Error in resetLayout", e);
        }
    }

    public void setShiftState(int state) {
        this.shiftState = state;
        layoutKeys(getWidth(), getHeight());
        invalidateCache();
    }

    public int getShiftState() {
        return shiftState;
    }

    @Override
    public void updateColors() {
        updateColors(null);
    }

    public void updateColors(AppThemeManager.ThemeColors appTheme) {
        try {
            OverallShared prefs = OverallShared.getInstance(getContext());
            
            String rawKeyClr = Method.getKeyClr();
            String rawBgClr = Method.getBgClr();
            isRgbMode = "rgb".equalsIgnoreCase(rawKeyClr) || "#rgb".equalsIgnoreCase(rawKeyClr) 
                        || prefs.getBoolean("rgb_glow_enabled", false);
            isLiquidGlassMode = "liquid_glass".equalsIgnoreCase(rawKeyClr) || "glass".equalsIgnoreCase(rawKeyClr) || "#glass".equalsIgnoreCase(rawKeyClr)
                    || "liquid_glass".equalsIgnoreCase(rawBgClr) || "glass".equalsIgnoreCase(rawBgClr) || "#glass".equalsIgnoreCase(rawBgClr);
            
            if (isPreviewMode) {
                // Keep minimal update for preview if needed, but return early for most prefs
            }

            
            keyColor = getPrimaryColor();
            textColor = getTextColor();
            showBorders = showKeyBorders();
            spacebarText = prefs.getString("s_text", "SpaceBar");

            highlightKey = prefs.getString("h_key", "");
            highlightKeyLower = highlightKey.toLowerCase();
            highlightColor = prefs.getInt("h_color", Color.YELLOW);

            if (Method.isAppThemeEnabled() && appTheme != null) {
                appHighlightKey = appTheme.highlightKey;
                appHighlightKeyLower = appHighlightKey.toLowerCase();
                appHighlightColor = appTheme.highlightColor;
            } else {
                appHighlightKey = "";
                appHighlightKeyLower = "";
                appHighlightColor = Color.TRANSPARENT;
            }
            
            specialKeyColor = getSecondaryColor();
            stateLayerColor = getStateLayerColor(keyColor);
            
            layoutKeys(getWidth(), getHeight());
            invalidateCache();
            
            if (isRgbMode) {
                com.laki.keyboard.managers.RgbEffectManager.getInstance().setEnabled(true);
                com.laki.keyboard.managers.RgbEffectManager.getInstance().setListener(this::invalidate);
            } else {
                com.laki.keyboard.managers.RgbEffectManager.getInstance().setEnabled(false);
            }
        } catch (Exception e) {
            LakiLogger.e("Error in updateColors of QwertyCanvasKeyboardView", e);
        }
    }

    public void setHighlight(String key, int color) {
        this.highlightKey = key;
        this.highlightKeyLower = key != null ? key.toLowerCase() : "";
        this.highlightColor = color;
        invalidateCache();
    }

    public void setSpacebarText(String text) {
        this.spacebarText = text;
        layoutKeys(getWidth(), getHeight());
        invalidateCache();
    }

    public void setOnKeyEventListener(OnKeyEventListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        try {
            super.onSizeChanged(w, h, oldw, oldh);
            layoutKeys(w, h);
            invalidateCache();
        } catch (Exception e) {
            LakiLogger.e("Error in onSizeChanged of QwertyCanvasKeyboardView", e);
        }
    }

    private void invalidateCache() {
        isCacheDirty = true;
        invalidate();
    }

    private void layoutKeys(int width, int height) {
        try {
            if (width <= 0 || height <= 0) return;
            keys.clear();
            float rowHeight = height / 5f;
            float keyWidth = width / 10f;

            for (int i = 0; i < 10; i++) {
                addKeyById(i, i * keyWidth, 0, keyWidth, rowHeight);
            }

            for (int i = 10; i < 20; i++) {
                addKeyById(i, (i - 10) * keyWidth, rowHeight, keyWidth, rowHeight);
            }

            float row2Offset = keyWidth / 2f;
            for (int i = 20; i < 29; i++) {
                addKeyById(i, row2Offset + (i - 20) * keyWidth, rowHeight * 2, keyWidth, rowHeight);
            }

            float shiftWidth = keyWidth * 1.3f;
            IconType shiftIcon = IconType.SHIFT;
            if (shiftState == SHIFT_CAPS) shiftIcon = IconType.SHIFTLOCK;
            addKey("SHIFT", -1, Key.Type.SHIFT, 0, rowHeight * 3, shiftWidth, rowHeight, shiftIcon);

            float row3KeyWidth = (width - 2 * shiftWidth) / 7f;
            for (int i = 29; i < 36; i++) {
                addKeyById(i, shiftWidth + (i - 29) * row3KeyWidth, rowHeight * 3, row3KeyWidth, rowHeight);
            }
            addKey("DEL", -5, Key.Type.BACKSPACE, width - shiftWidth, rowHeight * 3, shiftWidth, rowHeight, IconType.BACKSPACE);

            float symToggleWidth = keyWidth * 1.5f;
            float emojiWidth = keyWidth * 1.2f;
            float enterWidth = keyWidth * 1.8f;
            float dotWidth = keyWidth;
            float commaWidth = keyWidth;
            float spaceWidth = width - symToggleWidth - emojiWidth - enterWidth - dotWidth - commaWidth;

            addKey(isSymbolLayout ? "ABC" : "?123", -2, Key.Type.SYMBOL, 0, rowHeight * 4, symToggleWidth, rowHeight, isSymbolLayout ? IconType.ABC : IconType.SYMBOL);
            addKey("EMOJI", -3, Key.Type.EMOJI, symToggleWidth, rowHeight * 4, emojiWidth, rowHeight, IconType.EMOJI);
            addKeyById(36, symToggleWidth + emojiWidth, rowHeight * 4, commaWidth, rowHeight); 
            addKey(spacebarText, 32, Key.Type.SPACE, symToggleWidth + emojiWidth + commaWidth, rowHeight * 4, spaceWidth, rowHeight, null);
            addKeyById(37, width - enterWidth - dotWidth, rowHeight * 4, dotWidth, rowHeight); 
            addKey("ENTER", 10, Key.Type.ENTER, width - enterWidth, rowHeight * 4, enterWidth, rowHeight, IconType.ENTER);

            updateGlassKeyViews();
        } catch (Exception e) {
            LakiLogger.e("Error in layoutKeys of QwertyCanvasKeyboardView", e);
        }
    }

    private void updateGlassKeyViews() {
        try {
            removeAllViews();
            if (isLiquidGlassMode) {
                com.example.liquidglass.LightSourceController.INSTANCE.register(this);
            }
        } catch (Exception e) {
            LakiLogger.e("Error in updateGlassKeyViews", e);
        }
    }

    private void addKeyById(int index, float x, float y, float w, float h) {
        try {
            String label;
            if (isSymbolLayout) {
                label = isShiftSymbol ? Variables.shiftSymbols[index] : Variables.symbols[index];
            } else {
                label = shiftState != SHIFT_OFF ? Variables.letters[index].toUpperCase() : Variables.letters[index];
            }
            Key k = new Key(label, label.charAt(0), Key.Type.CHARACTER);
            k.id = Variables.keyIds[index];
            k.bounds.set(x, y, x + w, y + h);
            keys.add(k);
        } catch (Exception e) {
            LakiLogger.e("Error in addKeyById of QwertyCanvasKeyboardView", e);
        }
    }

    private void addKey(String l, int c, Key.Type t, float x, float y, float w, float h, IconType icon) {
        try {
            Key k = new Key(l, c, t, icon);
            k.bounds.set(x, y, x + w, y + h);
            keys.add(k);
        } catch (Exception e) {
            LakiLogger.e("Error in addKey of QwertyCanvasKeyboardView", e);
        }
    }

    private void rebuildCache() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (keyboardCache == null || keyboardCache.getWidth() != w || keyboardCache.getHeight() != h) {
            if (keyboardCache != null) keyboardCache.recycle();
            keyboardCache = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            cacheCanvas = new Canvas(keyboardCache);
        }

        cacheCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
        for (Key key : keys) {
            boolean wasPressed = key.isPressed;
            key.isPressed = false;
            drawKey(cacheCanvas, key);
            key.isPressed = wasPressed;
        }
        isCacheDirty = false;
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        try {
            if (isLiquidGlassMode) {
                RectF bounds = new RectF(0, 0, getWidth(), getHeight());
                com.laki.keyboard.ui.glass.LiquidGlassUtils.drawLiquidGlassCard(getContext(), canvas, bounds, 12f);
                for (Key key : keys) {
                    drawKey(canvas, key);
                }
            } else if (isRgbMode) {
                // Dynamic live rendering for RGB animations
                for (Key key : keys) {
                    drawKey(canvas, key);
                }
            } else {
                if (isCacheDirty || keyboardCache == null) {
                    rebuildCache();
                }

                if (keyboardCache != null) {
                    canvas.drawBitmap(keyboardCache, 0, 0, null);
                }

                if (currentPressedKey != null && currentPressedKey.isPressed) {
                    drawKey(canvas, currentPressedKey);
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error in onSafeDraw of QwertyCanvasKeyboardView", e);
        }
    }


    private void drawKey(Canvas canvas, Key key) {
        if (key == null) return;
        try {
            boolean isActiveShift = (key.type == Key.Type.SHIFT && shiftState != SHIFT_OFF && !isSymbolLayout);
            int activeShiftThemeColor = Variables.COLOR_ACCENT;
            if (!isPreviewMode && Method.isAppThemeEnabled() && appHighlightColor != Color.TRANSPARENT) {
                activeShiftThemeColor = appHighlightColor;
            }

            int kColor = Color.TRANSPARENT;
            int tColor;
            int gColor = Color.TRANSPARENT; // Glow color

            String labelLower = (key.type == Key.Type.CHARACTER && key.label != null) ? key.label.toLowerCase() : "";

            boolean isCustomHighlighted = (isPreviewMode || Method.isCustomHighlightEnabled()) && !isSymbolLayout && key.type == Key.Type.CHARACTER && !highlightKeyLower.isEmpty() && highlightKeyLower.equals(labelLower);
            boolean isAppHighlighted = !isPreviewMode && Method.isAppThemeEnabled() && !isSymbolLayout && key.type == Key.Type.CHARACTER && appHighlightKeyLower.equals(labelLower);

            int baseKColor = isSpecialKey(key) ? specialKeyColor : keyColor;

            // 1. Initialize kColor for all paths
            if (isAppHighlighted) {
                kColor = appHighlightColor;
            } else if (isCustomHighlighted) {
                kColor = highlightColor;
            } else if (isSpecialKey(key)) {
                kColor = specialKeyColor;
            } else {
                kColor = keyColor;
            }

            // 2. Drawing logic
            if (isLiquidGlassMode) {
                if (key.isPressed) {
                    canvas.save();
                    canvas.scale(0.95f, 0.95f, key.bounds.centerX(), key.bounds.centerY());
                }
                com.laki.keyboard.ui.glass.LiquidGlassUtils.drawLiquidGlassKey(
                    getContext(), canvas, key.bounds, 16f, key.isPressed, isSpecialKey(key)
                );
                tColor = com.laki.keyboard.ui.glass.LiquidGlassUtils.COLOR_GLASS_TEXT;
                gColor = com.laki.keyboard.ui.glass.LiquidGlassUtils.COLOR_GLASS_GLOW;
            } else if (isRgbMode) {
                if (key.isPressed) {
                    drawRoundedKey(canvas, key.bounds, kColor, true, stateLayerColor, showBorders);
                    tColor = Color.WHITE;
                } else {
                    int rgbColor = com.laki.keyboard.managers.RgbEffectManager.getInstance().getColorForKey(key.bounds);
                    drawRgbKey(canvas, key, rgbColor);
                    tColor = rgbColor;
                    gColor = rgbColor; // Neon glow effect
                }
            } else {
                drawRoundedKey(canvas, key.bounds, kColor, key.isPressed, stateLayerColor, showBorders);
                if (showBorders) {
                    tColor = (isActiveShift) ? activeShiftThemeColor : Method.getContrastColor(kColor);
                } else {
                    tColor = (isActiveShift) ? activeShiftThemeColor : textColor;
                }
            }

            // 3. Draw Content
            if (key.hasIcon()) {
                int iconTint = tColor;
                // Fix shift icon tint: force theme color for visibility when shift is active
                if (!isRgbMode && !isLiquidGlassMode && isActiveShift) {
                    iconTint = activeShiftThemeColor;
                }
                drawKeyIcon(canvas, key.bounds, key.icon, iconTint, gColor);
            } else if (key.label != null) {
                float factor = key.label.length() > 2 ? 0.35f : 0.45f;
                // Bold and Neon for Spacebar
                boolean isBold = (key.type == Key.Type.SPACE);
                drawKeyText(canvas, key.bounds, key.label, tColor, factor, isBold, gColor);
            }

            if (isLiquidGlassMode && key.isPressed) {
                canvas.restore();
            }
        } catch (Exception e) {
            LakiLogger.e("Error in drawKey of QwertyCanvasKeyboardView", e);
        }
    }


    private void drawRgbKey(Canvas canvas, Key key, int color) {
        RectF rect = new RectF(key.bounds);
        rect.inset(keyMarginHorizontal, keyMarginVertical);
        
        // Dark semi-transparent background for the key
        keyPaint.setColor(0xCC121212);
        canvas.drawRoundRect(rect, keyCornerRadius, keyCornerRadius, keyPaint);
        
        // Neon Glow Border
        rgbBorderPaint.setColor(color);
        rgbBorderPaint.setShadowLayer(Method.dpToPx(getContext(), 6), 0, 0, color);
        canvas.drawRoundRect(rect, keyCornerRadius, keyCornerRadius, rgbBorderPaint);
        rgbBorderPaint.clearShadowLayer();

        if (key.isPressed) {
            statePaint.setColor(0x40FFFFFF);
            canvas.drawRoundRect(rect, keyCornerRadius, keyCornerRadius, statePaint);
        }
    }

    private boolean isSpecialKey(Key key) {
        return key.type != Key.Type.CHARACTER && key.type != Key.Type.SPACE;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        try {
            if (isPreviewMode) {
                // Special handling for selection preview activities to respond quickly on tap
                handlePreviewTouch(event);
            }

            float x = event.getX();
            float y = event.getY();

            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    for (Key k : keys) k.isPressed = false;
                    currentPressedKey = null;
                    isLongPressed = false;
                    selectedPopupValue = null;
                    isSpacebarDragging = false;
                    for (Key key : keys) {
                        if (key.bounds.contains(x, y)) {
                            key.isPressed = true;
                            currentPressedKey = key;

                            if (key.type == Key.Type.SPACE) {
                                spacebarTouchStartX = x;
                            } else {
                                showKeyPopup(key);
                            }

                            if (key.type == Key.Type.BACKSPACE) {
                                handleKeyPress(key);
                                handler.postDelayed(backspaceRunnable, 500);
                            } else if (key.type == Key.Type.CHARACTER) {
                                handler.postDelayed(longPressRunnable, LONG_PRESS_TIMEOUT);
                            }
                            break;
                        }
                    }
                    invalidate();
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (isLongPressed) {
                        if (keyShow != null) {
                            selectedPopupValue = keyShow.updateSelection(x, y, this);
                        }
                    } else if (currentPressedKey != null && currentPressedKey.type == Key.Type.SPACE) {
                        float deltaX = x - spacebarTouchStartX;
                        float threshold = CURSOR_SWIPE_THRESHOLD * Variables.density;
                        if (Math.abs(deltaX) > threshold) {
                            isSpacebarDragging = true;
                            if (listener != null) {
                                int direction = deltaX > 0 ? 1 : -1;
                                listener.onCursorMove(direction);
                                spacebarTouchStartX = x; // Reset to allow continuous movement
                            }
                        }
                    } else {
                        Key foundKey = null;
                        for (Key key : keys) {
                            if (key.bounds.contains(x, y)) {
                                foundKey = key;
                                break;
                            }
                        }
                        if (foundKey == null && currentPressedKey != null) {
                            float slop = 12f * Variables.density;
                            RectF slopBounds = new RectF(currentPressedKey.bounds);
                            slopBounds.inset(-slop, -slop);
                            if (slopBounds.contains(x, y)) {
                                foundKey = currentPressedKey;
                            }
                        }

                        if (foundKey != currentPressedKey) {
                            handler.removeCallbacks(longPressRunnable);
                            if (currentPressedKey != null) {
                                currentPressedKey.isPressed = false;
                                if (currentPressedKey.type == Key.Type.BACKSPACE) {
                                    handler.removeCallbacks(backspaceRunnable);
                                }
                            }
                            currentPressedKey = foundKey;
                            if (currentPressedKey != null) {
                                currentPressedKey.isPressed = true;
                                if (currentPressedKey.type != Key.Type.SPACE) {
                                    showKeyPopup(currentPressedKey);
                                }
                                if (currentPressedKey.type == Key.Type.CHARACTER) {
                                    handler.postDelayed(longPressRunnable, LONG_PRESS_TIMEOUT);
                                }
                            } else {
                                if (keyShow != null) keyShow.hide();
                            }
                            invalidate();
                        }
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(backspaceRunnable);
                    handler.removeCallbacks(longPressRunnable);
                    if (keyShow != null) keyShow.hide();
                    
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        if (isLongPressed && selectedPopupValue != null) {
                            handleKeyInput(selectedPopupValue);
                        } else if (currentPressedKey != null) {
                            if (currentPressedKey.type == Key.Type.SPACE) {
                                if (!isSpacebarDragging) {
                                    handleKeyPress(currentPressedKey);
                                }
                            } else if (currentPressedKey.type != Key.Type.BACKSPACE) {
                                if (!isPreviewMode) { // Don't trigger twice in preview if handled on down
                                    handleKeyPress(currentPressedKey);
                                }
                                if (shiftState == SHIFT_ON && currentPressedKey.type == Key.Type.CHARACTER && !isSymbolLayout) {
                                    shiftState = SHIFT_OFF;
                                    layoutKeys(getWidth(), getHeight());
                                    invalidateCache();
                                }
                            }
                        }
                        performClick();
                    }

                    for (Key k : keys) k.isPressed = false;
                    currentPressedKey = null;
                    isLongPressed = false;
                    isSpacebarDragging = false;
                    invalidate();
                    break;
            }
        } catch (Exception e) {
            LakiLogger.e("Error in onTouchEvent of QwertyCanvasKeyboardView", e);
        }
        return true;
    }

    private void handlePreviewTouch(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            float y = event.getY();
            for (Key key : keys) {
                if (key.bounds.contains(x, y)) {
                    if (key.type != Key.Type.BACKSPACE) {
                        handleKeyPress(key);
                    }
                    break;
                }
            }
        }
    }

    private void showKeyPopup(Key key) {
        showKeyPopup(key, null);
    }

    private void showKeyPopup(Key key, List<String> options) {
        try {
            if (keyShow == null || key == null) return;
            
            float offsetX = 0;
            float offsetY = Variables.topHeight;
            
            tempRect.set(key.bounds);
            tempRect.offset(offsetX, offsetY);
            
            int popupBg = isSpecialKey(key) ? specialKeyColor : keyColor;
            int popupText = Method.getContrastColor(popupBg);
            
            if (options != null) {
                keyShow.showKeyWithOptions(key, this, tempRect, popupBg, popupText, options);
            } else {
                keyShow.showKey(key, this, tempRect, popupBg, popupText);
            }
        } catch (Exception e) {
            LakiLogger.e("Error in showKeyPopup of QwertyCanvasKeyboardView", e);
        }
    }

    private void handleKeyPress(Key key) {
        try {
            if (key.type == Key.Type.SYMBOL) {
                isSymbolLayout = !isSymbolLayout;
                isShiftSymbol = false;
                layoutKeys(getWidth(), getHeight());
                invalidateCache();
            } else if (key.type == Key.Type.SHIFT) {
                handleShiftPress();
                layoutKeys(getWidth(), getHeight());
                invalidateCache();
            } else if (key.type == Key.Type.SPACE && listener != null) {
                Key spaceKey = new Key(" ", 32, Key.Type.SPACE);
                listener.onKey(spaceKey);
            } else if (listener != null) {
                listener.onKey(key);
            }
        } catch (Exception e) {
            LakiLogger.e("Error in handleKeyPress of QwertyCanvasKeyboardView", e);
        }
    }

    private void handleKeyInput(String text) {
        try {
            if (listener != null && text != null && !text.isEmpty()) {
                listener.onKey(new Key(text, text.charAt(0), Key.Type.CHARACTER));
            }
        } catch (Exception e) {
            LakiLogger.e("Error in handleKeyInput of QwertyCanvasKeyboardView", e);
        }
    }

    private void handleShiftPress() {
        try {
            if (isSymbolLayout) {
                isShiftSymbol = !isShiftSymbol;
                return;
            }

            long now = System.currentTimeMillis();
            if (now - lastShiftPressTime < DOUBLE_TAP_TIMEOUT) {
                shiftState = SHIFT_CAPS;
                lastShiftPressTime = 0; 
            } else {
                if (shiftState == SHIFT_CAPS) {
                    shiftState = SHIFT_OFF;
                } else if (shiftState == SHIFT_ON) {
                    shiftState = SHIFT_OFF;
                } else {
                    shiftState = SHIFT_ON;
                }
                lastShiftPressTime = now;
            }
        } catch (Exception e) {
            LakiLogger.e("Error in handleShiftPress of QwertyCanvasKeyboardView", e);
        }
    }

    private List<String> getKeyOptions(Key key) {
        try {
            if (key == null || key.label == null) return null;
            
            String baseChar = key.label.toLowerCase();
            boolean isUpper = !baseChar.equals(key.label);
            
            if (Variables.variants.containsKey(baseChar)) {
                String[] v = Variables.variants.get(baseChar);
                if (v != null) {
                    if (isUpper) {
                        List<String> upperVariants = new ArrayList<>();
                        for (String s : v) {
                            upperVariants.add(s.toUpperCase());
                        }
                        return upperVariants;
                    } else {
                        return Arrays.asList(v);
                    }
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error in getKeyOptions of QwertyCanvasKeyboardView", e);
        }
        return null;
    }

    private Key findKeyByType(Key.Type type) {
        try {
            for (Key key : keys) {
                if (key.type == type) return key;
            }
        } catch (Exception e) {
            LakiLogger.e("Error in findKeyByType of QwertyCanvasKeyboardView", e);
        }
        return null;
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        try {
            if (visibility != VISIBLE) {
                com.laki.keyboard.managers.RgbEffectManager.getInstance().setEnabled(false);
            } else if (isRgbMode && !isPreviewMode) {
                com.laki.keyboard.managers.RgbEffectManager.getInstance().setEnabled(true);
                com.laki.keyboard.managers.RgbEffectManager.getInstance().setListener(this::invalidate);
            }
        } catch (Exception e) {
            LakiLogger.e("Error in onVisibilityChanged", e);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        try {
            com.example.liquidglass.LightSourceController.INSTANCE.register(this);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        try {
            com.example.liquidglass.LightSourceController.INSTANCE.unregister(this);
            com.laki.keyboard.managers.RgbEffectManager.getInstance().setEnabled(false);
            if (keyboardCache != null) {
                keyboardCache.recycle();
                keyboardCache = null;
            }
            handler.removeCallbacksAndMessages(null);
        } catch (Exception e) {
            LakiLogger.e("Error in onDetachedFromWindow", e);
        }
    }


    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
