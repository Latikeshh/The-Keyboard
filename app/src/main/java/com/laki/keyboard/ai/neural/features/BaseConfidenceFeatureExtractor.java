package com.laki.keyboard.ai.neural.features;

import com.laki.keyboard.ai.neural.model.NeuralInput;

public class BaseConfidenceFeatureExtractor {
    public double normalizedBase(NeuralInput input) {
        return Math.max(0.0, Math.min(1.0, input.baseConfidence));
    }
}

