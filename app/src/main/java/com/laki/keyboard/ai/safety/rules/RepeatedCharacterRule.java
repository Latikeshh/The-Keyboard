package com.laki.keyboard.ai.safety.rules;

import com.laki.keyboard.ai.safety.WordSafetyDecision;
import com.laki.keyboard.ai.safety.WordSafetyRule;

public class RepeatedCharacterRule implements WordSafetyRule {
    private final int maxConsecutive;

    public RepeatedCharacterRule(int maxConsecutive) {
        this.maxConsecutive = Math.max(2, maxConsecutive);
    }

    @Override
    public WordSafetyDecision evaluate(String word) {
        char prev = 0;
        int run = 0;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (c == prev) {
                run++;
            } else {
                prev = c;
                run = 1;
            }
            if (run > maxConsecutive) {
                return WordSafetyDecision.reject("repeated_chars");
            }
        }
        return WordSafetyDecision.accept("repeat_ok");
    }
}

