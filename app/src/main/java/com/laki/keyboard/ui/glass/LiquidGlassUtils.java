package com.laki.keyboard.ui.glass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.utils.Variables;

/**
 * High-Fidelity Pristine Light Silver Liquid Glass Optics Engine for Laki Keyboard.
 * Matches exact light frosted glass button/capsule specs with 3D specular glints,
 * bottom refraction inner shadows, and crystal white-silver translucency.
 */
public class LiquidGlassUtils {

    // --- Pristine Crystal Liquid Glass Palette ---
    public static final int COLOR_GLASS_BG_START = 0x40FFFFFF;     // Crystal translucent glass top
    public static final int COLOR_GLASS_BG_MID = 0x22FFFFFF;       // Crystal translucent glass mid
    public static final int COLOR_GLASS_BG_END = 0x10FFFFFF;       // Crystal translucent glass bottom
    
    public static final int COLOR_GLASS_KEY_TOP = 0x70FFFFFF;      // Pristine 3D crystal white glass top
    public static final int COLOR_GLASS_KEY_BOTTOM = 0x25FFFFFF;   // Pristine 3D crystal glass bottom
    
    public static final int COLOR_GLASS_SPECIAL_TOP = 0x85FFFFFF;
    public static final int COLOR_GLASS_SPECIAL_BOTTOM = 0x35FFFFFF;
    
    public static final int COLOR_GLASS_PRESSED_TOP = 0x90FFFFFF;   // Pristine crystal white press top
    public static final int COLOR_GLASS_PRESSED_BOTTOM = 0x45FFFFFF; // Pristine crystal white press bottom
    
    public static final int COLOR_GLASS_BORDER = 0xD0FFFFFF;        // Specular crystal white rim
    public static final int COLOR_GLASS_GLOW = 0x20000000;          // Soft ambient drop shadow
    public static final int COLOR_GLASS_TEXT = 0xFFFFFFFF;          // Crisp crystal white text

    private static final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint glintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint statePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF tempRect = new RectF();

    static {
        fillPaint.setStyle(Paint.Style.FILL);
        sheenPaint.setStyle(Paint.Style.FILL);
        
        glintPaint.setStyle(Paint.Style.STROKE);
        glintPaint.setStrokeCap(Paint.Cap.ROUND);
        
        borderPaint.setStyle(Paint.Style.STROKE);
        
        statePaint.setStyle(Paint.Style.FILL);
    }

