package com.laki.keyboard.ai.correction.smart;

public class AutoCorrectCandidate {
    public final String suggestion;
    public final int editDistance;
    public final double frequency;
    public final double score;

    public AutoCorrectCandidate(String suggestion, int editDistance, double frequency, double score) {
        this.suggestion = suggestion;
        this.editDistance = editDistance;
        this.frequency = frequency;
        this.score = score;
    }
}

