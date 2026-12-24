package com.laki.keyboard.ai.safety.rules;

import com.laki.keyboard.ai.safety.WordSafetyDecision;
import com.laki.keyboard.ai.safety.WordSafetyRule;

public class VowelPresenceRule implements WordSafetyRule {
    @Override
    public WordSafetyDecision evaluate(String word) {
        if (word.length() < 4) {
            return WordSafetyDecision.accept("short_word_skip_vowel_check");
        }

        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'y') {
                return WordSafetyDecision.accept("vowel_ok");
            }
        }
        return WordSafetyDecision.reject("no_vowel");
    }
}

