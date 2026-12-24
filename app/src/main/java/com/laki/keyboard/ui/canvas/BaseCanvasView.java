package com.laki.keyboard.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.widget.FrameLayout;

import com.laki.keyboard.managers.ThemeManager;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

/**
 * Enhanced Base class for all Laki Keyboard Canvas-based views.
 * Leverages PaintUtils for centralized, high-performance drawing.
 */
public abstract class BaseCanvasView extends FrameLayout {

    protected Paint keyPaint;
    protected Paint textPaint;
    protected Paint iconPaint;
    protected Paint statePaint;

    protected float keyCornerRadius = 15f;
    protected float keyMarginHorizontal = 8f;
    protected float keyMarginVertical = 8f;
    protected float density;

    public BaseCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        try {
            initBase();
        } catch (Exception e) {
            LakiLogger.e("Error in BaseCanvasView constructor", e);
        }
    }

    private void initBase() {
        setWillNotDraw(false);
        keyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        statePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        
        PaintUtils.setupFillPaint(iconPaint, Color.WHITE);
        PaintUtils.setupFillPaint(statePaint, Color.TRANSPARENT);
        
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        updateMargins();
    }

    public void updateMargins() {
        boolean isLandscape = isLandscape();
        keyCornerRadius = 5 * density;
        keyMarginHorizontal = (isLandscape ? 2 : 3) * density;
        keyMarginVertical = (isLandscape ? 3 : 4) * density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            super.onDraw(canvas);
            onSafeDraw(canvas);
        } catch (Exception e) {
            logE("Error in onDraw", e);
        }
    }

    protected abstract void onSafeDraw(Canvas canvas);
    public abstract void updateColors();

    protected int getPrimaryColor() { 
        String clr = Method.getKeyClr();
        if ("liquid_glass".equalsIgnoreCase(clr) || "glass".equalsIgnoreCase(clr) || "#glass".equalsIgnoreCase(clr)) {
            return Color.WHITE;
        }
        if (clr.contains(",")) clr = clr.split(",")[0];
        try {
            return Color.parseColor(clr.trim());
        } catch (Exception e) {
            return Color.GRAY;
        }
    }

    protected int getTextColor() { return Method.textclr(); }

    protected int getBackgroundColor() { 
        String clr = Method.getBgClr();
        if ("liquid_glass".equalsIgnoreCase(clr) || "glass".equalsIgnoreCase(clr) || "#glass".equalsIgnoreCase(clr)) {
            return 0xFF161C26;
        }
        if (clr.contains(",")) clr = clr.split(",")[0];
        try {
            return Color.parseColor(clr.trim());
        } catch (Exception e) {
            return Color.BLACK;
        }
    }

    protected boolean showKeyBorders() { return Method.showKeyBorders(); }
    protected boolean isLandscape() { return Method.isLandscape(getContext()); }
    protected int getKeyboardHeight() { return Method.getKbdHeight(getContext()); }
    
    protected int getSecondaryColor() {
        return Method.adjustColor(getPrimaryColor(), 0.8f, 1.2f);
    }

    protected boolean isDarkTheme() {
        return ThemeManager.isDarkTheme(getContext());
    }

    protected int getStateLayerColor(int baseColor) {
        try {
            if (Color.luminance(baseColor) > 0.5) {
                return Color.argb(31, 0, 0, 0);
            } else {
                return Color.argb(31, 255, 255, 255);
            }
        } catch (Exception e) {
            return Color.TRANSPARENT;
        }
    }

    protected void drawTextCentered(Canvas canvas, String text, float x, float y, Paint paint) {
        Paint.FontMetrics fm = paint.getFontMetrics();
        float baseline = y - (fm.ascent + fm.descent) / 2;
        canvas.drawText(text, x, baseline, paint);
    }

    protected void drawLakiCard(Canvas canvas, RectF rect, String colorStr, float radius) {
        if ("liquid_glass".equalsIgnoreCase(colorStr) || "glass".equalsIgnoreCase(colorStr) || "#glass".equalsIgnoreCase(colorStr)) {
            com.laki.keyboard.ui.glass.LiquidGlassUtils.drawLiquidGlassCard(getContext(), canvas, rect, radius);
            return;
        }
        if (colorStr.contains(",")) {
            String[] parts = colorStr.split(",");
            int[] colors = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                try {
                    colors[i] = Color.parseColor(parts[i].trim());
                } catch (Exception e) {
                    colors[i] = Color.GRAY;
                }
            }
            PaintUtils.setGradient(keyPaint, rect.left, rect.top, rect.right, rect.bottom, colors, Shader.TileMode.CLAMP);
            canvas.drawRoundRect(rect, radius, radius, keyPaint);
            keyPaint.setShader(null);
        } else {
            try {
                keyPaint.setColor(Color.parseColor(colorStr));
            } catch (Exception e) {
                keyPaint.setColor(Color.GRAY);
            }
            canvas.drawRoundRect(rect, radius, radius, keyPaint);
        }
    }

    protected void drawRoundedKey(Canvas canvas, RectF bounds, int color, boolean isPressed, int stateLayerColor, boolean showBorders) {
        RectF rect = new RectF(bounds);
        rect.inset(keyMarginHorizontal, keyMarginVertical);
        if (showBorders) {
            keyPaint.setColor(color);
            canvas.drawRoundRect(rect, keyCornerRadius, keyCornerRadius, keyPaint);
        }
        if (isPressed) {
            statePaint.setColor(stateLayerColor);
            canvas.drawRoundRect(rect, keyCornerRadius, keyCornerRadius, statePaint);
        }
    }

    protected void drawKeyText(Canvas canvas, RectF bounds, String text, int color, float sizeFactor) {
        drawKeyText(canvas, bounds, text, color, sizeFactor, false, Color.TRANSPARENT);
    }

    protected void drawKeyText(Canvas canvas, RectF bounds, String text, int color, float sizeFactor, boolean isBold, int glowColor) {
        try {
            RectF rect = new RectF(bounds);
            rect.inset(keyMarginHorizontal, keyMarginVertical);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(color);
            textPaint.setTextSize(rect.height() * sizeFactor);
            textPaint.setFakeBoldText(isBold);
            
            if (glowColor != Color.TRANSPARENT) {
                textPaint.setShadowLayer(Method.dpToPx(getContext(), 4), 0, 0, glowColor);
            } else {
                textPaint.clearShadowLayer();
            }
            
            drawTextCentered(canvas, text, rect.centerX(), rect.centerY(), textPaint);
            
            textPaint.clearShadowLayer();
            textPaint.setFakeBoldText(false);
        } catch (Exception e) {
            logE("Error in drawKeyText", e);
        }
    }

    protected void drawKeyIcon(Canvas canvas, RectF bounds, IconType iconName, int color) {
        drawKeyIcon(canvas, bounds, iconName, color, Color.TRANSPARENT);
    }

    protected void drawKeyIcon(Canvas canvas, RectF bounds, IconType iconName, int color, int glowColor) {
        RectF rect = new RectF(bounds);
        rect.inset(keyMarginHorizontal, keyMarginVertical);
        
        if (glowColor != Color.TRANSPARENT) {
            iconPaint.setShadowLayer(Method.dpToPx(getContext(), 4), 0, 0, glowColor);
            // Icons.draw might not use iconPaint for its primary drawing if it uses a custom shader or bitmap, 
            // but Icons.setTint usually applies to a paint used internally.
            // We'll rely on setTint and assume shadowLayer on iconPaint might work if Icons uses it.
        }
        
        Icons.setTint(color);
        Icons.draw(canvas, iconName, rect);
        Icons.clearTint();
        
        if (glowColor != Color.TRANSPARENT) {
            iconPaint.clearShadowLayer();
        }
    }

    protected float dp(float value) { return value * density; }
    protected void logE(String message, Throwable t) {
        LakiLogger.e("[" + getClass().getSimpleName() + "] " + message, t);
    }
}
