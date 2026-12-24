package com.laki.keyboard.games.dialog.effects;

import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class ParticleSystem {
    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int accentColor;
    private final float dp;

    public ParticleSystem(int count, int accentColor, float dp) {
        this.accentColor = accentColor;
        this.dp = dp;
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(random));
        }
    }

    public void update() {
        for (Particle particle : particles) {
            particle.update(random);
        }
    }

    public void draw(Canvas canvas, float width, float height, float introProgress) {
        for (Particle particle : particles) {
            particlePaint.setColor(accentColor);
            particlePaint.setAlpha((int) (particle.alpha * 255 * introProgress));
            canvas.drawCircle(particle.x * width, particle.y * height, particle.size * dp, particlePaint);
        }
    }
}
