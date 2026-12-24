package com.laki.keyboard.ai.neural.core;

import android.content.Context;

import com.laki.keyboard.ai.neural.config.NeuralFeatureFlags;
import com.laki.keyboard.ai.neural.eval.NeuralMetricsTracker;
import com.laki.keyboard.ai.neural.inference.NeuralWeightSet;
import com.laki.keyboard.ai.neural.ranking.SuggestionReranker;
import com.laki.keyboard.ai.neural.storage.NeuralProfileStore;
import com.laki.keyboard.ai.suggestions.SuggestionScorer;

import java.util.ArrayList;
import java.util.List;

public class NeuralEngine {
    private final SuggestionReranker suggestionReranker = new SuggestionReranker();
    private final NeuralProfileStore profileStore = new NeuralProfileStore();
    private final NeuralMetricsTracker metricsTracker = new NeuralMetricsTracker();
    private NeuralWeightSet weights = new NeuralWeightSet();
    private boolean enabled = false;

    public void init(Context context) {
        this.enabled = NeuralFeatureFlags.isNeuralEnabled(context);
        this.weights = profileStore.load(context);
    }

    public void refresh(Context context) {
        init(context);
    }

    public void setEnabled(Context context, boolean isEnabled) {
        NeuralFeatureFlags.setNeuralEnabled(context, isEnabled);
        this.enabled = isEnabled;
        this.weights = profileStore.load(context);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public List<SuggestionScorer.ScoredSuggestion> rerankSuggestions(
            String typedWord,
            List<SuggestionScorer.ScoredSuggestion> suggestions,
            List<String> contextWords
    ) {
        if (!enabled || suggestions == null || suggestions.isEmpty()) {
            return suggestions == null ? new ArrayList<>() : suggestions;
        }

        int contextSize = contextWords == null ? 0 : contextWords.size();
        String prevWord = contextSize >= 1 ? contextWords.get(contextSize - 1) : "";
        String prevPrevWord = contextSize >= 2 ? contextWords.get(contextSize - 2) : "";
        List<SuggestionScorer.ScoredSuggestion> reranked = suggestionReranker.rerank(
                typedWord,
                suggestions,
                contextSize,
                prevWord,
                prevPrevWord,
                weights
        );
        metricsTracker.onRerank();
        return reranked;
    }

    public int getRerankCount() {
        return metricsTracker.getRerankCount();
    }
}
