package com.laki.keyboard.ai.neural.core;

import android.content.Context;

import com.laki.keyboard.ai.neural.config.NeuralFeatureFlags;

public final class NeuralToggle {
    private NeuralToggle() {}

    public static boolean isEnabled(Context context) {
        return NeuralFeatureFlags.isNeuralEnabled(context);
    }

    public static void setEnabled(Context context, boolean enabled) {
        NeuralFeatureFlags.setNeuralEnabled(context, enabled);
    }
}

