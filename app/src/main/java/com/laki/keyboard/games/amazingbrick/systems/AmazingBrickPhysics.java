package com.laki.keyboard.games.amazingbrick.systems;

import com.laki.keyboard.games.amazingbrick.model.AmazingBrickObstacle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickParticle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickPlayer;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import java.util.Iterator;
import java.util.Random;

public class AmazingBrickPhysics {
    // Forgiving hitbox (8f matches the visual diamond shape better)
    private static final float COLLISION_TOLERANCE = 10f; 
    private final Random random = new Random();
    private int screenWidth, screenHeight;
    private final AmazingBrickObstacleManager obstacleManager = new AmazingBrickObstacleManager();

    public void setScreenSize(int width, int height) {
        this.screenWidth = width;
        this.screenHeight = height;
        this.obstacleManager.setScreenSize(width, height);
    }

    public void update(AmazingBrickState state, float dt) {
        if (state.status == AmazingBrickState.Status.MENU) return;

        if (state.status != AmazingBrickState.Status.PLAYING) {
            updateVisualsOnly(state);
            if (state.status == AmazingBrickState.Status.START && screenWidth > 0) {
                obstacleManager.update(state);
            }
            return;
        }

        // Apply Mode-Specific Physics (e.g., Windy Valley drift)
        state.gameMode.onPhysicsUpdate(state);

        AmazingBrickPlayer player = state.player;
        player.update();
        player.handleBounds(screenWidth);

        // Game Over (Fall off)
        if (player.y - state.worldOffsetY > screenHeight + 300) {
            triggerGameOver(state);
        }

        // Smooth Camera Follow
        float targetY = player.y - screenHeight * 0.52f;
        if (targetY < state.targetWorldOffsetY) {
            state.targetWorldOffsetY = targetY;
        }
        state.worldOffsetY += (state.targetWorldOffsetY - state.worldOffsetY) * 0.18f;

        updateVisualsOnly(state);
        obstacleManager.update(state); 
        checkCollisions(state);
    }

    private void updateVisualsOnly(AmazingBrickState state) {
        Iterator<AmazingBrickParticle> partIt = state.particles.iterator();
        while (partIt.hasNext()) {
            AmazingBrickParticle p = partIt.next();
            p.x += p.vx;
            p.y += p.vy;
            p.life -= 0.03f;
            if (p.life <= 0) partIt.remove();
        }
        if (state.screenShake > 0) state.screenShake *= 0.82f;
    }

    private void checkCollisions(AmazingBrickState state) {
        AmazingBrickPlayer player = state.player;
        float px = player.x + COLLISION_TOLERANCE;
        float py = player.y + COLLISION_TOLERANCE;
        float pw = player.width - COLLISION_TOLERANCE * 2;
        float ph = player.height - COLLISION_TOLERANCE * 2;

        for (AmazingBrickObstacle obs : state.obstacles) {
            if (py < obs.y + obs.height && py + ph > obs.y) {
                if (obs.type == AmazingBrickObstacle.Type.GATE) {
                    if (px < obs.gapX || px + pw > obs.gapX + obs.gapWidth) {
                        triggerGameOver(state);
                        return;
                    }
                } else {
                    if (px + pw > obs.x && px < obs.x + obs.width) {
                        triggerGameOver(state);
                        return;
                    }
                }
                
                if (obs.type == AmazingBrickObstacle.Type.GATE && !obs.scored && py + ph/2 < obs.y + obs.height) {
                    obs.scored = true;
                    state.score++;
                }
            }
        }
    }

    public void jump(AmazingBrickState state, boolean left) {
        if (state.status == AmazingBrickState.Status.START) {
            state.status = AmazingBrickState.Status.PLAYING;
            state.startTime = System.currentTimeMillis();
        }
        
        if (state.status == AmazingBrickState.Status.PLAYING) {
            state.player.jump(left);
            createExplosion(state, state.player.x + state.player.width/2, state.player.y + state.player.height, 0x55AAAAAA, 3);
        }
    }

    private void triggerGameOver(AmazingBrickState state) {
        state.status = AmazingBrickState.Status.GAME_OVER;
        state.screenShake = 15;
        createExplosion(state, state.player.x + state.player.width/2, state.player.y + state.player.height/2, 0xFFFF4444, 20);
    }

    private void createExplosion(AmazingBrickState state, float x, float y, int color, int count) {
        for (int i = 0; i < count; i++) {
            float vx = (random.nextFloat() - 0.5f) * 12f;
            float vy = (random.nextFloat() - 0.5f) * 12f;
            state.particles.add(new AmazingBrickParticle(x, y, vx, vy, 1.0f, 4 + random.nextFloat() * 6, color));
        }
    }
}


