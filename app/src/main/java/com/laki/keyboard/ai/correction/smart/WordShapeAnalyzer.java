package com.laki.keyboard.ai.correction.smart;

import com.laki.keyboard.ai.engine.KeyboardProximity;

public final class WordShapeAnalyzer {
    private WordShapeAnalyzer() {}

    public static boolean isBasicWordShape(String word) {
        return word != null
                && word.length() >= AutoCorrectPolicy.MIN_WORD_LENGTH
                && word.length() <= AutoCorrectPolicy.MAX_WORD_LENGTH
                && word.matches("[a-z'-]+");
    }

    public static boolean hasReasonableLengthDelta(String typed, String suggestion) {
        return Math.abs(typed.length() - suggestion.length()) <= AutoCorrectPolicy.MAX_LENGTH_DELTA;
    }

    public static boolean firstCharCompatible(String typed, String suggestion) {
        if (typed.isEmpty() || suggestion.isEmpty()) return false;
        char t = Character.toLowerCase(typed.charAt(0));
        char s = Character.toLowerCase(suggestion.charAt(0));
        if (t == s) return true;
        String neighbors = KeyboardProximity.getNeighbors(t);
        return neighbors != null && neighbors.indexOf(s) >= 0;
    }

    public static boolean isAdjacentTransposition(String typed, String suggestion) {
        if (typed == null || suggestion == null || typed.length() != suggestion.length()) return false;
        int firstDiff = -1;
        int secondDiff = -1;
        for (int i = 0; i < typed.length(); i++) {
            if (typed.charAt(i) != suggestion.charAt(i)) {
                if (firstDiff == -1) firstDiff = i;
                else if (secondDiff == -1) secondDiff = i;
                else return false;
            }
        }
        if (firstDiff == -1 || secondDiff == -1) return false;
        if (secondDiff != firstDiff + 1) return false;
        return typed.charAt(firstDiff) == suggestion.charAt(secondDiff)
                && typed.charAt(secondDiff) == suggestion.charAt(firstDiff);
    }
}

