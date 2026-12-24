package com.laki.keyboard.ai.suggestions.filter;

import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

public class NoisePatternRule implements SuggestionFilterRule {
    @Override
    public boolean allow(String typedWord, SuggestItem candidate) {
        if (candidate == null || candidate.getSuggestion() == null) return false;
        String s = candidate.getSuggestion().toLowerCase();
        if (s.matches(".*(.)\\1\\1.*")) return false;
        if (s.matches("^[bcdfghjklmnpqrstvwxyz]{6,}$")) return false;
        return true;
    }
}

