package com.laki.keyboard.games.dialog.render;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import com.laki.keyboard.games.dialog.config.GameDialogConfig;

final class BackdropRenderer {
    private final RenderResources r;

    BackdropRenderer(RenderResources resources) {
        this.r = resources;
    }

    void draw(Canvas canvas, float width, float height, GameDialogConfig config, float angle, float introProgress) {
        r.bgPaint.setColor(0x9F05070B);
        r.bgPaint.setAlpha((int) (159 * introProgress));
        canvas.drawRect(0, 0, width, height, r.bgPaint);

        float centerX = width / 2f;
        float centerY = height / 2f;
        float glowRadius = Math.max(width, height) * 0.44f;
        r.glowPaint.setShader(new RadialGradient(
                centerX,
                centerY,
                glowRadius,
                new int[]{config.backgroundGlowColor, 0x00000000},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(centerX, centerY, glowRadius, r.glowPaint);
        r.glowPaint.setShader(null);

        drawVictoryRays(canvas, centerX, centerY, angle, config.accentColor, introProgress);
    }

    private void drawVictoryRays(Canvas canvas, float centerX, float centerY, float angle, int accentColor, float introProgress) {
        canvas.save();
        canvas.rotate(angle, centerX, centerY);
        r.rayPaint.setColor(accentColor);
        r.rayPaint.setAlpha((int) (20 * introProgress));
        float rayWidth = 20 * r.dp;
        for (int i = 0; i < 12; i++) {
            Path path = new Path();
            path.moveTo(centerX - rayWidth / 2f, centerY);
            path.lineTo(centerX + rayWidth / 2f, centerY);
            path.lineTo(centerX + rayWidth * 2f, centerY - 400 * r.dp);
            path.lineTo(centerX - rayWidth * 2f, centerY - 400 * r.dp);
            path.close();
            canvas.drawPath(path, r.rayPaint);
            canvas.rotate(30, centerX, centerY);
        }
        canvas.restore();
    }
}
