package com.laki.keyboard.ai.neural.config;

import android.content.Context;

public final class NeuralFeatureFlags {
    private NeuralFeatureFlags() {}

    public static final String KEY_ENABLE_NEURAL_AI = "neural_ai_enabled";
    public static final boolean DEFAULT_ENABLE_NEURAL_AI = true;

    public static boolean isNeuralEnabled(Context context) {
        return true;
    }

    public static void setNeuralEnabled(Context context, boolean enabled) {
        // Neural is now built-in and always enabled by default.
        // Intentionally no-op to keep backward compatibility with older call-sites.
    }
}
