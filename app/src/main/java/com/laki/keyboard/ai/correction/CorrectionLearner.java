package com.laki.keyboard.ai.correction;

import android.content.Context;

import com.laki.keyboard.ai.correction.smart.WordShapeAnalyzer;
import com.laki.keyboard.ai.safety.WordSafetyGate;
import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.managers.UserDictionaryDatabase;

/**
 * Intelligent learner that tracks user typing patterns to improve auto-correction.
 */
public class CorrectionLearner extends BaseLakiComponent {
    private final UserDictionaryDatabase db;
    private final WordSafetyGate safetyGate = new WordSafetyGate();
    private String lastAutoCorrectedTypo = "";
    private String lastAutoCorrectionResult = "";
    private boolean isUndoMode = false;
    private boolean autoCorrectionBackspaceUndoArmed = false;

    public CorrectionLearner(Context context) {
        this.db = UserDictionaryDatabase.getInstance(context);
    }

    /**
     * Called when the IME auto-corrects a word.
     */
    public void recordAutoCorrection(String typo, String correction) {
        this.lastAutoCorrectedTypo = typo == null ? "" : typo;
        this.lastAutoCorrectionResult = correction == null ? "" : correction;
        this.autoCorrectionBackspaceUndoArmed = false;
        this.isUndoMode = false;
    }

    public void armAutoCorrectionBackspaceUndo() {
        this.autoCorrectionBackspaceUndoArmed =
                !lastAutoCorrectedTypo.isEmpty() && !lastAutoCorrectionResult.isEmpty();
    }

    public void cancelAutoCorrectionBackspaceUndo() {
        this.autoCorrectionBackspaceUndoArmed = false;
    }

    /**
     * Returns original typed word when backspace should undo the auto-correction space behavior.
     * Returns null when undo conditions are not satisfied.
     */
    public String consumeAutoCorrectionBackspaceUndoCandidate(
            String textBeforeCursor,
            boolean hasSelection,
            boolean hasComposingText
    ) {
        if (!autoCorrectionBackspaceUndoArmed) return null;

        if (hasSelection || hasComposingText || textBeforeCursor == null || textBeforeCursor.isEmpty()) {
            autoCorrectionBackspaceUndoArmed = false;
            return null;
        }

        if (textBeforeCursor.charAt(textBeforeCursor.length() - 1) != ' ') {
            autoCorrectionBackspaceUndoArmed = false;
            return null;
        }

        String textWithoutTrailingSpace = textBeforeCursor.substring(0, textBeforeCursor.length() - 1);
        int left = textWithoutTrailingSpace.length() - 1;
        while (left >= 0 && !isDelimiter(textWithoutTrailingSpace.charAt(left))) left--;
        String wordBeforeSpace = textWithoutTrailingSpace.substring(left + 1);

        if (!lastAutoCorrectionResult.equalsIgnoreCase(wordBeforeSpace)) {
            autoCorrectionBackspaceUndoArmed = false;
            return null;
        }

        // Keep undo mode active so future learner hooks can interpret user actions.
        isUndoMode = true;
        autoCorrectionBackspaceUndoArmed = false;
        return lastAutoCorrectedTypo;
    }

    /**
     * Detects if the user undone an auto-correction.
     * @param wordBeforeBackspace The word currently at the cursor (before backspace is applied).
     *                            If the user backspaces a space, this might be empty.
     */
    public void handleBackspace(String wordBeforeBackspace) {
        // If wordBeforeBackspace is empty, it likely means we are backspacing a delimiter (like space).
        // In that case, we set a flag to check in the next suggestion cycle if the word remaining 
        // matches our last auto-correction.
        isUndoMode = true;
    }

    public String getLastAutoCorrectedTypo() {
        return lastAutoCorrectedTypo;
    }

    public String getLastAutoCorrectionResult() {
        return lastAutoCorrectionResult;
    }
    
    public boolean isUndoMode() {
        return isUndoMode;
    }
    
    public void setUndoMode(boolean undoMode) {
        isUndoMode = undoMode;
    }

    public void onSuggestionUsed(String word) {
        if (isUndoMode && word.equalsIgnoreCase(lastAutoCorrectedTypo)) {
            // User chose the original typo from suggestions after backspacing.
            // This strongly implies the auto-correction was wrong.
            if (db != null) {
                db.learnCorrection(lastAutoCorrectedTypo, lastAutoCorrectedTypo);
            }
        }
        isUndoMode = false;
    }

    /**
     * Learns a manual correction.
     */
    public void onWordFixedManually(String original, String fixed) {
        if (original == null || fixed == null || original.isEmpty() || fixed.isEmpty()) return;
        String typo = original.toLowerCase().trim();
        String correction = fixed.toLowerCase().trim();
        if (typo.equals(correction)) return;

        if (shouldLearnCorrection(typo, correction)) {
            db.learnCorrection(typo, correction);
            recordInfo("Learned manual correction: " + typo + " -> " + correction);
        }
    }

    private boolean shouldLearnCorrection(String typo, String correction) {
        if (!WordShapeAnalyzer.isBasicWordShape(typo) || !WordShapeAnalyzer.isBasicWordShape(correction)) {
            return false;
        }
        if (!WordShapeAnalyzer.firstCharCompatible(typo, correction)) {
            return false;
        }
        if (!WordShapeAnalyzer.hasReasonableLengthDelta(typo, correction)) {
            return false;
        }
        if (!safetyGate.evaluate(correction).isAccepted()) {
            return false;
        }
        return calculateEditDistance(typo, correction) <= 2;
    }

    private int calculateEditDistance(String s1, String s2) {
        int[] costs = new int[s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) {
            int lastValue = i;
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) costs[j] = j;
                else {
                    if (j > 0) {
                        int newValue = costs[j - 1];
                        if (s1.charAt(i - 1) != s2.charAt(j - 1))
                            newValue = Math.min(Math.min(newValue, lastValue), costs[j]) + 1;
                        costs[j - 1] = lastValue;
                        lastValue = newValue;
                    }
                }
            }
            if (i > 0) costs[s2.length()] = lastValue;
        }
        return costs[s2.length()];
    }

    private boolean isDelimiter(char c) {
        return Character.isWhitespace(c) || isPunctuation(c);
    }

    private boolean isPunctuation(char c) {
        return "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~".indexOf(c) != -1;
    }
}
