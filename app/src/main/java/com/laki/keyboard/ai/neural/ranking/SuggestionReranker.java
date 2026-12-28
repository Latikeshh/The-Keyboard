package com.laki.keyboard.ai.neural.ranking;

import com.laki.keyboard.ai.neural.inference.LightweightNeuralInferenceEngine;
import com.laki.keyboard.ai.neural.inference.NeuralWeightSet;
import com.laki.keyboard.ai.neural.model.NeuralInput;
import com.laki.keyboard.ai.suggestions.SuggestionScorer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SuggestionReranker {
    private final LightweightNeuralInferenceEngine inferenceEngine = new LightweightNeuralInferenceEngine();

    public List<SuggestionScorer.ScoredSuggestion> rerank(
            String typedWord,
            List<SuggestionScorer.ScoredSuggestion> suggestions,
            int contextSize,
            String prevWord,
            String prevPrevWord,
            NeuralWeightSet weights
    ) {
        List<NeuralSuggestionCandidate> candidates = new ArrayList<>();
        for (SuggestionScorer.ScoredSuggestion s : suggestions) {
            NeuralInput input = new NeuralInput(typedWord, s.word, s.confidence, contextSize, prevWord, prevPrevWord);
            double neural = inferenceEngine.infer(input, weights).value;
            // Protect high confidence shortcut expansions from neural prefix penalty
            double finalScore = s.confidence >= 1.25 ? s.confidence : (s.confidence * 0.65) + (neural * 0.35);
            candidates.add(new NeuralSuggestionCandidate(s, neural, finalScore));
        }

        candidates.sort(Comparator.comparingDouble((NeuralSuggestionCandidate c) -> c.finalScore).reversed());

        List<SuggestionScorer.ScoredSuggestion> reranked = new ArrayList<>();
        for (NeuralSuggestionCandidate c : candidates) {
            if (c.finalScore < 0.12) {
                continue;
            }
            SuggestionScorer.ScoredSuggestion updated = new SuggestionScorer.ScoredSuggestion(
                    c.source.word,
                    c.finalScore,
                    c.source.shouldAutoCorrect
            );
            reranked.add(updated);
        }
        return reranked;
    }
}
