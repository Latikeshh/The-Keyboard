package com.laki.keyboard.ai.languages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Advanced Hinglish to Devanagari transliteration engine.
 * Supports multiple languages (Hindi, Marathi) through specific rule sets.
 */
public class HinglishToDevanagariEngine {
    private final HindiRules hindiRules;
    private final MarathiRules marathiRules;
    private String currentLanguage = "English";

    public HinglishToDevanagariEngine() {
        this.hindiRules = new HindiRules();
        this.marathiRules = new MarathiRules();
    }

    public void setLanguage(String language) {
        this.currentLanguage = language;
    }

    public List<String> getPhoneticVariants(String input) {
        Set<String> variants = new LinkedHashSet<>();
        variants.addAll(hindiRules.getPhoneticVariants(input));
        variants.addAll(marathiRules.getPhoneticVariants(input));
        return new ArrayList<>(variants);
    }

    public List<String> transliterate(String input) {
        if (input == null || input.isEmpty() || "English".equals(currentLanguage)) {
            return Collections.emptyList();
        }
        
        if ("English - Hindi".equals(currentLanguage)) {
            return hindiRules.getSuggestions(input);
        } else if ("English - Marathi".equals(currentLanguage)) {
            return marathiRules.getSuggestions(input);
        }
        
        return Collections.emptyList();
    }
}


