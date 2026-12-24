package com.laki.keyboard.managers;

import android.content.Context;

import com.laki.keyboard.ai.emoji.EmojiIntelligence;
import com.laki.keyboard.ime.KeyboardLearningEngine;

import java.util.ArrayList;
import java.util.List;

public class KeyboardImprovementAdapter {
    private final KeyboardLearningEngine learningEngine;
    private List<String> cachedPreferredWords;

    public KeyboardImprovementAdapter(Context context) {
        this.learningEngine = new KeyboardLearningEngine(context);
        refreshCache();
    }

    public void refreshCache() {
        new Thread(() -> cachedPreferredWords = learningEngine.getPreferredWords()).start();
    }

    /**
     * Re-ranks suggestions and injects AI emoji suggestions.
     * Also handles casing to match user typing pattern.
     */
    public List<String> improveSuggestions(List<String> originalSuggestions, String currentWord) {
        List<String> improved = new ArrayList<>();
        
        // 1. AI Emoji Injection
        if (currentWord != null && !currentWord.isEmpty()) {
            List<String> emojis = EmojiIntelligence.getInstance().getEmojiSuggestions(currentWord);
            improved.addAll(emojis);
        }
        
        // 2. Prioritize User Learned Words
        if (cachedPreferredWords != null) {
            for (String preferred : cachedPreferredWords) {
                if (containsIgnoreCase(originalSuggestions, preferred) && !improved.contains(preferred)) {
                    improved.add(matchCase(preferred, currentWord));
                }
            }
        }

        // 3. Add remaining suggestions with correct casing
        for (String s : originalSuggestions) {
            String cased = matchCase(s, currentWord);
            if (!improved.contains(cased)) {
                improved.add(cased);
            }
        }

        return improved;
    }

    private boolean containsIgnoreCase(List<String> list, String word) {
        for (String s : list) {
            if (s.equalsIgnoreCase(word)) return true;
        }
        return false;
    }

    private String matchCase(String suggestion, String typedWord) {
        if (typedWord == null || typedWord.isEmpty() || suggestion == null || suggestion.isEmpty()) {
            return suggestion;
        }

        if (isAllUpperCase(typedWord)) {
            return suggestion.toUpperCase();
        } else if (isFirstLetterUpperCase(typedWord)) {
            return Character.toUpperCase(suggestion.charAt(0)) + (suggestion.length() > 1 ? suggestion.substring(1).toLowerCase() : "");
        } else {
            return suggestion.toLowerCase();
        }
    }

    private boolean isAllUpperCase(String word) {
        for (char c : word.toCharArray()) {
            if (Character.isLetter(c) && !Character.isUpperCase(c)) return false;
        }
        return true;
    }

    private boolean isFirstLetterUpperCase(String word) {
        if (word.isEmpty()) return false;
        return Character.isUpperCase(word.charAt(0));
    }

    /**
     * Legacy support for calls without currentWord.
     */
    public List<String> improveSuggestions(List<String> originalSuggestions) {
        return improveSuggestions(originalSuggestions, null);
    }
}



