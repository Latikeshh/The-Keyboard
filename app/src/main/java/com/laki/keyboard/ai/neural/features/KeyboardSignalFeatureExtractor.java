package com.laki.keyboard.ai.neural.features;

import com.laki.keyboard.ai.engine.KeyboardProximity;
import com.laki.keyboard.ai.neural.model.NeuralInput;

public class KeyboardSignalFeatureExtractor {
    public double firstCharNeighborSignal(NeuralInput input) {
        if (input.typedWord == null || input.candidateWord == null
                || input.typedWord.isEmpty() || input.candidateWord.isEmpty()) {
            return 0.0;
        }
        char typed = Character.toLowerCase(input.typedWord.charAt(0));
        char cand = Character.toLowerCase(input.candidateWord.charAt(0));
        if (typed == cand) return 1.0;
        String neighbors = KeyboardProximity.getNeighbors(typed);
        return neighbors != null && neighbors.indexOf(cand) >= 0 ? 0.8 : 0.0;
    }
}

