package com.laki.keyboard.ai.correction;

import android.content.Context;

import com.laki.keyboard.ai.correction.smart.AutoCorrectDecisionEngine;
import com.laki.keyboard.ai.correction.smart.AutoCorrectPolicy;
import com.laki.keyboard.ai.spellcheck.SymSpell;
import com.laki.keyboard.ai.spellcheck.Verbosity;
import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;
import com.laki.keyboard.managers.UserDictionaryDatabase;
import com.laki.keyboard.utils.Method;

import java.util.List;

/**
 * Handles the logic for calculating auto-corrections based on similarity thresholds.
 */
public class CorrectionEngine {
    private final UserDictionaryDatabase db;
    private final AutoCorrectDecisionEngine decisionEngine = new AutoCorrectDecisionEngine();

    public CorrectionEngine(Context context) {
        this.db = UserDictionaryDatabase.getInstance(context);
    }

    public String getAutoCorrection(String word, SymSpell symSpell) {
        if (!Method.isAutoCorrectEnabled() || word == null || word.length() < 2 || symSpell == null) {
            return null;
        }

        String lowerWord = word.toLowerCase();

        try {
            // 1. If already exact-valid, don't auto-correct.
            List<SuggestItem> exact = symSpell.lookup(lowerWord, Verbosity.TOP, 0);
            if (!exact.isEmpty()) return null;

            // 2. Learned corrections only when seen enough times.
            String learned = db.getCorrectionFor(lowerWord, AutoCorrectPolicy.MIN_LEARNED_CORRECTION_COUNT);
            if (learned != null) {
                String learnedDecision = decisionEngine.decideLearned(lowerWord, learned.toLowerCase());
                if (learnedDecision != null) {
                    return learnedDecision;
                }
            }

            // 3. Smart high-confidence algorithmic correction with score+margin policy.
            int maxEdit = lowerWord.length() <= 4
                    ? AutoCorrectPolicy.MAX_EDIT_DISTANCE_SHORT
                    : AutoCorrectPolicy.MAX_EDIT_DISTANCE_LONG;
            List<SuggestItem> lookups = symSpell.lookup(lowerWord, Verbosity.ALL, maxEdit);
            String decision = decisionEngine.decide(lowerWord, lookups);
            if (decision != null) {
                return decision;
            }
        } catch (Exception e) {
            // Silently fail to suggestion if symspell is not ready
        }
        return null;
    }
}
