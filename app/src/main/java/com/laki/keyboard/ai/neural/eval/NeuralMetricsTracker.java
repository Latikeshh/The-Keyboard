package com.laki.keyboard.ai.neural.eval;

public class NeuralMetricsTracker {
    private int rerankCount = 0;

    public void onRerank() {
        rerankCount++;
    }

    public int getRerankCount() {
        return rerankCount;
    }
}

