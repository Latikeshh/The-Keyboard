package com.laki.keyboard.games.amazingbrick.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AmazingBrickPlayer {

    // 🎯 Tuned to match Ketchapp Amazing Brick feel

    public static final float GRAVITY = 1f;
    public static final float JUMP_VELOCITY_Y = -23.0f;
    public static final float JUMP_VELOCITY_X = 12.5f;
    public static final float MAX_FALL_SPEED = 24.0f;

    // Slight friction just to stabilize (not too slippery)
    public static final float FRICTION_X = 0.90f;

    public static final float ROTATION_SPEED = 3.5f;
    public static final float MAX_ROTATION = 35f;

    public float x, y;
    public float width, height;
    public float vx, vy;
    public float rotation;

    public List<AmazingBrickTrailPoint> trail = new ArrayList<>();

    public AmazingBrickPlayer() {
        width = 60;
        height = 60;
        reset();
    }

    public void reset() {
        x = 0;
        y = 0;
        vx = 0;
        vy = 0;
        rotation = 0;
        trail.clear();
    }

    public void update() {
        // 🔻 Strong gravity (important for tight feel)
        vy += GRAVITY;
        if (vy > MAX_FALL_SPEED) vy = MAX_FALL_SPEED;
        y += vy;

        // 🔻 Horizontal movement (minimal drift)
        x += vx;
        vx *= FRICTION_X;

        // 🔻 Rotation (same style)
        float targetRotation = vx * ROTATION_SPEED;
        if (targetRotation > MAX_ROTATION) targetRotation = MAX_ROTATION;
        if (targetRotation < -MAX_ROTATION) targetRotation = -MAX_ROTATION;
        rotation += (targetRotation - rotation) * 0.2f;

        // 🔻 Trail (unchanged)
        trail.add(new AmazingBrickTrailPoint(
                x + width / 2,
                y + height / 2,
                rotation
        ));

        Iterator<AmazingBrickTrailPoint> it = trail.iterator();
        while (it.hasNext()) {
            AmazingBrickTrailPoint tp = it.next();
            tp.life -= 0.07f;
            if (tp.life <= 0) it.remove();
        }
    }

    public void jump(boolean left) {
        // 🔥 CRITICAL: reset velocity each tap (no stacking)
        vy = JUMP_VELOCITY_Y;
        vx = left ? -JUMP_VELOCITY_X : JUMP_VELOCITY_X;
    }

    public void handleBounds(int screenWidth) {
        if (x < 0) {
            x = 0;
            vx = -vx * 0.4f;
        } else if (x + width > screenWidth) {
            x = screenWidth - width;
            vx = -vx * 0.4f;
        }
    }
}


