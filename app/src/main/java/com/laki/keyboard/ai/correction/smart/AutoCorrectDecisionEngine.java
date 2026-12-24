package com.laki.keyboard.ai.correction.smart;

import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

import java.util.List;

public class AutoCorrectDecisionEngine {
    private final AutoCorrectScorer scorer = new AutoCorrectScorer();

    public String decide(String typedWord, List<SuggestItem> candidates) {
        if (!WordShapeAnalyzer.isBasicWordShape(typedWord) || candidates == null || candidates.isEmpty()) {
            return null;
        }

        List<AutoCorrectCandidate> scored = scorer.scoreAll(typedWord, candidates);
        if (scored.isEmpty()) return null;

        AutoCorrectCandidate top = scored.get(0);
        AutoCorrectCandidate second = scored.size() > 1 ? scored.get(1) : null;

        if (top.score < AutoCorrectPolicy.MIN_ACCEPT_SCORE) return null;
        if (top.editDistance > maxEditDistanceFor(typedWord)) return null;

        if (second != null) {
            double margin = top.score - second.score;
            if (margin < AutoCorrectPolicy.MIN_SCORE_MARGIN) {
                return null;
            }
        }

        return top.suggestion.equalsIgnoreCase(typedWord) ? null : top.suggestion;
    }

    public String decideLearned(String typedWord, String learnedSuggestion) {
        if (!WordShapeAnalyzer.isBasicWordShape(typedWord) || !WordShapeAnalyzer.isBasicWordShape(learnedSuggestion)) {
            return null;
        }
        if (!WordShapeAnalyzer.firstCharCompatible(typedWord, learnedSuggestion)) return null;
        if (!WordShapeAnalyzer.hasReasonableLengthDelta(typedWord, learnedSuggestion)) return null;
        return learnedSuggestion.equalsIgnoreCase(typedWord) ? null : learnedSuggestion;
    }

    private int maxEditDistanceFor(String word) {
        return word.length() <= 4
                ? AutoCorrectPolicy.MAX_EDIT_DISTANCE_SHORT
                : AutoCorrectPolicy.MAX_EDIT_DISTANCE_LONG;
    }
}
