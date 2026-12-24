package com.laki.keyboard.ai.safety;

import com.laki.keyboard.ai.safety.rules.AllowedCharactersRule;
import com.laki.keyboard.ai.safety.rules.ConsonantClusterRule;
import com.laki.keyboard.ai.safety.rules.KeyboardMashRule;
import com.laki.keyboard.ai.safety.rules.LengthRule;
import com.laki.keyboard.ai.safety.rules.RepeatedCharacterRule;
import com.laki.keyboard.ai.safety.rules.VowelPresenceRule;

import java.util.ArrayList;
import java.util.List;

public class WordSafetyGate {
    private final List<WordSafetyRule> rules = new ArrayList<>();

    public WordSafetyGate() {
        rules.add(new LengthRule(WordSafetyConfig.MIN_WORD_LENGTH, WordSafetyConfig.MAX_WORD_LENGTH));
        rules.add(new AllowedCharactersRule());
        rules.add(new RepeatedCharacterRule(2));
        rules.add(new KeyboardMashRule());
        rules.add(new VowelPresenceRule());
        rules.add(new ConsonantClusterRule(4));
    }

    public WordSafetyDecision evaluate(String word) {
        for (WordSafetyRule rule : rules) {
            WordSafetyDecision decision = rule.evaluate(word);
            if (!decision.isAccepted()) {
                return decision;
            }
        }
        return WordSafetyDecision.accept("all_rules_passed");
    }
}