    /**
     * Renders a Light Silver Liquid Glass Container surface.
     */
    public static void drawLiquidGlassCard(Context context, Canvas canvas, RectF bounds, float cornerRadiusDp) {
        if (canvas == null || bounds == null || bounds.isEmpty()) return;

        float density = Variables.density;
        float r = cornerRadiusDp * density;

        // 1. Light Silver Glass 3-Stop Container Fill
        LinearGradient bgGradient = new LinearGradient(
            bounds.left, bounds.top,
            bounds.right, bounds.bottom,
            new int[]{COLOR_GLASS_BG_START, COLOR_GLASS_BG_MID, COLOR_GLASS_BG_END},
            new float[]{0f, 0.5f, 1f},
            Shader.TileMode.CLAMP
        );
        fillPaint.setShader(bgGradient);
        canvas.drawRoundRect(bounds, r, r, fillPaint);
        fillPaint.setShader(null);

        // 2. Upper Ambient Refraction Sheen
        tempRect.set(bounds.left, bounds.top, bounds.right, bounds.top + bounds.height() * 0.45f);
        LinearGradient sheenShader = new LinearGradient(
            tempRect.left, tempRect.top,
            tempRect.left, tempRect.bottom,
            new int[]{0x60FFFFFF, 0x18FFFFFF, 0x00FFFFFF},
            null, Shader.TileMode.CLAMP
        );
        sheenPaint.setShader(sheenShader);
        canvas.drawRoundRect(bounds, r, r, sheenPaint);
        sheenPaint.setShader(null);

        // 3. Top Specular Border Glint Line
        glintPaint.setStrokeWidth(1.5f * density);
        glintPaint.setShader(new LinearGradient(
            bounds.left, bounds.top,
            bounds.right, bounds.top,
            new int[]{0x50FFFFFF, 0xFFFFFFFF, 0x50FFFFFF},
            null, Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(bounds, r, r, glintPaint);
        glintPaint.setShader(null);

        // 4. Refractive Specular Crystal Border & Soft Ambient Shadow
        borderPaint.setStrokeWidth(1.2f * density);
        borderPaint.setColor(COLOR_GLASS_BORDER);
        borderPaint.setShadowLayer(
            5f * density,
            0,
            2f * density,
            COLOR_GLASS_GLOW
        );
        canvas.drawRoundRect(bounds, r, r, borderPaint);
        borderPaint.clearShadowLayer();
    }

    /**
     * Renders a Light Silver Liquid Glass Key Cap with specular sheen, top edge glint, bottom 3D refraction rim, and press feedback.
     */
    public static void drawLiquidGlassKey(Context context, Canvas canvas, RectF bounds, float cornerRadiusDp, boolean isPressed, boolean isSpecialKey) {
        if (canvas == null || bounds == null || bounds.isEmpty()) return;

        float density = Variables.density;
        float r = cornerRadiusDp * density;

        // 1. Refractive Glass Body Fill (Electric Blue when pressed, Pristine Light Translucent Glass when idle)
        if (isPressed) {
            LinearGradient pressedShader = new LinearGradient(
                bounds.left, bounds.top,
                bounds.left, bounds.bottom,
                new int[]{COLOR_GLASS_PRESSED_TOP, COLOR_GLASS_PRESSED_BOTTOM},
                null, Shader.TileMode.CLAMP
            );
            fillPaint.setShader(pressedShader);
        } else {
            int topColor = isSpecialKey ? COLOR_GLASS_SPECIAL_TOP : COLOR_GLASS_KEY_TOP;
            int bottomColor = isSpecialKey ? COLOR_GLASS_SPECIAL_BOTTOM : COLOR_GLASS_KEY_BOTTOM;
            LinearGradient glassBodyShader = new LinearGradient(
                bounds.left, bounds.top,
                bounds.left, bounds.bottom,
                new int[]{topColor, bottomColor},
                null, Shader.TileMode.CLAMP
            );
            fillPaint.setShader(glassBodyShader);
        }
        canvas.drawRoundRect(bounds, r, r, fillPaint);
        fillPaint.setShader(null);

        // 2. Dual-Pass Specular Convex Sheen (Upper 50% Curved Reflection)
        float h = bounds.height() * 0.50f;
        tempRect.set(bounds.left, bounds.top, bounds.right, bounds.top + h);
        LinearGradient sheenShader = new LinearGradient(
            tempRect.left, tempRect.top,
            tempRect.left, tempRect.bottom,
            new int[]{isPressed ? 0x90FFFFFF : 0x95FFFFFF, 0x30FFFFFF, 0x00FFFFFF},
            new float[]{0f, 0.45f, 1f},
            Shader.TileMode.CLAMP
        );
        sheenPaint.setShader(sheenShader);
        canvas.drawRoundRect(bounds, r, r, sheenPaint);
        sheenPaint.setShader(null);

        // 3. 3D Bottom Refraction Edge Rim (Physical Glass Thickness Effect)
        if (!isPressed) {
            float bottomH = bounds.height() * 0.35f;
            tempRect.set(bounds.left, bounds.bottom - bottomH, bounds.right, bounds.bottom);
            LinearGradient bottomRimShader = new LinearGradient(
                tempRect.left, tempRect.top,
                tempRect.left, tempRect.bottom,
                0x00000000,
                0x28000000,
                Shader.TileMode.CLAMP
            );
            sheenPaint.setShader(bottomRimShader);
            canvas.drawRoundRect(bounds, r, r, sheenPaint);
            sheenPaint.setShader(null);
        }

        // 4. Apple Liquid Glass Glint (Driven dynamically by QWEA0 LightSourceController Physics)
        float dirX = com.example.liquidglass.LightSourceController.INSTANCE.getLightDirX();
        float dirY = com.example.liquidglass.LightSourceController.INSTANCE.getLightDirY();
        float glintShiftX = dirX * 4f * density;
        float glintShiftY = dirY * 2f * density;
        glintPaint.setStrokeWidth(1.5f * density);
        glintPaint.setShader(null);
        glintPaint.setColor(isPressed ? 0xFFFFFFFF : 0xF0FFFFFF);
        canvas.drawLine(
            Math.max(bounds.left + r, bounds.left + r + glintShiftX),
            bounds.top + 1.2f + glintShiftY,
            Math.min(bounds.right - r, bounds.right - r + glintShiftX),
            bounds.top + 1.2f + glintShiftY,
            glintPaint
        );


        // 5. Specular Bevel Rim Border
        borderPaint.setStrokeWidth(isPressed ? 1.8f * density : 1.2f * density);
        borderPaint.setColor(isPressed ? 0xFFFFFFFF : COLOR_GLASS_BORDER);
        if (isPressed) {
            borderPaint.setShadowLayer(8f * density, 0, 0, 0x60FFFFFF);
        } else {
            borderPaint.setShadowLayer(4f * density, 0, 1.5f * density, COLOR_GLASS_GLOW);
        }
        canvas.drawRoundRect(bounds, r, r, borderPaint);
        borderPaint.clearShadowLayer();

        // 6. Tactile Touch Glow Overlay
        if (isPressed) {
            statePaint.setColor(0x25FFFFFF);
            canvas.drawRoundRect(bounds, r, r, statePaint);
        }
    }

    /**
     * Configures text and icon paints for light glass surfaces.
     */
    public static void applyLegibilityShadow(Context context, Paint paint) {
        if (paint == null) return;
        float density = Variables.density;
        paint.setColor(COLOR_GLASS_TEXT);
        paint.setShadowLayer(
            2f * density,
            0,
            1f * density,
            0x20000000
        );
    }
}
