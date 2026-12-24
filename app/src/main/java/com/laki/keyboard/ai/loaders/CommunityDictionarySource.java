package com.laki.keyboard.ai.loaders;

import java.util.HashMap;
import java.util.Map;

/**
 * Loads word lists from generated Java arrays (Community Dictionaries).
 */
public class CommunityDictionarySource implements DictionarySource {
    private final Map<String, Long> unigrams = new HashMap<>();
    private final String name;

    public CommunityDictionarySource(String name, String[] words, int[] frequencies) {
        this.name = name;
        if (words != null && frequencies != null) {
            int length = Math.min(words.length, frequencies.length);
            for (int i = 0; i < length; i++) {
                unigrams.put(words[i].toLowerCase(), (long) frequencies[i]);
            }
        }
    }

    @Override
    public Map<String, Long> getUnigrams() {
        return unigrams;
    }

    @Override
    public String getName() {
        return name;
    }
}


