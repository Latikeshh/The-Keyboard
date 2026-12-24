package com.laki.keyboard.ai.safety.rules;

import com.laki.keyboard.ai.safety.WordSafetyDecision;
import com.laki.keyboard.ai.safety.WordSafetyRule;

public class LengthRule implements WordSafetyRule {
    private final int minLength;
    private final int maxLength;

    public LengthRule(int minLength, int maxLength) {
        this.minLength = minLength;
        this.maxLength = maxLength;
    }

    @Override
    public WordSafetyDecision evaluate(String word) {
        if (word == null) {
            return WordSafetyDecision.reject("null_word");
        }
        int len = word.length();
        if (len < minLength) {
            return WordSafetyDecision.reject("too_short");
        }
        if (len > maxLength) {
            return WordSafetyDecision.reject("too_long");
        }
        return WordSafetyDecision.accept("length_ok");
    }
}

