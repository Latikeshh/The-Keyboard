package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.Map;

public class VocabGraphInfo extends GraphInfo {
    public static final VocabGraphInfo INSTANCE = new VocabGraphInfo();

    private VocabGraphInfo() {
        super(new String[]{"vocab", "lexicon"}, 1, Graphs.COLOR_PURPLE, "Vocabulary Profile");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        return tracker.getTopWords(5);
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        long totalWords = tracker.getTotalWords();
        Map<String, Integer> topWords = tracker.getTopWords(3);
        String topWordsStr = topWords != null && topWords.keySet().size() > 0 ? formatTopWordsList(topWords) : "N/A";
        sb.append("Vocabulary Profile:\n")
          .append("Unique Words: ").append(FormatterNumber.format(totalWords)).append("\n")
          .append("Top Frequent Words: ").append(topWordsStr).append("\n")
          .append("Dictionary Growth: Expanding\n\n")
          .append("Lexicon diversity indicates varied communication.\n")
          .append("Growing vocabulary reflects active digital engagement.");
        return sb;
    }

    private String formatTopWordsList(Map<String, Integer> topWords) {
        if (topWords == null || topWords.isEmpty()) return "N/A";
        StringBuilder sbb = new StringBuilder();
        int count = 0;
        for (String word : topWords.keySet()) {
            if (count > 0) sbb.append(", ");
            sbb.append(word);
            count++;
        }
        return sbb.toString();
    }

    static {
        register(INSTANCE);
    }
}

