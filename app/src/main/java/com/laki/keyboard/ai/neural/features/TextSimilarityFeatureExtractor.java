package com.laki.keyboard.ai.neural.features;

import com.laki.keyboard.ai.neural.model.NeuralInput;

public class TextSimilarityFeatureExtractor {
    public double prefixMatch(NeuralInput input) {
        String a = input.typedWord == null ? "" : input.typedWord.toLowerCase();
        String b = input.candidateWord == null ? "" : input.candidateWord.toLowerCase();
        int len = Math.min(a.length(), b.length());
        int common = 0;
        for (int i = 0; i < len; i++) {
            if (a.charAt(i) == b.charAt(i)) common++;
            else break;
        }
        return len == 0 ? 0.0 : ((double) common / (double) len);
    }

    public double lengthSimilarity(NeuralInput input) {
        String a = input.typedWord == null ? "" : input.typedWord;
        String b = input.candidateWord == null ? "" : input.candidateWord;
        int max = Math.max(a.length(), b.length());
        if (max == 0) return 0.0;
        int delta = Math.abs(a.length() - b.length());
        return 1.0 - ((double) delta / (double) max);
    }
}

