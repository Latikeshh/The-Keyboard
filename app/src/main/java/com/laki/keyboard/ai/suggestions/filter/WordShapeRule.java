package com.laki.keyboard.ai.suggestions.filter;

import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

public class WordShapeRule implements SuggestionFilterRule {
    @Override
    public boolean allow(String typedWord, SuggestItem candidate) {
        if (candidate == null || candidate.getSuggestion() == null) return false;
        String s = candidate.getSuggestion().toLowerCase();
        return s.matches("[a-z]+(?:['-][a-z]+)*");
    }
}

