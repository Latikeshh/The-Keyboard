package com.laki.keyboard.games.amazingbrick.engine;

import android.os.Handler;
import android.os.Looper;

import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import com.laki.keyboard.games.amazingbrick.systems.AmazingBrickPhysics;

public class AmazingBrickEngine {
    private static final int FPS = 60;
    private static final long FRAME_TIME = 1000 / FPS;

    private final AmazingBrickState state;
    private final AmazingBrickPhysics physics;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable loopRunnable;
    private boolean isRunning = false;
    private OnGameEventListener listener;

    public interface OnGameEventListener {
        void onUpdate();
        void onGameOver(int score);
    }

    public AmazingBrickEngine(AmazingBrickState state, AmazingBrickPhysics physics) {
        this.state = state;
        this.physics = physics;
        this.loopRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    update();
                    if (listener != null) listener.onUpdate();
                    handler.postDelayed(this, FRAME_TIME);
                }
            }
        };
    }

    public void setOnGameEventListener(OnGameEventListener listener) {
        this.listener = listener;
    }

    public void start() {
        if (!isRunning) {
            isRunning = true;
            handler.post(loopRunnable);
        }
    }

    public void stop() {
        isRunning = false;
        handler.removeCallbacks(loopRunnable);
    }

    private void update() {
        AmazingBrickState.Status prevStatus = state.status;
        
        // Always update physics to handle movement and particles.
        // The physics update now internally delegates obstacle management.
        physics.update(state, 1.0f);
        
        // Check if status transitioned to GAME_OVER during the update
        if (prevStatus == AmazingBrickState.Status.PLAYING && state.status == AmazingBrickState.Status.GAME_OVER) {
            if (listener != null) listener.onGameOver(state.score);
        }
    }

    public void onTap(float x, int screenWidth) {
        if (state.status == AmazingBrickState.Status.GAME_OVER) return;
        
        boolean left = x < screenWidth / 2f;
        physics.jump(state, left);
    }
}


