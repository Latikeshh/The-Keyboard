package com.laki.keyboard.ai.neural.inference;

import com.laki.keyboard.ai.neural.features.BaseConfidenceFeatureExtractor;
import com.laki.keyboard.ai.neural.features.ContextSignalFeatureExtractor;
import com.laki.keyboard.ai.neural.features.KeyboardSignalFeatureExtractor;
import com.laki.keyboard.ai.neural.features.TextSimilarityFeatureExtractor;
import com.laki.keyboard.ai.neural.model.NeuralInput;
import com.laki.keyboard.ai.neural.model.NeuralScore;

public class LightweightNeuralInferenceEngine {
    private final BaseConfidenceFeatureExtractor baseExtractor = new BaseConfidenceFeatureExtractor();
    private final TextSimilarityFeatureExtractor textExtractor = new TextSimilarityFeatureExtractor();
    private final KeyboardSignalFeatureExtractor keyboardExtractor = new KeyboardSignalFeatureExtractor();
    private final ContextSignalFeatureExtractor contextExtractor = new ContextSignalFeatureExtractor();

    public NeuralScore infer(NeuralInput input, NeuralWeightSet w) {
        double z = w.bias;
        z += w.baseConfidenceWeight * baseExtractor.normalizedBase(input);
        z += w.prefixWeight * textExtractor.prefixMatch(input);
        z += w.lengthWeight * textExtractor.lengthSimilarity(input);
        z += w.keyboardWeight * keyboardExtractor.firstCharNeighborSignal(input);
        z += w.contextWeight * contextExtractor.contextSignal(input);
        return new NeuralScore(sigmoid(z));
    }

    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }
}

