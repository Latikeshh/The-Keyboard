package com.laki.keyboard.ai.suggestions.filter;

import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SuggestionFilterPipeline {
    private final List<SuggestionFilterRule> rules = Arrays.asList(
            new WordShapeRule(),
            new LengthDeltaRule(3),
            new FirstCharCompatibilityRule(),
            new NoisePatternRule()
    );

    public List<SuggestItem> filter(String typedWord, List<SuggestItem> candidates) {
        List<SuggestItem> out = new ArrayList<>();
        if (typedWord == null || typedWord.isEmpty() || candidates == null) return out;

        for (SuggestItem item : candidates) {
            boolean allowed = true;
            for (SuggestionFilterRule rule : rules) {
                if (!rule.allow(typedWord, item)) {
                    allowed = false;
                    break;
                }
            }
            if (allowed) {
                out.add(item);
            }
        }
        return out;
    }
}

