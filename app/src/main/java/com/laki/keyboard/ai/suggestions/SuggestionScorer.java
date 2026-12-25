package com.laki.keyboard.ai.suggestions;

import com.laki.keyboard.ai.engine.KeyboardProximity;
import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;
import java.util.ArrayList;
import java.util.List;

/**
 * Calculates confidence scores for suggestions and decides on auto-correction.
 */
public class SuggestionScorer {

    public static class ScoredSuggestion {
        public final String word;
        public double confidence;
        public final boolean shouldAutoCorrect;

        public ScoredSuggestion(String word, double confidence, boolean shouldAutoCorrect) {
            this.word = word;
            this.confidence = confidence;
            this.shouldAutoCorrect = shouldAutoCorrect;
        }
    }

    /**
     * Scores suggestions based on frequency, edit distance, and context.
     * @param items SymSpell suggest items
     * @param typedWord The word exactly as typed by user
     * @return List of scored suggestions
     */
    public List<ScoredSuggestion> score(List<SuggestItem> items, String typedWord) {
        List<ScoredSuggestion> scored = new ArrayList<>();
        if (items == null || items.isEmpty()) return scored;

        SuggestItem topItem = items.get(0);
        
        for (SuggestItem item : items) {
            double confidence = calculateConfidence(item, typedWord);
            
            // Logic: Auto-correct if confidence is high and it's much better than what's typed
            boolean autoCorrect = false;
            if (item.getEditDistance() > 0 && item.getEditDistance() <= 2) {
                // If it's a proximity-based fix or phonetic fix, we give it higher priority for auto-correct
                if (item == topItem && confidence > 0.80) {
                    autoCorrect = true;
                }
            } else if (item.getEditDistance() == 0) {
                // Word is already correct
                autoCorrect = false;
            }

            scored.add(new ScoredSuggestion(item.getSuggestion(), confidence, autoCorrect));
        }
        return scored;
    }

    private double calculateConfidence(SuggestItem item, String typedWord) {
        String suggestion = item.getSuggestion() == null ? "" : item.getSuggestion().toLowerCase();
        String typed = typedWord == null ? "" : typedWord.toLowerCase();
        double distanceFactor = 1.0 / (item.getEditDistance() + 1);
        
        // Boost confidence if it's a proximity error (fat-finger)
        if (item.getEditDistance() == 1) {
            if (isProximityMatch(typed, suggestion)) {
                distanceFactor = 0.95; // Higher than standard distance 1
            }
        }

        double prefixFactor = commonPrefixRatio(typed, suggestion);
        double lengthFactor = lengthSimilarity(typed, suggestion);
        
        // Normalize frequency
        double freqFactor = Math.min(1.0, Math.log10(item.getFrequencyOfSuggestionInDict() + 1) / 8.0);

        double confidence = (distanceFactor * 0.48)
                + (freqFactor * 0.24)
                + (prefixFactor * 0.16)
                + (lengthFactor * 0.12);

        // Boost database shortcut items (frequency >= 3000)
        if (item.getFrequencyOfSuggestionInDict() >= 3000) {
            confidence += 0.25;
        }

        // Boost confidence significantly for exact matches (shortcuts / exact typed words)
        // and valid prefix completion matches (e.g. notifi -> notification)
        if (suggestion.equalsIgnoreCase(typed)) {
            confidence += 0.30;
        } else if (typed.length() >= 2 && suggestion.startsWith(typed)) {
            confidence += 0.20;
        }

        // Penalize repetitive noisy words.
        if (suggestion.matches(".*(.)\\1\\1.*")) {
            confidence -= 0.25;
        }

        return Math.max(0.0, Math.min(1.2, confidence));
    }

    private boolean isProximityMatch(String typed, String suggestion) {
        if (typed.length() != suggestion.length()) return false;
        int diffCount = 0;
        int diffIndex = -1;
        for (int i = 0; i < typed.length(); i++) {
            if (typed.charAt(i) != suggestion.charAt(i)) {
                diffCount++;
                diffIndex = i;
            }
        }
        if (diffCount == 1) {
            List<String> variants = KeyboardProximity.getProximityVariants(typed);
            for (String v : variants) {
                if (v.equalsIgnoreCase(suggestion)) return true;
            }
        }
        return false;
    }

    private double commonPrefixRatio(String a, String b) {
        int max = Math.min(a.length(), b.length());
        if (max == 0) return 0.0;
        int common = 0;
        for (int i = 0; i < max; i++) {
            if (a.charAt(i) == b.charAt(i)) common++;
            else break;
        }
        return (double) common / (double) max;
    }

    private double lengthSimilarity(String a, String b) {
        int max = Math.max(a.length(), b.length());
        if (max == 0) return 0.0;
        int delta = Math.abs(a.length() - b.length());
        return 1.0 - ((double) delta / (double) max);
    }
}


