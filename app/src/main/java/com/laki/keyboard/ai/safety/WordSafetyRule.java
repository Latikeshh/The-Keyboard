package com.laki.keyboard.ai.safety;

public interface WordSafetyRule {
    WordSafetyDecision evaluate(String word);
}

