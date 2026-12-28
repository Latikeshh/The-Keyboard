package com.laki.keyboard.ui.theme;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

import com.laki.keyboard.models.Key;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

public class SuaveWhiteThemeRenderer {

    public static final int COLOR_KEY_BG = Color.parseColor("#171824");
    public static final int COLOR_KEY_TEXT = Color.parseColor("#FFFFFF");
    public static final int COLOR_SHADOW = Color.parseColor("#22000000");
    public static final int COLOR_HIGHLIGHT = Color.parseColor("#1AFFFFFF");

    public static boolean isSuaveWhiteTheme() {
        String bg = Method.getBgClr();
        String key = Method.getKeyClr();
        return (bg != null && (bg.equalsIgnoreCase("#FFFFFF") || bg.contains("#FFFFFF"))) &&
                (key != null && (key.equalsIgnoreCase("#171824") || key.contains("#171824")));
    }

    public static void drawSuaveKey(Canvas canvas, Key key, Paint paint, Paint textPaint, Context context, boolean showBorders) {
        if (key == null || key.bounds == null) return;
        float density = context.getResources().getDisplayMetrics().density;
        float marginH = 4f * density;
        float marginV = 4f * density;

        RectF rect = new RectF(key.bounds);
        rect.inset(marginH, marginV);

        float cornerRadius = 8f;

        // 1. Draw subtle 3D drop shadow
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        if (!key.isPressed) {
            RectF shadowRect = new RectF(rect);
            shadowRect.offset(0, 3f * density);
            paint.setColor(COLOR_SHADOW);
            canvas.drawRoundRect(shadowRect, cornerRadius, cornerRadius, paint);
        }

        // 2. Draw main keycap background (Dark navy #171824)
        paint.setColor(COLOR_KEY_BG);
        if (key.isPressed) {
            rect.offset(0, 1.5f * density); // subtle press downward shift
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint);

        // 4. Draw Key Content (Text or Icon) in Pure White
        if (key.hasIcon()) {
            Icons.setTint(COLOR_KEY_TEXT);
            float iconSize = Math.min(rect.width(), rect.height()) * 0.40f;
            RectF iconRect = new RectF(
                    rect.centerX() - iconSize,
                    rect.centerY() - iconSize,
                    rect.centerX() + iconSize,
                    rect.centerY() + iconSize
            );
            Icons.draw(canvas, key.icon, iconRect);
            Icons.clearTint();
        } else if (key.label != null) {
            textPaint.reset();
            textPaint.setAntiAlias(true);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(COLOR_KEY_TEXT);
            textPaint.setTextSize(rect.height() * 0.42f);
            textPaint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));

            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(key.label, rect.centerX(), baseline, textPaint);
        }
    }

    public static void drawSuaveButton(Canvas canvas, RectF rect, Paint paint, Paint textPaint, String label, IconType icon, Context context, boolean isPressed) {
        float density = context.getResources().getDisplayMetrics().density;
        float cornerRadius = 8f;

        // 1. 3D shadow
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        if (!isPressed) {
            RectF shadowRect = new RectF(rect);
            shadowRect.offset(0, 3f * density);
            paint.setColor(COLOR_SHADOW);
            canvas.drawRoundRect(shadowRect, cornerRadius, cornerRadius, paint);
        }

        // 2. Main dark background
        paint.setColor(COLOR_KEY_BG);
        if (isPressed) {
            rect.offset(0, 1.5f * density);
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint);

        // 3. Top highlight
        paint.setColor(COLOR_HIGHLIGHT);
        RectF highlightRect = new RectF(rect.left + 4f, rect.top + 4f, rect.right - 4f, rect.top + rect.height() * 0.35f);
        canvas.drawRoundRect(highlightRect, cornerRadius * 0.7f, cornerRadius * 0.7f, paint);

        // 4. Content
        if (icon != null && label != null) {
            Icons.setTint(COLOR_KEY_TEXT);
            float iconSize = Math.min(rect.width(), rect.height()) * 0.35f;
            RectF iconRect = new RectF(
                    rect.centerX() - iconSize / 2f,
                    rect.top + rect.height() * 0.15f,
                    rect.centerX() + iconSize / 2f,
                    rect.top + rect.height() * 0.15f + iconSize
            );
            Icons.draw(canvas, icon, iconRect);
            Icons.clearTint();

            textPaint.reset();
            textPaint.setAntiAlias(true);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(COLOR_KEY_TEXT);
            float sizeFactor = label.length() > 6 ? 0.20f : 0.25f;
            textPaint.setTextSize(rect.height() * sizeFactor);
            textPaint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));

            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = (rect.top + rect.height() * 0.75f) - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(label, rect.centerX(), baseline, textPaint);
        } else if (icon != null) {
            Icons.setTint(COLOR_KEY_TEXT);
            float iconSize = Math.min(rect.width(), rect.height()) * 0.40f;
            RectF iconRect = new RectF(
                    rect.centerX() - iconSize,
                    rect.centerY() - iconSize,
                    rect.centerX() + iconSize,
                    rect.centerY() + iconSize
            );
            Icons.draw(canvas, icon, iconRect);
            Icons.clearTint();
        } else if (label != null) {
            textPaint.reset();
            textPaint.setAntiAlias(true);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(COLOR_KEY_TEXT);

            float targetWidth = rect.width() * 0.85f;
            float textSize = rect.height() * 0.35f;
            textPaint.setTextSize(textSize);
            while (textPaint.measureText(label) > targetWidth && textSize > rect.height() * 0.20f) {
                textSize -= 0.5f;
                textPaint.setTextSize(textSize);
            }
            textPaint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));

            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(label, rect.centerX(), baseline, textPaint);
        }
    }

    public static void drawSuaveCard(Canvas canvas, RectF bounds, int colorIndex, Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 1. 3D Shadow
        cardPaint.setStyle(Paint.Style.FILL);
        cardPaint.setColor(COLOR_SHADOW);
        RectF shadowRect = new RectF(bounds);
        shadowRect.offset(0, 3f * density);
        canvas.drawRoundRect(shadowRect, 16 * density, 16 * density, cardPaint);

        // 2. Dark card background
        cardPaint.setColor(COLOR_KEY_BG);
        canvas.drawRoundRect(bounds, 16 * density, 16 * density, cardPaint);

    }
}
