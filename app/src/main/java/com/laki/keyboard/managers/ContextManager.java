package com.laki.keyboard.ai;

import java.util.LinkedList;
import java.util.List;

/**
 * Manages typing context (history of typed words) for better predictions.
 */
public class ContextManager {
    private static final int MAX_CONTEXT_SIZE = 5;
    private final LinkedList<String> contextWords = new LinkedList<>();

    public void addWord(String word) {
        if (word == null || word.isEmpty()) return;
        contextWords.addLast(word.toLowerCase());
        if (contextWords.size() > MAX_CONTEXT_SIZE) {
            contextWords.removeFirst();
        }
    }

    public List<String> getContext() {
        return new LinkedList<>(contextWords);
    }

    public String getLastWord() {
        return contextWords.isEmpty() ? null : contextWords.getLast();
    }

    public void clear() {
        contextWords.clear();
    }
}



