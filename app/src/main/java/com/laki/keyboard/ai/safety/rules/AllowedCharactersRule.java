package com.laki.keyboard.ai.safety.rules;

import com.laki.keyboard.ai.safety.WordSafetyDecision;
import com.laki.keyboard.ai.safety.WordSafetyRule;

import java.util.regex.Pattern;

public class AllowedCharactersRule implements WordSafetyRule {
    private static final Pattern SAFE_PATTERN = Pattern.compile("^[a-z]+(?:['-][a-z]+)*$");

    @Override
    public WordSafetyDecision evaluate(String word) {
        if (word == null || !SAFE_PATTERN.matcher(word).matches()) {
            return WordSafetyDecision.reject("invalid_chars");
        }
        return WordSafetyDecision.accept("chars_ok");
    }
}

