package com.laki.keyboard.games.amazingbrick.systems;

import com.laki.keyboard.games.amazingbrick.model.AmazingBrickObstacle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;

import java.util.Iterator;
import java.util.Random;

public class AmazingBrickObstacleManager {
    // Basis: 1100px vertical spacing matches the original game flow
    private static final float BASE_GATE_SPACING = 1100f;
    private final Random random = new Random();
    private int screenWidth, screenHeight;
    
    // Original-like vibrant color palette
    private static final int[] COLORS = {
            0xFFFD79A8, // Vibrant Pink
            0xFFFF7675, // Soft Red/Coral
            0xFF74B9FF, // Bright Sky Blue
            0xFF55EFC4, // Mint Green
            0xFFA29BFE, // Light Purple/Lavender
            0xFFFAB1A0, // Peach/Orange
            0xFFFFEAA7, // Pale Yellow
            0xFF81ECEC  // Electric Cyan
    };

    public void setScreenSize(int width, int height) {
        this.screenWidth = width;
        this.screenHeight = height;
    }

    public void update(AmazingBrickState state) {
        // Calculate the color index for "NEW" obstacles being spawned
        int colorIndex = ((state.score / 5) + state.colorOffset) % COLORS.length;
        int currentThemeColor = COLORS[colorIndex];
        
        state.obstacleColor = currentThemeColor;

        // 1. Cleanup logic
        Iterator<AmazingBrickObstacle> it = state.obstacles.iterator();
        while (it.hasNext()) {
            AmazingBrickObstacle obs = it.next();
            if (obs.y - state.worldOffsetY > screenHeight + 600) {
                it.remove();
            }
        }

        // 2. Spawn logic
        float highestY = state.player.y - 400;
        float lastGapX = screenWidth / 2f - 90;
        float lastGapWidth = 180;

        if (!state.obstacles.isEmpty()) {
            for (int i = state.obstacles.size() - 1; i >= 0; i--) {
                AmazingBrickObstacle obs = state.obstacles.get(i);
                if (obs.type == AmazingBrickObstacle.Type.GATE) {
                    highestY = obs.y;
                    lastGapX = obs.gapX;
                    lastGapWidth = obs.gapWidth;
                    break;
                }
            }
        }
        
        // Difficulty adjustments from the current Mode
        float difficultyScale = state.gameMode.getDifficultyScale();
        float spacing = BASE_GATE_SPACING / difficultyScale;
        float gapWidth = 235f / difficultyScale;
        
        // Spawn when the highest obstacle is nearing the top buffer
        if (highestY > state.worldOffsetY - screenHeight * 1.2f) {
            float nextGateY = highestY - spacing;
            float padding = 50f;
            float gapX = padding + random.nextFloat() * (screenWidth - gapWidth - padding * 2);
            
            state.obstacles.add(AmazingBrickObstacle.createGate(nextGateY, gapX, gapWidth, 80, currentThemeColor));
            
            // Small Floating Blocks
            float blockY1 = nextGateY + spacing * 0.35f;
            float blockY2 = nextGateY + spacing * 0.7f;
            spawnBlock(state, blockY1, gapX, gapWidth, currentThemeColor);
            spawnBlock(state, blockY2, lastGapX, lastGapWidth, currentThemeColor);
            
            // Let the mode spawn its own unique obstacles (like the extra ones in Dark Mode)
            state.gameMode.spawnExtraObstacles(state, nextGateY, spacing, currentThemeColor);
        }
    }

    private void spawnBlock(AmazingBrickState state, float y, float refGapX, float refGapWidth, int color) {
        float blockSize = 65f;
        float x;
        if (random.nextBoolean()) {
            x = refGapX + random.nextFloat() * (refGapWidth - blockSize);
        } else {
            x = refGapX - 10 + random.nextFloat() * (refGapWidth - blockSize + 20);
        }
        x = Math.max(20, Math.min(screenWidth - blockSize - 20, x));
        state.obstacles.add(AmazingBrickObstacle.createBlock(y, x, blockSize, color));
    }
}


