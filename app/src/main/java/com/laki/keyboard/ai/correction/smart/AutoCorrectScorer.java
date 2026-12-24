package com.laki.keyboard.ai.correction.smart;

import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AutoCorrectScorer {
    public List<AutoCorrectCandidate> scoreAll(String typedWord, List<SuggestItem> suggestions) {
        List<AutoCorrectCandidate> out = new ArrayList<>();
        if (typedWord == null || suggestions == null) return out;

        for (SuggestItem item : suggestions) {
            String s = item.getSuggestion() == null ? "" : item.getSuggestion().toLowerCase();
            if (!WordShapeAnalyzer.isBasicWordShape(s)) continue;
            if (!WordShapeAnalyzer.hasReasonableLengthDelta(typedWord, s)) continue;
            if (!WordShapeAnalyzer.firstCharCompatible(typedWord, s)) continue;

            int dist = item.getEditDistance();
            double freq = item.getFrequencyOfSuggestionInDict();
            double score = scoreOne(typedWord, s, dist, freq);
            out.add(new AutoCorrectCandidate(s, dist, freq, score));
        }

        out.sort(Comparator.comparingDouble((AutoCorrectCandidate c) -> c.score).reversed());
        return out;
    }

    private double scoreOne(String typedWord, String suggestion, int editDistance, double frequency) {
        double distanceScore = 1.0 - ((double) editDistance / Math.max(typedWord.length(), suggestion.length()));
        double frequencyScore = Math.min(1.0, Math.log10(frequency + 1.0) / 3.0);
        double transpositionBonus = WordShapeAnalyzer.isAdjacentTransposition(typedWord, suggestion) ? 0.18 : 0.0;
        double exactStartBonus = typedWord.charAt(0) == suggestion.charAt(0) ? 0.05 : 0.0;

        double score = (distanceScore * 0.62) + (frequencyScore * 0.33) + transpositionBonus + exactStartBonus;
        if (editDistance == 0) {
            score = -1.0; // never auto-correct exact word
        }
        return Math.min(1.0, score);
    }
}

