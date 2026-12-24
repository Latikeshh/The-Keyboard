package com.laki.keyboard.games.amazingbrick.modes;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import com.laki.keyboard.utils.ui.PaintUtils;

public class DarkMode implements GameMode {
    private final Paint maskPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path maskPath = new Path();

    public DarkMode() {
        PaintUtils.setupFillPaint(maskPaint, Color.BLACK);
    }

    @Override
    public int getBackgroundColor() {
        return 0xFF0A0A0A; // Very dark gray
    }

    @Override
    public int getUiColor() {
        return Color.WHITE;
    }

    @Override
    public float getDifficultyScale() {
        return 1.1f;
    }

    @Override
    public void onDrawBackground(Canvas canvas, int width, int height) {
        canvas.drawColor(getBackgroundColor());
    }

    @Override
    public void onDrawOverlay(Canvas canvas, AmazingBrickState state, int width, int height) {
        // Spotlight Effect
        float px = state.player.x + state.player.width / 2;
        float py = state.player.y - state.worldOffsetY + state.player.height / 2;
        float radius = 650f;

        canvas.save();
        maskPath.reset();
        maskPath.addRect(0, 0, width, height, Path.Direction.CW);
        maskPath.addCircle(px, py, radius, Path.Direction.CCW);
        
        maskPaint.setAlpha(245);
        canvas.drawPath(maskPath, maskPaint);
        
        RadialGradient gradient = new RadialGradient(px, py, radius + 150,
                new int[]{Color.TRANSPARENT, Color.TRANSPARENT, Color.BLACK},
                new float[]{0f, 0.7f, 1f}, Shader.TileMode.CLAMP);
        maskPaint.setShader(gradient);
        maskPaint.setAlpha(255);
        canvas.drawCircle(px, py, radius + 150, maskPaint);
        maskPaint.setShader(null);
        
        canvas.restore();
    }

    @Override
    public void spawnExtraObstacles(AmazingBrickState state, float nextGateY, float spacing, int currentThemeColor) {
    }

    @Override
    public void onPhysicsUpdate(AmazingBrickState state) {
    }

    @Override
    public String getName() {
        return "DARK MODE";
    }

    @Override
    public String getDescription() {
        return "Spotlight challenge mode";
    }

    @Override
    public int getPrimaryColor() {
        return 0xFFFFD700; // Gold
    }
}


