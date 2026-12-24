package com.laki.keyboard.games.dialog.effects;

import java.util.Random;

final class Particle {
    float x;
    float y;
    float size;
    float speed;
    float drift;
    float alpha;

    Particle(Random random) {
        reset(random, true);
    }

    void reset(Random random, boolean randomY) {
        x = random.nextFloat();
        y = randomY ? random.nextFloat() : 1.1f;
        size = 1 + random.nextFloat() * 3;
        speed = 0.001f + random.nextFloat() * 0.004f;
        drift = (random.nextFloat() - 0.5f) * 0.0015f;
        alpha = 0.1f + random.nextFloat() * 0.6f;
    }

    void update(Random random) {
        y -= speed;
        x += drift;
        if (x < -0.05f) {
            x = 1.05f;
        } else if (x > 1.05f) {
            x = -0.05f;
        }
        if (y < -0.1f) {
            reset(random, false);
        }
    }
}
