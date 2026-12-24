package com.laki.keyboard.ai.neural.model;

public class NeuralInput {
    public final String typedWord;
    public final String candidateWord;
    public final double baseConfidence;
    public final int contextSize;
    public final String prevWord;
    public final String prevPrevWord;

    public NeuralInput(
            String typedWord,
            String candidateWord,
            double baseConfidence,
            int contextSize,
            String prevWord,
            String prevPrevWord
    ) {
        this.typedWord = typedWord;
        this.candidateWord = candidateWord;
        this.baseConfidence = baseConfidence;
        this.contextSize = contextSize;
        this.prevWord = prevWord;
        this.prevPrevWord = prevPrevWord;
    }
}
