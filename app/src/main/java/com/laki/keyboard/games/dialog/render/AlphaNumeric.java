package com.laki.keyboard.games.dialog.render;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.laki.keyboard.utils.ui.PaintUtils;

final class AlphaNumeric {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp;

    AlphaNumeric(float dp) {
        this.dp = dp;
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(PaintUtils.TF_BLACK);
        paint.setSubpixelText(true);
        paint.setLinearText(true);
        paint.setLetterSpacing(0.01f);
    }

    void drawCentered(Canvas canvas, RectF bounds, String value, int color, float sizeDp) {
        paint.setColor(color);
        paint.setTextSize(sizeDp * dp);
        String text = value == null ? "" : value;
        float baseline = bounds.centerY() - ((paint.descent() + paint.ascent()) / 2f);
        canvas.drawText(text, bounds.centerX(), baseline, paint);
    }
}
