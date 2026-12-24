package com.laki.keyboard.ai.neural.storage;

import android.content.Context;

import com.laki.keyboard.ai.neural.inference.NeuralWeightSet;
import com.laki.keyboard.managers.OverallShared;

public class NeuralProfileStore {
    private static final String KEY_SCALE = "neural_weight_scale";

    public NeuralWeightSet load(Context context) {
        NeuralWeightSet set = new NeuralWeightSet();
        if (context == null) return set;
        float scale = OverallShared.getInstance(context).getInt(KEY_SCALE, 100) / 100f;
        if (scale < 0.5f) scale = 0.5f;
        if (scale > 1.5f) scale = 1.5f;
        set.baseConfidenceWeight *= scale;
        set.prefixWeight *= scale;
        set.lengthWeight *= scale;
        set.keyboardWeight *= scale;
        set.contextWeight *= scale;
        return set;
    }
}

