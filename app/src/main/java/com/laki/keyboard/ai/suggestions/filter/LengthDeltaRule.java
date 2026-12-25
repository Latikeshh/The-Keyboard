package com.laki.keyboard.ai.suggestions.filter;

import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

public class LengthDeltaRule implements SuggestionFilterRule {
    private final int maxDelta;

    public LengthDeltaRule(int maxDelta) {
        this.maxDelta = Math.max(1, maxDelta);
    }

    @Override
    public boolean allow(String typedWord, SuggestItem candidate) {
        if (typedWord == null || candidate == null || candidate.getSuggestion() == null) return false;
        String typed = typedWord.toLowerCase();
        String sug = candidate.getSuggestion().toLowerCase();
        // Always allow candidates that are prefix completions of what user typed!
        if (sug.startsWith(typed)) return true;
        return Math.abs(typed.length() - sug.length()) <= maxDelta;
    }
}

