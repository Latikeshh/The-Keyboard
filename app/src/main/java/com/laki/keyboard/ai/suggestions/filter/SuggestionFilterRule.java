package com.laki.keyboard.ai.suggestions.filter;

import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

public interface SuggestionFilterRule {
    boolean allow(String typedWord, SuggestItem candidate);
}

