package com.laki.keyboard.managers;

import android.content.Context;

import com.laki.keyboard.ai.emoji.EmojiIntelligence;
import com.laki.keyboard.ime.KeyboardLearningEngine;

import java.util.ArrayList;
import java.util.List;

public class KeyboardImprovementAdapter {
    private final Context context;
    private final KeyboardLearningEngine learningEngine;
    private List<String> cachedPreferredWords;

    public KeyboardImprovementAdapter(Context context) {
        this.context = context != null ? context.getApplicationContext() : null;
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

        // #1 Priority: Show the user-typed text first (only in English mode)
        String lang = com.laki.keyboard.ai.engine.AIEngine.getInstance().getCurrentLanguage();
        if (currentWord != null && !currentWord.trim().isEmpty() && "English".equals(lang)) {
            improved.add(matchCase(currentWord, currentWord));
        }

        // 0. Absolute Top Priority (#1): Exact & Prefix Shortcut Expansions
        if (currentWord != null && !currentWord.trim().isEmpty() && context != null) {
            String exactExpansion = UserDictionaryDatabase.getInstance(context).getShortcutExpansion(currentWord);
            if (exactExpansion == null) {
                exactExpansion = com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper.getInstance(context).getShortcutExpansion(currentWord);
            }
            if (exactExpansion != null && !exactExpansion.trim().isEmpty()) {
                String casedShortcut = matchCase(exactExpansion, currentWord);
                if (!improved.contains(casedShortcut)) {
                    improved.add(casedShortcut);
                }
            }

            // Include prefix shortcut expansions for partial typing (e.g. "br" -> "Be right back!")
            List<String> prefixUserShortcuts = UserDictionaryDatabase.getInstance(context).getPrefixShortcuts(currentWord, 3);
            for (String pExp : prefixUserShortcuts) {
                if (pExp != null && !pExp.trim().isEmpty()) {
                    String casedP = matchCase(pExp, currentWord);
                    if (!improved.contains(casedP)) {
                        improved.add(casedP);
                    }
                }
            }
            List<String> prefixDbShortcuts = com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper.getInstance(context).getPrefixShortcuts(currentWord, 3);
            for (String pExp : prefixDbShortcuts) {
                if (pExp != null && !pExp.trim().isEmpty()) {
                    String casedP = matchCase(pExp, currentWord);
                    if (!improved.contains(casedP)) {
                        improved.add(casedP);
                    }
                }
            }
        }

        // 1. Prioritize User Learned Words
        if (cachedPreferredWords != null && originalSuggestions != null) {
            for (String preferred : cachedPreferredWords) {
                if (containsIgnoreCase(originalSuggestions, preferred) && !improved.contains(preferred)) {
                    improved.add(matchCase(preferred, currentWord));
                }
            }
        }

        // 2. Add text suggestions with correct casing (exact matches & shortcuts take top priority)
        if (originalSuggestions != null) {
            for (String s : originalSuggestions) {
                String cased = matchCase(s, currentWord);
                if (!improved.contains(cased)) {
                    improved.add(cased);
                }
            }
        }

        // 3. Inject AI Emoji Suggestions after top text suggestions
        if (currentWord != null && !currentWord.isEmpty()) {
            List<String> emojis = EmojiIntelligence.getInstance().getEmojiSuggestions(currentWord);
            for (String emoji : emojis) {
                if (!improved.contains(emoji)) {
                    improved.add(emoji);
                }
            }
        }

        return improved;
    }

    private boolean containsIgnoreCase(List<String> list, String word) {
        if (list == null || word == null) return false;
        for (String s : list) {
            if (s.equalsIgnoreCase(word)) return true;
        }
        return false;
    }

    private String matchCase(String suggestion, String typedWord) {
        if (typedWord == null || typedWord.isEmpty() || suggestion == null || suggestion.isEmpty()) {
            return suggestion;
        }

        // Preserve multi-word phrases, shortcut expansions, or special formatted strings
        if (suggestion.contains(" ") || containsNonLettersOrMixedCase(suggestion)) {
            if (isAllUpperCase(typedWord)) {
                return suggestion.toUpperCase();
            } else if (isFirstLetterUpperCase(typedWord)) {
                return Character.toUpperCase(suggestion.charAt(0)) + (suggestion.length() > 1 ? suggestion.substring(1) : "");
            }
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

    private boolean containsNonLettersOrMixedCase(String text) {
        boolean hasUpper = false;
        boolean hasLower = false;
        for (char c : text.toCharArray()) {
            if (!Character.isLetter(c)) return true;
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
        }
        return hasUpper && hasLower;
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



