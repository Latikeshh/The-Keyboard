package com.laki.keyboard.ai.correction.smart;

public final class AutoCorrectPolicy {
    private AutoCorrectPolicy() {}

    public static final int MIN_WORD_LENGTH = 2;
    public static final int MAX_WORD_LENGTH = 32;
    public static final int MAX_LENGTH_DELTA = 2;

    public static final int MAX_EDIT_DISTANCE_SHORT = 1; // len <= 4
    public static final int MAX_EDIT_DISTANCE_LONG = 2;  // len > 4

    public static final double MIN_ACCEPT_SCORE = 0.70;
    public static final double MIN_SCORE_MARGIN = 0.08;

    public static final int MIN_LEARNED_CORRECTION_COUNT = 2;
}

