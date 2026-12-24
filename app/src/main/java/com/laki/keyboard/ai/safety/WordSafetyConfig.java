package com.laki.keyboard.ai.safety;

public final class WordSafetyConfig {
    private WordSafetyConfig() {}

    public static final int MIN_WORD_LENGTH = 3;
    public static final int MAX_WORD_LENGTH = 32;

    /**
     * A new word must be committed this many times before it is promoted from pending to learned.
     * This strongly reduces one-off typo pollution.
     */
    public static final int REQUIRED_CONFIRMATIONS = 3;
}

