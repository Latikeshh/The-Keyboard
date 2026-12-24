package com.laki.keyboard.ai.dictionaries.ngram;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Base class for phrase data providers to avoid redundancy.
 * Manages bigram and trigram storage and prediction logic.
 */
public abstract class BasePhraseData {

    protected final Map<String, Set<String>> bigrams = new HashMap<>();
    protected final Map<String, Set<String>> trigrams = new HashMap<>();

    protected void addBigram(String word, @NotNull Object... nextWords) {
        String key = PhraseUtils.getBigramKey(word);
        Set<String> set = bigrams.computeIfAbsent(key, k -> new LinkedHashSet<>());
        for (Object obj : nextWords) {
            if (obj == null) continue;
            if (obj instanceof String) {
                String val = ((String) obj).trim();
                if (!val.isEmpty()) set.add(val);
            } else if (obj instanceof String[]) {
                for (String s : (String[]) obj) {
                    if (s == null) continue;
                    String val = s.trim();
                    if (!val.isEmpty()) set.add(val);
                }
            }
        }
    }

    protected void addTrigram(String word1, String word2, @NotNull Object... nextWords) {
        if (word1 == null || word2 == null) return;
        String key = PhraseUtils.getTrigramKey(word1, word2);
        if (key.isEmpty()) return;

        Set<String> set = trigrams.computeIfAbsent(key, k -> new LinkedHashSet<>());
        if (nextWords == null) return;
        for (Object obj : nextWords) {
            if (obj == null) continue;
            if (obj instanceof String) {
                String val = ((String) obj).trim();
                if (!val.isEmpty()) set.add(val);
            } else if (obj instanceof String[]) {
                for (String s : (String[]) obj) {
                    if (s == null) continue;
                    String val = s.trim();
                    if (!val.isEmpty()) set.add(val);
                }
            }
        }
    }

    public List<String> getPredictions(String word) {
        String key = PhraseUtils.getBigramKey(word);
        if (key.isEmpty()) return new ArrayList<>();

        Set<String> result = new LinkedHashSet<>();

        // 1. Prefix matching for bigrams (e.g., "ka" matches "kasa", "kaise")
        for (Map.Entry<String, Set<String>> entry : bigrams.entrySet()) {
            if (entry.getKey().startsWith(key)) {
                result.addAll(entry.getValue());
            }
        }

        // 2. Fallback: If only one word is typed, suggest the middle word of matching trigrams
        // e.g., typing "kya" will look for "kya|*" and suggest the '*' part (like "kar")
        String trigramPrefix = key + "|";
        for (String tKey : trigrams.keySet()) {
            if (tKey.startsWith(trigramPrefix)) {
                String[] parts = tKey.split("\\|");
                if (parts.length >= 2) {
                    result.add(parts[1]);
                }
            }
        }

        return new ArrayList<>(result);
    }

    public List<String> getPredictions(String word1, String word2) {
        String key = PhraseUtils.getTrigramKey(word1, word2);
        if (key.isEmpty() || key.equals("|")) return new ArrayList<>();

        Set<String> result = new LinkedHashSet<>();

        // Prefix matching for trigrams
        for (Map.Entry<String, Set<String>> entry : trigrams.entrySet()) {
            if (entry.getKey().startsWith(key)) {
                result.addAll(entry.getValue());
            }
        }

        return new ArrayList<>(result);
    }
}

