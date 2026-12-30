package com.laki.keyboard.ui.theme;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import com.laki.keyboard.models.Key;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

public class KawaiiThemeRenderer {

    // Pastel palette colors
    public static final int COLOR_CREAM = Color.parseColor("#FFFDF8");
    public static final int COLOR_PINK = Color.parseColor("#FFD1E8");
    public static final int COLOR_LAVENDER = Color.parseColor("#E3D5F8");
    public static final int COLOR_BLUE = Color.parseColor("#CDE6FC");
    public static final int COLOR_CHARCOAL = Color.parseColor("#2D3142");
    public static final int COLOR_SHADOW = Color.parseColor("#22000000");
    public static final int COLOR_HIGHLIGHT = Color.parseColor("#66FFFFFF");

    public static boolean isKawaiiTheme() {
        String bg = Method.getBgClr();
        String key = Method.getKeyClr();
        String txt = Method.getTxtClr();
        String lowerBg = bg != null ? bg.toLowerCase() : "";
        String lowerKey = key != null ? key.toLowerCase() : "";
        String lowerTxt = txt != null ? txt.toLowerCase() : "";
        return lowerBg.contains("#d4ecfb") || lowerBg.contains("#c3e4fc") ||
               (lowerKey.contains("#fffdf8") && lowerTxt.contains("#2d3142"));
    }

