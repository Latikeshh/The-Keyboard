package com.laki.keyboard.ai.neural.ranking;

import com.laki.keyboard.ai.suggestions.SuggestionScorer;

public class NeuralSuggestionCandidate {
    public final SuggestionScorer.ScoredSuggestion source;
    public final double neuralScore;
    public final double finalScore;

    public NeuralSuggestionCandidate(SuggestionScorer.ScoredSuggestion source, double neuralScore, double finalScore) {
        this.source = source;
        this.neuralScore = neuralScore;
        this.finalScore = finalScore;
    }
}

