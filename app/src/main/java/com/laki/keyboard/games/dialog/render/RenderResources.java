package com.laki.keyboard.games.dialog.render;

import android.graphics.Paint;
import android.graphics.RectF;

final class RenderResources {
    final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint rayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint patternPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint chipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF tempRect = new RectF();
    final float dp;

    RenderResources(float dp) {
        this.dp = dp;
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeCap(Paint.Cap.ROUND);
        patternPaint.setStyle(Paint.Style.STROKE);
        patternPaint.setStrokeWidth(1 * dp);
    }
}