    public static void drawKawaiiKey(Canvas canvas, Key key, Paint paint, Paint textPaint, Context context, boolean showBorders) {
        if (key == null || key.bounds == null) return;
        float density = context.getResources().getDisplayMetrics().density;
        float marginH = 4f * density;
        float marginV = 4f * density;

        RectF rect = new RectF(key.bounds);
        rect.inset(marginH, marginV);

        float cornerRadius = 16f * density;

        // 1. Determine keycap pastel color based on label or type
        int baseColor = getPastelColorForKey(key);

        // 2. Draw 3D bottom-right shadow for raised clay appearance
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        if (!key.isPressed) {
            RectF shadowRect = new RectF(rect);
            shadowRect.offset(0, 3f * density);
            paint.setColor(COLOR_SHADOW);
            canvas.drawRoundRect(shadowRect, cornerRadius, cornerRadius, paint);
        }

        // 3. Draw main keycap background
        paint.setColor(baseColor);
        if (key.isPressed) {
            rect.offset(0, 1.5f * density); // subtle press downward shift
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint);

        // 4. Draw glossy top highlight
        paint.setColor(COLOR_HIGHLIGHT);
        RectF highlightRect = new RectF(rect.left + 4f, rect.top + 4f, rect.right - 4f, rect.top + rect.height() * 0.4f);
        canvas.drawRoundRect(highlightRect, cornerRadius * 0.7f, cornerRadius * 0.7f, paint);

        // 5. Draw Decorations (Clouds, Stars, Hearts, Rainbow)
        drawDecorationsForKey(canvas, key, rect, context);

        // 6. Draw Key Content (Text or Icon) in Dark Charcoal
        if (key.type == Key.Type.SPACE) {
            // Special Spacebar rendering with Rainbow and Clouds
            drawKawaiiSpacebar(canvas, rect, paint, context);
        } else if (key.hasIcon()) {
            Icons.setTint(COLOR_CHARCOAL);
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
            textPaint.setColor(COLOR_CHARCOAL);
            textPaint.setTextSize(rect.height() * 0.42f);
            textPaint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));

            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(key.label, rect.centerX(), baseline, textPaint);
        }
    }

    public static int getPastelColorForKey(Key key) {
        if (key.type != Key.Type.CHARACTER) {
            // Special keys get soft lavender or pink
            if (key.type == Key.Type.SHIFT || key.type == Key.Type.BACKSPACE) return COLOR_LAVENDER;
            if (key.type == Key.Type.ENTER) return COLOR_BLUE;
            return COLOR_PINK;
        }

        String l = key.label != null ? key.label.toLowerCase() : "";
        int hash = Math.abs(l.hashCode()) % 4;
        switch (hash) {
            case 0: return COLOR_CREAM;
            case 1: return COLOR_PINK;
            case 2: return COLOR_LAVENDER;
            case 3:
            default: return COLOR_BLUE;
        }
    }

    private static void drawDecorationsForKey(Canvas canvas, Key key, RectF rect, Context context) {
        if (key.label == null || key.label.isEmpty()) return;
        String l = key.label.toLowerCase();
        float density = context.getResources().getDisplayMetrics().density;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);

        // Check if label is a digit (0-9)
        if (l.matches("^[0-9]$")) {
            // Draw small yellow star at top-right for numbers
            p.setColor(Color.parseColor("#FFEE93"));
            drawMiniStar(canvas, p, rect.right - 10f * density, rect.top + 10f * density, 4.5f * density);
            return;
        }

        // Check if label is symbol / punctuation (non-letter, non-digit)
        if (!l.matches(".*[a-zа-яéèàêâîôûçöäüøåæœ].*") && !l.matches("^[0-9]$")) {
            // Draw tiny pink heart at bottom-right for symbols
            p.setColor(Color.parseColor("#FF99C8"));
            canvas.drawCircle(rect.right - 10f * density, rect.bottom - 10f * density, 3.5f * density, p);
            return;
        }

        // For letters (any language / layout: QWERTY, AZERTY, QWERTZ, etc.), use hash modulo 4
        int decorType = Math.abs(l.hashCode()) % 4;
        switch (decorType) {
            case 0:
                // Draw tiny pink heart at bottom-right
                p.setColor(Color.parseColor("#FF99C8"));
                canvas.drawCircle(rect.right - 10f * density, rect.bottom - 10f * density, 4f * density, p);
                break;
            case 1:
                // Draw fluffy cloud at bottom
                p.setColor(Color.WHITE);
                float cx = rect.centerX();
                float cy = rect.bottom - 8f * density;
                canvas.drawCircle(cx - 6f * density, cy, 5f * density, p);
                canvas.drawCircle(cx + 6f * density, cy, 5f * density, p);
                canvas.drawCircle(cx, cy - 3f * density, 6f * density, p);
                break;
            case 2:
                // Draw small yellow star at top-right
                p.setColor(Color.parseColor("#FFEE93"));
                drawMiniStar(canvas, p, rect.right - 10f * density, rect.top + 10f * density, 5f * density);
                break;
            case 3:
            default:
                // Draw candy / swirl
                p.setColor(Color.parseColor("#FF99C8"));
                canvas.drawCircle(rect.right - 12f * density, rect.bottom - 12f * density, 5f * density, p);
                p.setColor(Color.WHITE);
                canvas.drawCircle(rect.right - 12f * density, rect.bottom - 12f * density, 2f * density, p);
                break;
        }
    }

    public static void drawMiniStar(Canvas canvas, Paint paint, float cx, float cy, float radius) {
        Path path = new Path();
        int numPoints = 5;
        double sector = 2.0 * Math.PI / numPoints;
        for (int i = 0; i < numPoints; i++) {
            double r1 = radius;
            double r2 = radius * 0.5;
            float x1 = (float) (cx + r1 * Math.cos(i * sector - Math.PI / 2));
            float y1 = (float) (cy + r1 * Math.sin(i * sector - Math.PI / 2));
            float x2 = (float) (cx + r2 * Math.cos((i + 0.5) * sector - Math.PI / 2));
            float y2 = (float) (cy + r2 * Math.sin((i + 0.5) * sector - Math.PI / 2));
            if (i == 0) path.moveTo(x1, y1);
            else path.lineTo(x1, y1);
            path.lineTo(x2, y2);
        }
        path.close();
        canvas.drawPath(path, paint);
    }

    private static void drawKawaiiSpacebar(Canvas canvas, RectF rect, Paint paint, Context context) {
        float density = context.getResources().getDisplayMetrics().density;

        // 1. Rainbow arcs in the center
        float centerX = rect.centerX();
        float centerY = rect.centerY() + 4f * density;
        int[] rainbowColors = {
            Color.parseColor("#FF99C8"),
            Color.parseColor("#FFD166"),
            Color.parseColor("#06D6A0"),
            Color.parseColor("#118AB2"),
            Color.parseColor("#C77DFF")
        };

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f * density);
        float baseRadius = 22f * density;
        for (int i = 0; i < rainbowColors.length; i++) {
            paint.setColor(rainbowColors[i]);
            float r = baseRadius - (i * 3f * density);
            RectF arcRect = new RectF(centerX - r, centerY - r, centerX + r, centerY + r);
            canvas.drawArc(arcRect, 180f, 180f, false, paint);
        }
        paint.setStyle(Paint.Style.FILL);

        // 2. Fluffy clouds at both ends of the rainbow on spacebar
        paint.setColor(Color.WHITE);
        // Left cloud
        float leftCloudX = centerX - baseRadius - 8f * density;
        float cloudY = rect.centerY() + 2f * density;
        canvas.drawCircle(leftCloudX - 6f * density, cloudY, 7f * density, paint);
        canvas.drawCircle(leftCloudX + 6f * density, cloudY, 8f * density, paint);
        canvas.drawCircle(leftCloudX, cloudY - 5f * density, 9f * density, paint);

        // Right cloud
        float rightCloudX = centerX + baseRadius + 8f * density;
        canvas.drawCircle(rightCloudX - 6f * density, cloudY, 8f * density, paint);
        canvas.drawCircle(rightCloudX + 6f * density, cloudY, 7f * density, paint);
        canvas.drawCircle(rightCloudX, cloudY - 5f * density, 9f * density, paint);

        // 3. Floating mini stars around spacebar
        paint.setColor(Color.parseColor("#FFEE93"));
        drawMiniStar(canvas, paint, rect.left + 24f * density, rect.top + 14f * density, 4f * density);
        drawMiniStar(canvas, paint, rect.right - 24f * density, rect.top + 14f * density, 4f * density);
    }

    public static int getPastelColorForLabel(String label) {
        return getPastelColorForLabel(label, null);
    }

    public static int getPastelColorForLabel(String label, IconType icon) {
        String keyStr = label;
        if ((keyStr == null || keyStr.isEmpty()) && icon != null) {
            keyStr = icon.name();
        }
        if (keyStr == null || keyStr.isEmpty()) return COLOR_CREAM;
        int hash = Math.abs(keyStr.toLowerCase().hashCode()) % 4;
        switch (hash) {
            case 0: return COLOR_CREAM;
            case 1: return COLOR_PINK;
            case 2: return COLOR_LAVENDER;
            case 3:
            default: return COLOR_BLUE;
        }
    }

    public static void drawKawaiiButton(Canvas canvas, RectF rect, Paint paint, Paint textPaint, String label, IconType icon, Context context, boolean isPressed) {
        float density = context.getResources().getDisplayMetrics().density;
        float cornerRadius = 14f * density;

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

        // 2. Main pastel background with color rotation (using label or icon)
        int baseColor = getPastelColorForLabel(label, icon);
        paint.setColor(baseColor);
        if (isPressed) {
            rect.offset(0, 1.5f * density);
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint);

        // 3. Top highlight
        paint.setColor(COLOR_HIGHLIGHT);
        RectF highlightRect = new RectF(rect.left + 4f, rect.top + 4f, rect.right - 4f, rect.top + rect.height() * 0.4f);
        canvas.drawRoundRect(highlightRect, cornerRadius * 0.7f, cornerRadius * 0.7f, paint);

        // 4. Optional cute mini decoration for buttons/cards (supporting both labels and icons)
        String decorKey = label != null ? label.toLowerCase() : (icon != null ? icon.name().toLowerCase() : "");
        if (!decorKey.isEmpty()) {
            Paint decPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            decPaint.setStyle(Paint.Style.FILL);
            if (decorKey.contains("abc") || decorKey.contains("copy") || decorKey.contains("paste") || decorKey.contains("backspace")) {
                decPaint.setColor(Color.parseColor("#FF99C8")); // pink heart
                canvas.drawCircle(rect.right - 10f * density, rect.bottom - 10f * density, 3.5f * density, decPaint);
            } else if (decorKey.contains("cut") || decorKey.contains("select") || decorKey.contains("all") || decorKey.contains("up") || decorKey.contains("down") || decorKey.contains("left") || decorKey.contains("right")) {
                decPaint.setColor(Color.parseColor("#FFEE93")); // star
                drawMiniStar(canvas, decPaint, rect.right - 10f * density, rect.top + 10f * density, 4f * density);
            }
        }

        // 5. Content (Icon, Label, or Both) in Dark Charcoal
        if (icon != null && label != null) {
            // Draw both icon (top half) and label (bottom half)
            Icons.setTint(COLOR_CHARCOAL);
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
            textPaint.setColor(COLOR_CHARCOAL);
            float sizeFactor = label.length() > 6 ? 0.20f : 0.25f;
            textPaint.setTextSize(rect.height() * sizeFactor);
            textPaint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));

            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = (rect.top + rect.height() * 0.75f) - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(label, rect.centerX(), baseline, textPaint);
        } else if (icon != null) {
            Icons.setTint(COLOR_CHARCOAL);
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
            textPaint.setColor(COLOR_CHARCOAL);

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

    public static void drawKawaiiCard(Canvas canvas, RectF bounds, int colorIndex, Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 1. 3D Shadow
        cardPaint.setStyle(Paint.Style.FILL);
        cardPaint.setColor(COLOR_SHADOW);
        RectF shadowRect = new RectF(bounds);
        shadowRect.offset(0, 3f * density);
        canvas.drawRoundRect(shadowRect, 16 * density, 16 * density, cardPaint);

        // 2. Pastel card background (sequential modulo 4)
        int pastelColor = COLOR_CREAM;
        int cIndex = colorIndex % 4;
        switch (cIndex) {
            case 0: pastelColor = COLOR_CREAM; break;
            case 1: pastelColor = COLOR_PINK; break;
            case 2: pastelColor = COLOR_LAVENDER; break;
            case 3: pastelColor = COLOR_BLUE; break;
        }
        cardPaint.setColor(pastelColor);
        canvas.drawRoundRect(bounds, 16 * density, 16 * density, cardPaint);

        // 3. Top highlight
        cardPaint.setColor(COLOR_HIGHLIGHT);
        RectF highlightRect = new RectF(bounds.left + 4f, bounds.top + 4f, bounds.right - 4f, bounds.top + bounds.height() * 0.4f);
        canvas.drawRoundRect(highlightRect, 16f * density * 0.7f, 16f * density * 0.7f, cardPaint);

        // 4. Kawaii card decorations based on pastel color index
        Paint decPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        decPaint.setStyle(Paint.Style.FILL);
        switch (cIndex) {
            case 0: // Cream background -> Mini Rainbow
                drawMiniRainbow(canvas, bounds, decPaint, density);
                break;
            case 1: // Pink background -> Fluffy Cloud
                decPaint.setColor(Color.WHITE);
                float cx = bounds.right - 24f * density;
                float cy = bounds.bottom - 18f * density;
                canvas.drawCircle(cx - 5f * density, cy, 4f * density, decPaint);
                canvas.drawCircle(cx + 5f * density, cy, 4f * density, decPaint);
                canvas.drawCircle(cx, cy - 2.5f * density, 5f * density, decPaint);
                break;
            case 2: // Lavender background -> Small Yellow Star
                decPaint.setColor(Color.parseColor("#FFEE93"));
                drawMiniStar(canvas, decPaint, bounds.right - 20f * density, bounds.top + 20f * density, 5f * density);
                break;
            case 3: // Blue background -> Pink Heart
                decPaint.setColor(Color.parseColor("#FF99C8"));
                canvas.drawCircle(bounds.right - 18f * density, bounds.top + 18f * density, 4.5f * density, decPaint);
                break;
        }
    }

    private static void drawMiniRainbow(Canvas canvas, RectF cardRect, Paint paint, float density) {
        float centerX = cardRect.centerX();
        float centerY = cardRect.bottom - 18f * density;
        int[] rainbowColors = {
            Color.parseColor("#FF99C8"),
            Color.parseColor("#FFD166"),
            Color.parseColor("#06D6A0"),
            Color.parseColor("#118AB2"),
            Color.parseColor("#C77DFF")
        };

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f * density);
        float baseRadius = 14f * density;
        for (int i = 0; i < rainbowColors.length; i++) {
            paint.setColor(rainbowColors[i]);
            float r = baseRadius - (i * 2f * density);
            RectF arcRect = new RectF(centerX - r, centerY - r, centerX + r, centerY + r);
            canvas.drawArc(arcRect, 180f, 180f, false, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }
}
