package com.laki.keyboard.ai.safety.rules;

import com.laki.keyboard.ai.safety.WordSafetyDecision;
import com.laki.keyboard.ai.safety.WordSafetyRule;

public class ConsonantClusterRule implements WordSafetyRule {
    private final int maxConsonantRun;

    public ConsonantClusterRule(int maxConsonantRun) {
        this.maxConsonantRun = Math.max(3, maxConsonantRun);
    }

    @Override
    public WordSafetyDecision evaluate(String word) {
        int run = 0;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            boolean isConsonant = c >= 'a' && c <= 'z'
                    && c != 'a' && c != 'e' && c != 'i' && c != 'o' && c != 'u' && c != 'y';
            if (isConsonant) {
                run++;
                if (run > maxConsonantRun) {
                    return WordSafetyDecision.reject("consonant_cluster");
                }
            } else {
                run = 0;
            }
        }
        return WordSafetyDecision.accept("cluster_ok");
    }
}

