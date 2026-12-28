package com.laki.keyboard.ai.suggestions.filter;

import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

public class WordShapeRule implements SuggestionFilterRule {
    @Override
    public boolean allow(String typedWord, SuggestItem candidate) {
        if (candidate == null || candidate.getSuggestion() == null) return false;
        String s = candidate.getSuggestion().toLowerCase();
        if (s.isEmpty()) return false;
        // Allow multi-word phrases, shortcut expansions, numbers, emails, and standard text
        return s.matches("[\\p{L}\\p{N}\\s'\"!?,.:;@#$%&*()+\\-/\\\\_]+");
    }
}

