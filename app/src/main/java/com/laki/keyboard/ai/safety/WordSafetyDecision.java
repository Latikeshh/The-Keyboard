package com.laki.keyboard.ai.safety;

public class WordSafetyDecision {
    private final boolean accepted;
    private final String reason;

    private WordSafetyDecision(boolean accepted, String reason) {
        this.accepted = accepted;
        this.reason = reason;
    }

    public static WordSafetyDecision accept(String reason) {
        return new WordSafetyDecision(true, reason);
    }

    public static WordSafetyDecision reject(String reason) {
        return new WordSafetyDecision(false, reason);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String getReason() {
        return reason;
    }
}

