package com.laki.keyboard.ai.neural.ranking;

import com.laki.keyboard.ai.neural.inference.LightweightNeuralInferenceEngine;
import com.laki.keyboard.ai.neural.inference.NeuralWeightSet;
import com.laki.keyboard.ai.neural.model.NeuralInput;

public class AutoCorrectionReranker {
    private final LightweightNeuralInferenceEngine inferenceEngine = new LightweightNeuralInferenceEngine();

    public double score(String typedWord, String suggestion, double baseScore, int contextSize, NeuralWeightSet weights) {
        NeuralInput input = new NeuralInput(typedWord, suggestion, baseScore, contextSize, "", "");
        return inferenceEngine.infer(input, weights).value;
    }
}
