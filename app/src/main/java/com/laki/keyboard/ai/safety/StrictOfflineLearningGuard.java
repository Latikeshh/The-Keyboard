package com.laki.keyboard.ai.safety;

import com.laki.keyboard.managers.UserDictionaryDatabase;

import java.util.Set;

/**
 * Strict offline safeguard for learning words.
 * A word must:
 * 1) pass all safety rules, and
 * 2) be observed multiple times before being promoted to learned dictionary.
 */
public class StrictOfflineLearningGuard {
    private final WordSafetyGate gate;

    public StrictOfflineLearningGuard() {
        this.gate = new WordSafetyGate();
    }

    public WordSafetyDecision assessForPersistence(String cleanWord, Set<String> systemWords, UserDictionaryDatabase db) {
        if (cleanWord == null || db == null) {
            return WordSafetyDecision.reject("invalid_state");
        }
        if (systemWords != null && systemWords.contains(cleanWord)) {
            return WordSafetyDecision.reject("already_system_word");
        }

        WordSafetyDecision decision = gate.evaluate(cleanWord);
        if (!decision.isAccepted()) {
            return decision;
        }

        if (db.hasLearnedWord(cleanWord)) {
            return WordSafetyDecision.accept("already_learned");
        }

        int seenCount = db.incrementPendingWordAndGetCount(cleanWord);
        if (seenCount < WordSafetyConfig.REQUIRED_CONFIRMATIONS) {
            return WordSafetyDecision.reject("pending_confirmation_" + seenCount);
        }

        db.clearPendingWord(cleanWord);
        return WordSafetyDecision.accept("promoted_from_pending");
    }
}

