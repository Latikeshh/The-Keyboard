package com.laki.keyboard.ai.suggestions;

/**
 * Represents a transliteration or correction suggestion.
 */
public class Suggestion {
    public final String word;
    public final float confidence;

    public Suggestion(String word, float confidence) {
        this.word = word;
        this.confidence = confidence;
    }

    @Override
    public String toString() {
        return word + " (" + String.format("%.2f", confidence) + ")";
    }
}


