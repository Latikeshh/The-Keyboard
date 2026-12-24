package com.laki.keyboard.ai.neural.features;

import com.laki.keyboard.ai.neural.model.NeuralInput;

public class ContextSignalFeatureExtractor {
    public double contextSignal(NeuralInput input) {
        if (input.contextSize <= 0) return 0.0;

        double base = Math.min(0.55, input.contextSize / 6.0);
        String candidate = input.candidateWord == null ? "" : input.candidateWord.toLowerCase();
        String prev = input.prevWord == null ? "" : input.prevWord.toLowerCase();
        String prevPrev = input.prevPrevWord == null ? "" : input.prevPrevWord.toLowerCase();

        if (!prev.isEmpty()) {
            if (candidate.equals(prev)) base -= 0.12; // avoid duplicate word spam unless needed
            if (sharesBigramShape(prev, candidate)) base += 0.18;
        }
        if (!prevPrev.isEmpty() && sharesBigramShape(prevPrev, candidate)) {
            base += 0.08;
        }
        return Math.max(0.0, Math.min(1.0, base));
    }

    private boolean sharesBigramShape(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return false;
        if (a.charAt(a.length() - 1) == b.charAt(0)) return true;
        return (a.length() >= 2 && b.length() >= 2
                && a.substring(a.length() - 2).equals(b.substring(0, 2)));
    }
}
