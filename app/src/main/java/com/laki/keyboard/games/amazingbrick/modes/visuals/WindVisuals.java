package com.laki.keyboard.games.amazingbrick.modes.visuals;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

import com.laki.keyboard.utils.ui.PaintUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WindVisuals {
    private static class WindStreak {
        float x, y, width, length, speed;
        int alpha;
        Path path = new Path();
    }

    private static class AirParticle {
        float x, y, size, speed, vx, vy;
        int alpha;
    }

    private final List<WindStreak> streaks = new ArrayList<>();
    private final List<AirParticle> particles = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final Path hudPath = new Path();

    public WindVisuals() {
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void update(int width, int height, boolean windRight) {
        float windDir = windRight ? 1 : -1;

        // 1. Manage Wind Streaks (The long "air currents")
        if (streaks.size() < 12 && random.nextInt(5) == 0) {
            WindStreak s = new WindStreak();
            s.y = random.nextFloat() * height;
            s.length = 200 + random.nextFloat() * 400;
            s.width = 2 + random.nextFloat() * 4;
            s.speed = (10 + random.nextFloat() * 15);
            s.alpha = 15 + random.nextInt(35);
            s.x = windRight ? -s.length : width;
            streaks.add(s);
        }

        for (int i = streaks.size() - 1; i >= 0; i--) {
            WindStreak s = streaks.get(i);
            s.x += s.speed * windDir;
            if (windRight ? s.x > width : s.x + s.length < 0) {
                streaks.remove(i);
            }
        }

        // 2. Manage Air Particles (Micro-dust/leaves)
        if (particles.size() < 40 && random.nextInt(2) == 0) {
            AirParticle p = new AirParticle();
            p.x = random.nextFloat() * width;
            p.y = -100 - random.nextFloat() * 200; // Spawn above or around
            p.size = 2 + random.nextFloat() * 4;
            p.vx = (5 + random.nextFloat() * 10) * windDir;
            p.vy = 2 + random.nextFloat() * 5;
            p.alpha = 40 + random.nextInt(100);
            particles.add(p);
        }

        for (int i = particles.size() - 1; i >= 0; i--) {
            AirParticle p = particles.get(i);
            p.x += p.vx;
            p.y += p.vy;
            if (p.y > height + 100 || p.x < -100 || p.x > width + 100) {
                particles.remove(i);
            }
        }
    }

    public void draw(Canvas canvas, int width, int height, boolean windRight) {
        // 1. Draw Wind Streaks with Gradient Fades
        PaintUtils.setupStrokePaint(null, paint, 0xFF03A9F4, 1f);
        for (WindStreak s : streaks) {
            paint.setStrokeWidth(s.width);
            
            // Create a local gradient for each streak so it "tapers" off
            LinearGradient grad = new LinearGradient(s.x, s.y, s.x + s.length, s.y,
                    new int[]{Color.TRANSPARENT, Color.argb(s.alpha, 3, 169, 244), Color.TRANSPARENT},
                    null, Shader.TileMode.CLAMP);
            paint.setShader(grad);
            canvas.drawLine(s.x, s.y, s.x + s.length, s.y, paint);
        }
        paint.setShader(null);

        // 2. Draw Air Particles
        PaintUtils.setupFillPaint(paint, 0xFF03A9F4);
        for (AirParticle p : particles) {
            paint.setAlpha(p.alpha);
            canvas.drawCircle(p.x, p.y, p.size, paint);
        }

        // 3. Next-Gen Minimal Directional HUD
        drawModernHUD(canvas, width, windRight);
    }

    private void drawModernHUD(Canvas canvas, int width, boolean windRight) {
        float cx = width / 2f;
        float cy = 140f;
        long time = System.currentTimeMillis();

        // Ultra-smooth easing loop
        float t = (time % 2000) / 2000f;
        
        PaintUtils.setupStrokePaint(null, paint, 0xFF03A9F4, 5f);

        float spacing = 60f;
        int count = 4;

        for (int i = 0; i < count; i++) {
            float progress = (t + (float) i / count) % 1.0f;
            
            // Smooth sine fade for "breathing" effect
            int alpha = (int) (200 * Math.sin(progress * Math.PI));
            paint.setAlpha(Math.max(0, alpha));

            // Dynamic scaling and movement
            float xOffset = (progress - 0.5f) * spacing * 3f;
            float x = cx + xOffset * (windRight ? 1 : -1);
            float scale = 0.8f + (float) Math.sin(progress * Math.PI) * 0.4f;

            drawRefinedChevron(canvas, x, cy, 12 * scale, windRight);
        }
        paint.setAlpha(255);
    }

    private void drawRefinedChevron(Canvas canvas, float x, float y, float size, boolean right) {
        hudPath.reset();
        if (right) {
            hudPath.moveTo(x - size, y - size * 0.7f);
            hudPath.lineTo(x, y);
            hudPath.lineTo(x - size, y + size * 0.7f);
        } else {
            hudPath.moveTo(x + size, y - size * 0.7f);
            hudPath.lineTo(x, y);
            hudPath.lineTo(x + size, y + size * 0.7f);
        }
        canvas.drawPath(hudPath, paint);
    }
}


