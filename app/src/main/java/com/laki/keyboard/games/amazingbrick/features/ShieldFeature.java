package com.laki.keyboard.games.amazingbrick.features;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.laki.keyboard.games.amazingbrick.activity.AmazingBrickActivity;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickParticle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import com.laki.keyboard.ui.components.LakiText;

import java.util.Random;

/**
 * Shield Logic: Professional level design with shield shape and player size.
 */
public class ShieldFeature {
    private final AmazingBrickActivity activity;
    private final AmazingBrickState state;
    private final FrameLayout root;
    private final Random random = new Random();
    
    private boolean hasShield = false;
    private boolean wasPlaying = false;
    private ShieldView shieldView;

    // Shield Item (The pickup in the world)
    private float itemX, itemY;
    private boolean itemActive = false;
    private float itemPulse = 0;
    private float lastSpawnScore = 0;

    public ShieldFeature(AmazingBrickActivity activity, AmazingBrickState state, FrameLayout root) {
        this.activity = activity;
        this.state = state;
        this.root = root;
        
        setupShieldView();
    }

    private void setupShieldView() {
        activity.runOnUiThread(() -> {
            shieldView = new ShieldView(activity);
            root.addView(shieldView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        });
    }

    public void update() {
        if (state.status == AmazingBrickState.Status.START) {
            hasShield = false; 
            wasPlaying = false;
            itemActive = false;
            lastSpawnScore = 0;
        }

        if (state.status == AmazingBrickState.Status.PLAYING) {
            wasPlaying = true;
            updateItemLogic();
        }

        if (wasPlaying && state.status == AmazingBrickState.Status.GAME_OVER && hasShield) {
            if (state.player.y - state.worldOffsetY < root.getHeight()) {
                activateShieldEffect();
            }
        }

        if (shieldView != null) {
            shieldView.postInvalidate();
        }
    }

    private void updateItemLogic() {
        // Extremely Rare Spawning
        if (!hasShield && !itemActive && state.score >= 40 && state.score > lastSpawnScore + 40 + random.nextInt(60)) {
            if (random.nextInt(600) == 0) {
                spawnShieldItem();
                lastSpawnScore = state.score;
            }
        }

        if (itemActive) {
            itemPulse += 0.08f;
            float drawY = itemY - state.worldOffsetY;
            float px = state.player.x + state.player.width/2;
            float py = state.player.y + state.player.height/2;
            float dist = (float) Math.sqrt(Math.pow(px - itemX, 2) + Math.pow(py - itemY, 2));
            
            if (dist < state.player.width * 1.5f) {
                collectShield();
            }

            if (drawY > root.getHeight() + 300) {
                itemActive = false;
            }
        }
    }

    private void spawnShieldItem() {
        itemActive = true;
        itemY = state.player.y - root.getHeight() * 1.8f;
        itemX = 150 + random.nextFloat() * (root.getWidth() - 300);
    }

    private void collectShield() {
        itemActive = false;
        hasShield = true;
        state.screenShake = 20;
        
        for (int i = 0; i < 30; i++) {
            float vx = (random.nextFloat() - 0.5f) * 20f;
            float vy = (random.nextFloat() - 0.5f) * 20f;
            state.particles.add(new AmazingBrickParticle(itemX, itemY, vx, vy, 1.2f, 12, 0xFF00E5FF));
        }
        
        activity.runOnUiThread(() -> {
            TextView tv = LakiText.header(activity, "DIVINE SHIELD!");
            tv.setTextColor(0xFF00E5FF);
            tv.setShadowLayer(20, 0, 0, 0xAA00E5FF);
            
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.CENTER_HORIZONTAL;
            lp.topMargin = root.getHeight() / 4;
            root.addView(tv, lp);

            tv.setAlpha(0);
            tv.setScaleX(0.2f);
            tv.animate().alpha(1).scaleX(1.2f).translationY(-100).setDuration(800)
                    .withEndAction(() -> {
                        tv.animate().alpha(0).setStartDelay(1000).setDuration(500)
                                .withEndAction(() -> root.removeView(tv)).start();
                    }).start();
        });
    }

    private void activateShieldEffect() {
        hasShield = false;
        state.status = AmazingBrickState.Status.PLAYING;
        state.screenShake = 50;
        state.player.vy = -20;
        state.player.vx = (state.player.vx > 0 ? -1 : 1) * 12;

        activity.runOnUiThread(() -> {
            TextView tv = LakiText.body(activity, "SHIELD BROKEN!");
            tv.setTextColor(Color.WHITE);
            tv.setShadowLayer(15, 0, 0, 0xFF00E5FF);
            
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.CENTER;
            root.addView(tv, lp);

            tv.animate().alpha(0).scaleX(3).scaleY(3).setDuration(1200)
                    .withEndAction(() -> root.removeView(tv)).start();
        });

        for (int i = 0; i < 60; i++) {
            float vx = (random.nextFloat() - 0.5f) * 40f;
            float vy = (random.nextFloat() - 0.5f) * 40f;
            state.particles.add(new AmazingBrickParticle(
                    state.player.x + state.player.width/2,
                    state.player.y + state.player.height/2,
                    vx, vy, 2.0f, 15, 0xFF00E5FF));
        }
    }

    private class ShieldView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shieldPath = new Path();

        public ShieldView(Context context) {
            super(context);
        }

        private void updateShieldPath(float size) {
            shieldPath.reset();
            float w = size;
            float h = size * 1.2f;
            // Modern Shield Shape
            shieldPath.moveTo(0, -h/2);
            shieldPath.lineTo(w/2, -h/4);
            shieldPath.lineTo(w/2, h/4);
            shieldPath.quadTo(w/2, h/2, 0, h/2);
            shieldPath.quadTo(-w/2, h/2, -w/2, h/4);
            shieldPath.lineTo(-w/2, -h/4);
            shieldPath.close();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (itemActive && state.status == AmazingBrickState.Status.PLAYING) {
                drawShieldItem(canvas);
            }

            if (hasShield && state.status == AmazingBrickState.Status.PLAYING) {
                drawActiveShield(canvas);
            }
        }

        private void drawShieldItem(Canvas canvas) {
            float drawY = itemY - state.worldOffsetY;
            canvas.save();
            canvas.translate(itemX, drawY);
            float pulse = (float) Math.sin(itemPulse);
            
            updateShieldPath(state.player.width * 0.8f);
            
            // Outer Glow
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new RadialGradient(0, 0, 60, 0xAA00E5FF, 0x0000E5FF, Shader.TileMode.CLAMP));
            canvas.drawCircle(0, 0, 60 + pulse * 10, paint);
            paint.setShader(null);

            // Shield Frame
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(5);
            paint.setColor(0xFF00E5FF);
            canvas.drawPath(shieldPath, paint);

            // Inner Core
            paint.setStyle(Paint.Style.FILL);
            paint.setAlpha(150 + (int)(50 * pulse));
            canvas.drawPath(shieldPath, paint);
            
            canvas.restore();
        }

        private void drawActiveShield(Canvas canvas) {
            float cx = state.player.x + state.player.width / 2;
            float cy = state.player.y - state.worldOffsetY + state.player.height / 2;
            long time = System.currentTimeMillis();

            canvas.save();
            canvas.translate(cx, cy);
            
            // Size matches player size
            updateShieldPath(state.player.width * 1.5f);
            
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(0xFF00E5FF);
            
            // Outer Shield Line
            paint.setStrokeWidth(4);
            paint.setAlpha(180 + (int)(40 * Math.sin(time/200.0)));
            canvas.drawPath(shieldPath, paint);
            
            // Scanning line effect
            paint.setStrokeWidth(2);
            paint.setAlpha(100);
            float scanY = (float) (Math.sin(time/300.0) * state.player.height);
            canvas.clipPath(shieldPath);
            canvas.drawLine(-state.player.width, scanY, state.player.width, scanY, paint);
            
            // Inner glow fill
            paint.setStyle(Paint.Style.FILL);
            paint.setAlpha(40 + (int)(20 * Math.sin(time/400.0)));
            canvas.drawPath(shieldPath, paint);
            
            canvas.restore();
        }
    }
}


