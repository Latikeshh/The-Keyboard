package com.laki.keyboard.games.dialog.render;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

final class RenderMath {
    private RenderMath() {
    }

    static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    static void drawMultilineCenteredText(
            Canvas canvas,
            Paint textPaint,
            String text,
            float centerX,
            float startY,
            float maxWidth,
            float lineHeight
    ) {
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        float y = startY;
        for (String word : words) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (textPaint.measureText(candidate) > maxWidth && line.length() > 0) {
                canvas.drawText(line.toString(), centerX, y, textPaint);
                y += lineHeight;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) {
            canvas.drawText(line.toString(), centerX, y, textPaint);
        }
    }
}
