package com.laki.keyboard.ui.components;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.Toast;

import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

/**
 * High-end, custom-rendered Toast for Laki Keyboard.
 * Features: Glossy background, dynamic glow based on icon, and refined typography.
 */
public class LakiToast extends View {

    private String message = "";
    private IconType icon = null;
    private int accentColor = Variables.COLOR_ACCENT;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF rect = new RectF();
    private final RectF iconRect = new RectF();

    private float density;
    private int padding;

    public LakiToast(Context context) {
        super(context);
        init();
    }

    public LakiToast(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LakiToast(Context context, String message, IconType icon, int accentColor) {
        super(context);
        this.message = message;
        this.icon = icon;
        this.accentColor = accentColor;
        init();
    }

    private void init() {
        density = getResources().getDisplayMetrics().density;
        padding = (int) (16 * density);

        // 🔘 Deep Glass Background
        PaintUtils.setupFillPaint(bgPaint, 0xFF1C1C1E);
        
        // ✨ Glossy Stroke
        PaintUtils.setupStrokePaint(getContext(), borderPaint, 0x26FFFFFF, 1f);
        
        // 📝 Refined Typography
        PaintUtils.setupTextPaint(getContext(), textPaint, Color.WHITE, 14.5f, PaintUtils.TF_MEDIUM, Paint.Align.LEFT);
        textPaint.setLetterSpacing(0.02f);

        // 🌈 Dynamic Glow Accent
        glowPaint.setAntiAlias(true);
        glowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setMaskFilter(new BlurMaskFilter(12 * density, BlurMaskFilter.Blur.NORMAL));

        // ⚪ Icon Circular Background
        PaintUtils.setupFillPaint(iconBgPaint, 0x1AFFFFFF);

        setLayerType(LAYER_TYPE_SOFTWARE, null); 
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float textWidth = textPaint.measureText(message);
        float iconSize = icon != null ? 24 * density : 0;
        float spacing = icon != null ? 14 * density : 0;

        int width = (int) (textWidth + iconSize + spacing + (padding * 2.8f));
        int height = (int) (54 * density);

        // Ensure a minimum width for short messages
        width = Math.max(width, (int)(140 * density));

        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        rect.set(0, 0, getWidth(), getHeight());
        float radius = rect.height() / 2f;

        // 1. Draw Outer Shadow (Subtle)
        bgPaint.setShadowLayer(15 * density, 0, 8 * density, 0x66000000);
        canvas.drawRoundRect(rect, radius, radius, bgPaint);
        bgPaint.clearShadowLayer();

        // 2. Draw Subtle Gradient Overlap
        int[] bgColors = {0xFF252529, 0xFF18181B};
        PaintUtils.setGradient(bgPaint, 0, 0, 0, getHeight(), bgColors, Shader.TileMode.CLAMP);
        canvas.drawRoundRect(rect, radius, radius, bgPaint);
        bgPaint.setShader(null);

        // 3. Draw Side Accent Glow
        if (icon != null) {
            glowPaint.setColor(accentColor);
            glowPaint.setAlpha(80);
            canvas.drawCircle(padding + 12 * density, rect.centerY(), 14 * density, glowPaint);
        }

        // 4. Draw Icon & Background
        if (icon != null) {
            float centerX = padding + 12 * density;
            float centerY = rect.centerY();
            float iconSize = 18 * density;

            canvas.drawCircle(centerX, centerY, 15 * density, iconBgPaint);

            iconRect.set(centerX - iconSize / 2f, centerY - iconSize / 2f, centerX + iconSize / 2f, centerY + iconSize / 2f);
            Icons.setTint(Color.WHITE);
            Icons.draw(canvas, icon, iconRect);
            Icons.clearTint();
        }

        // 5. Draw Message Text
        float textX = icon != null ? padding + 36 * density : padding * 1.4f;
        float textY = (rect.height() / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f);
        canvas.drawText(message, textX, textY, textPaint);

        // 6. Draw Glossy Border Finish
        canvas.drawRoundRect(rect, radius, radius, borderPaint);
    }

    public static void show(Context context, String message, IconType icon, int accentColor) {
        new Handler(Looper.getMainLooper()).post(() -> {
            Toast toast = new Toast(context.getApplicationContext());
            LakiToast customView = new LakiToast(context, message, icon, accentColor);
            toast.setView(customView);
            toast.setDuration(Toast.LENGTH_SHORT);
            float d = context.getResources().getDisplayMetrics().density;
            toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, (int) (80 * d));
            toast.show();
        });
    }

    public static void showSuccess(Context context, String message) {
        show(context, message, IconType.CHECK, 0xFF4CAF50); // Material Green
    }

    public static void showError(Context context, String message) {
        show(context, message, IconType.WARNING, 0xFFF44336); // Material Red
    }

    public static void showInfo(Context context, String message) {
        show(context, message, IconType.INFO, 0xFF2196F3); // Material Blue
    }
    
    public static void showAccent(Context context, String message) {
        show(context, message, IconType.MAGIC, Variables.COLOR_ACCENT);
    }
}
