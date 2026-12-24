package com.laki.keyboard.games.amazingbrick.effects;

import android.graphics.Color;
import java.util.Random;

public class FloatingBrick {
    public float x, y, size, vx, vy, rotation, rotSpeed;
    public int color;
    private final Random random = new Random();
    private static final int[] COLORS = {
            Color.BLACK, Color.RED, Color.GREEN, Color.BLUE, Color.MAGENTA, Color.CYAN
    };

    public FloatingBrick() {
        reset(true);
    }

    public void reset(boolean initial) {
        size = 40 + random.nextFloat() * 60;
        x = random.nextFloat() * 1000;
        y = initial ? random.nextFloat() * 2000 : -size;
        vx = (random.nextFloat() - 0.5f) * 2;
        vy = 1 + random.nextFloat() * 3;
        rotation = random.nextFloat() * 360;
        rotSpeed = (random.nextFloat() - 0.5f) * 4;
        color = COLORS[random.nextInt(COLORS.length)];
    }

    public void update(int w, int h) {
        y += vy;
        x += vx;
        rotation += rotSpeed;
        if (y > h) reset(false);
        if (x < -size) x = w;
        if (x > w) x = -size;
    }
}


