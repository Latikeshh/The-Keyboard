package com.laki.keyboard.ai.dictionaries.ngram;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Main Engine for Next-Word Prediction.
 * Handles multi-language merging, trigram/bigram fallbacks, and performance optimization.
 */
public class PhraseEngine {
    private static final String TAG = "PhraseEngine";
    private static volatile PhraseEngine instance;

    private EnglishPhraseData englishData;
    private IndicPhraseData indicData;
    
    private boolean isInitialized = false;
    private final Object lock = new Object();

    private PhraseEngine() {
        // Private constructor for singleton
    }

    public static PhraseEngine getInstance() {
        if (instance == null) {
            synchronized (PhraseEngine.class) {
                if (instance == null) {
                    instance = new PhraseEngine();
                }
            }
        }
        return instance;
    }

    /**
     * Initializes data providers. 
     * Can be called on a background thread to prevent UI jank.
     */
    public void initialize(Context context) {
        synchronized (lock) {
            if (isInitialized) return;
            
            Log.d(TAG, "Initializing PhraseEngine...");
            // In a production app, these might load from assets or SQLite
            englishData = new EnglishPhraseData();
            indicData = new IndicPhraseData();
            
            isInitialized = true;
            Log.d(TAG, "PhraseEngine ready.");
        }
    }

    /**
     * Main entry point for predictions.
     * Logic: Trigram (W1+W2) -> fallback to Bigram (W2)
     */
    public List<String> getNextWordPredictions(String contextText) {
        if (!isInitialized || contextText == null || contextText.isEmpty()) {
            return Collections.emptyList();
        }

        String[] words = contextText.trim().split("\\s+");
        if (words.length == 0) return Collections.emptyList();

        Set<String> resultSet = new LinkedHashSet<>(); // Maintains order, prevents duplicates

        if (words.length >= 2) {
            String w1 = words[words.length - 2];
            String w2 = words[words.length - 1];
            
            // 1. Try Trigrams (Highest Priority)
            resultSet.addAll(indicData.getPredictions(w1, w2));
            resultSet.addAll(englishData.getPredictions(w1, w2));
        }

        // 2. Try Bigrams (Fallback or additional)
        String lastWord = words[words.length - 1];
        if (resultSet.size() < 5) {
            // Mix Indic and English bigrams
            // We prioritize Indic for bigrams if the keyboard is in a multilingual state
            resultSet.addAll(indicData.getPredictions(lastWord));
            resultSet.addAll(englishData.getPredictions(lastWord));
        }

        return new ArrayList<>(resultSet);
    }

    /**
     * Handles mixed input like "bhai call" or "kay bro" by searching across all dictionaries.
     */
}

