package com.laki.keyboard.ai.safety.rules;

import com.laki.keyboard.ai.safety.WordSafetyDecision;
import com.laki.keyboard.ai.safety.WordSafetyRule;

public class KeyboardMashRule implements WordSafetyRule {
    private static final String[] MASH_PATTERNS = new String[]{
            "qwer", "asdf", "zxcv", "poiuy", "lkjh", "mnbv"
    };

    @Override
    public WordSafetyDecision evaluate(String word) {
        String lower = word.toLowerCase();
        for (String pattern : MASH_PATTERNS) {
            if (lower.contains(pattern)) {
                return WordSafetyDecision.reject("keyboard_mash");
            }
        }
        return WordSafetyDecision.accept("mash_ok");
    }
}

