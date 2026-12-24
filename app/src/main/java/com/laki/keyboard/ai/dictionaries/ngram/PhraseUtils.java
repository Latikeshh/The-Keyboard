package com.laki.keyboard.ai.dictionaries.ngram;

import java.util.Locale;

/**
 * Utility class for phrase normalization and key generation.
 * Optimized for keyboard input latency.
 */
public class PhraseUtils {

    /**
     * Normalizes text according to keyboard requirements:
     * 1. Convert to lowercase
     * 2. Remove apostrophes (e.g., "don't" -> "dont")
     * 3. Remove spaces (as per requirement, for unified key matching)
     * 4. Trim whitespace
     */
    public static String normalize(String text) {
        if (text == null) return "";
        return text.toLowerCase(Locale.ROOT)
                .replaceAll("['’]", "") // Remove apostrophes
                .replaceAll("\\s+", "")  // Remove spaces for unified keys
                .trim();
    }

    /**
     * Generates a normalized key for bigram lookup.
     */

    public static String getBigramKey(String word) {
        return normalize(word);
    }

    /**
     * Generates a normalized key for trigram lookup.
     * Uses a unique separator to avoid collisions.
     */

    public static String getTrigramKey(String word1, String word2) {
        return normalize(word1) + "|" + normalize(word2);
    }
}

