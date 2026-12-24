package com.laki.keyboard.games.amazingbrick.model;

import android.graphics.Color;

import com.laki.keyboard.games.amazingbrick.modes.GameMode;
import com.laki.keyboard.games.amazingbrick.modes.NormalMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AmazingBrickState {
    public enum Status { MENU, START, PLAYING, GAME_OVER }

    public AmazingBrickPlayer player;
    
    public int score;
    public int highscore;
    public Status status;
    public GameMode gameMode = new NormalMode();
    public int playerColor = Color.BLACK;
    public int obstacleColor = 0xFFFD79A8; 
    public int colorOffset = 0; 
    
    public List<AmazingBrickObstacle> obstacles;
    public float worldOffsetY;
    public float targetWorldOffsetY;
    
    // Juice & Effects
    public float screenShake = 0;
    public List<AmazingBrickParticle> particles = new ArrayList<>();
    public float difficultyScale = 1.0f;
    public long startTime;

    public AmazingBrickState() {
        player = new AmazingBrickPlayer();
        status = Status.MENU;
        reset();
    }

    public void reset() {
        player.reset();
        score = 0;
        
        // Randomize start color palette (8 colors in ObstacleManager)
        colorOffset = new Random().nextInt(8);
        
        // Keep highscore and status if it's already set to MENU
        if (status == Status.GAME_OVER) {
             status = Status.START;
        }
        obstacles = new ArrayList<>();
        particles = new ArrayList<>();
        worldOffsetY = 0;
        targetWorldOffsetY = 0;
        screenShake = 0;
        difficultyScale = gameMode.getDifficultyScale();
        startTime = System.currentTimeMillis();
    }
}


