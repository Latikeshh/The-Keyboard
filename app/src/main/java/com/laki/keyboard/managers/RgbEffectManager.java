package com.laki.keyboard.managers;

import android.graphics.Color;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;

public class RgbEffectManager {
    private static RgbEffectManager instance;
    private float hueOffset = 0;
    private boolean isEnabled = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable animationRunnable = new Runnable() {
        @Override
        public void run() {
            if (isEnabled) {
                hueOffset = (hueOffset + 2) % 360;
                if (listener != null) listener.onUpdate();
                handler.postDelayed(this, 16);
            }
        }
    };

    public interface RgbUpdateListener {
        void onUpdate();
    }

    private RgbUpdateListener listener;

    private RgbEffectManager() {}

    public static RgbEffectManager getInstance() {
        if (instance == null) instance = new RgbEffectManager();
        return instance;
    }

    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
        if (enabled) {
            handler.removeCallbacks(animationRunnable);
            handler.post(animationRunnable);
        } else {
            handler.removeCallbacks(animationRunnable);
        }
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setListener(RgbUpdateListener listener) {
        this.listener = listener;
    }

    public int getColorForKey(RectF bounds) {
        float hue = (hueOffset + (bounds.left * 0.1f) + (bounds.top * 0.2f)) % 360;
        return Color.HSVToColor(new float[]{hue, 0.8f, 1.0f});
    }

    public float getHueOffset() {
        return hueOffset;
    }
}
