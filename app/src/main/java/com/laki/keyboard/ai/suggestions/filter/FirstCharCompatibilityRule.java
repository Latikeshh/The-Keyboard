package com.laki.keyboard.ai.suggestions.filter;

import com.laki.keyboard.ai.engine.KeyboardProximity;
import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

public class FirstCharCompatibilityRule implements SuggestionFilterRule {
    @Override
    public boolean allow(String typedWord, SuggestItem candidate) {
        if (typedWord == null || typedWord.isEmpty() || candidate == null || candidate.getSuggestion() == null
                || candidate.getSuggestion().isEmpty()) {
            return false;
        }
        char typed = Character.toLowerCase(typedWord.charAt(0));
        char cand = Character.toLowerCase(candidate.getSuggestion().charAt(0));
        if (typed == cand) return true;
        String neighbors = KeyboardProximity.getNeighbors(typed);
        if (neighbors != null && neighbors.indexOf(cand) >= 0) return true;
        return candidate.getEditDistance() <= 1;
    }
}

