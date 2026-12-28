package com.laki.keyboard.ui.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.Toast;

import com.laki.keyboard.managers.ThemeManager;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

/**
 * Modern Material 3 & Glassmorphic Floating Toast for Laki Keyboard.
 * Features: Adaptive dark/light glass surfaces, pill shape, colored accent badge, drop shadow, and crisp typography.
 */
public class LakiToast extends View {

    private String message = "";
    private IconType icon = null;
    private int accentColor = Variables.COLOR_ACCENT;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF rect = new RectF();
    private final RectF iconRect = new RectF();
    private final RectF badgeRect = new RectF();

    private float density;
    private int padding;
    private boolean isDarkTheme;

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
        this.message = message != null ? message : "";
        this.icon = icon;
        this.accentColor = accentColor != 0 ? accentColor : Variables.COLOR_ACCENT;
        init();
    }

    private void init() {
        density = getResources().getDisplayMetrics().density;
        padding = (int) (14 * density);
        isDarkTheme = ThemeManager.isDarkTheme(getContext());

        // Background paint
        bgPaint.setAntiAlias(true);
        bgPaint.setStyle(Paint.Style.FILL);

        // Border paint
        borderPaint.setAntiAlias(true);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.2f * density);

        // Text paint
        textPaint.setAntiAlias(true);
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textPaint.setLetterSpacing(0.02f);

        // Badge paint
        badgePaint.setAntiAlias(true);
        badgePaint.setStyle(Paint.Style.FILL);

        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        textPaint.setTextSize(14f * density);
        float textWidth = textPaint.measureText(message);
        float badgeSize = icon != null ? 28 * density : 0;
        float spacing = icon != null ? 12 * density : 0;

        int width = (int) (padding + badgeSize + spacing + textWidth + padding + 6 * density);
        int height = (int) (48 * density);

        // Ensure reasonable minimum width
        width = Math.max(width, (int) (150 * density));
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        rect.set(1 * density, 1 * density, getWidth() - 1 * density, getHeight() - 1 * density);
        float radius = rect.height() / 2f;

        // 1. Theme Colors Setup
        int bgColor = isDarkTheme ? 0xEE1E1E22 : 0xFDFDFDFD;
        int strokeColor = isDarkTheme ? 0x33FFFFFF : 0x22000000;
        int shadowColor = isDarkTheme ? 0x88000000 : 0x26000000;
        int textColor = isDarkTheme ? 0xFFF5F5F7 : 0xFF1D1D1F;

        // 2. Outer Soft Drop Shadow
        bgPaint.setColor(bgColor);
        bgPaint.setShadowLayer(10 * density, 0, 4 * density, shadowColor);
        canvas.drawRoundRect(rect, radius, radius, bgPaint);
        bgPaint.clearShadowLayer();

        // 3. Pill Surface Fill
        bgPaint.setColor(bgColor);
        canvas.drawRoundRect(rect, radius, radius, bgPaint);

        // 4. Accent Icon Badge & Icon
        float textX = padding;
        if (icon != null) {
            float badgeDim = 28 * density;
            float badgeLeft = padding;
            float badgeTop = (rect.height() - badgeDim) / 2f;
            badgeRect.set(badgeLeft, badgeTop, badgeLeft + badgeDim, badgeTop + badgeDim);

            // Colored circular badge background
            badgePaint.setColor(accentColor);
            canvas.drawRoundRect(badgeRect, badgeDim / 2f, badgeDim / 2f, badgePaint);

            // Icon inside badge
            float iconDim = 16 * density;
            iconRect.set(badgeRect.centerX() - iconDim / 2f, badgeRect.centerY() - iconDim / 2f,
                    badgeRect.centerX() + iconDim / 2f, badgeRect.centerY() + iconDim / 2f);

            Icons.setTint(Color.WHITE);
            Icons.draw(canvas, icon, iconRect);
            Icons.clearTint();

            textX = badgeRect.right + 10 * density;
        }

        // 5. Message Text
        textPaint.setColor(textColor);
        textPaint.setTextSize(14f * density);
        float textY = rect.centerY() - ((textPaint.descent() + textPaint.ascent()) / 2f);
        canvas.drawText(message, textX, textY, textPaint);

        // 6. Subtle Glass Border Stroke
        borderPaint.setColor(strokeColor);
        canvas.drawRoundRect(rect, radius, radius, borderPaint);
    }

    public static void show(Context context, String message, IconType icon, int accentColor) {
        if (context == null) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Toast toast = new Toast(context.getApplicationContext());
                LakiToast customView = new LakiToast(context, message, icon, accentColor);
                toast.setView(customView);
                toast.setDuration(Toast.LENGTH_SHORT);
                float d = context.getResources().getDisplayMetrics().density;
                toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, (int) (90 * d));
                toast.show();
            } catch (Exception ignored) {}
        });
    }

    public static void showSuccess(Context context, String message) {
        show(context, message, IconType.CHECK, 0xFF34A853); // Google Green
    }

    public static void showError(Context context, String message) {
        show(context, message, IconType.WARNING, 0xFFEA4335); // Google Red
    }

    public static void showInfo(Context context, String message) {
        show(context, message, IconType.INFO, 0xFF4285F4); // Google Blue
    }

    public static void showAccent(Context context, String message) {
        show(context, message, IconType.MAGIC, Variables.COLOR_ACCENT);
    }
}
