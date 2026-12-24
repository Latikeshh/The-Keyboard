package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.Locale;

public class CorrectionGraphInfo extends GraphInfo {
    public static final CorrectionGraphInfo INSTANCE = new CorrectionGraphInfo();

    private CorrectionGraphInfo() {
        super(new String[]{"correction", "repair"}, 2, Graphs.COLOR_CYAN, "Correction Analysis");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        return tracker.getMistypedLetters(10);
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        long corrections = tracker.getCorrections();
        float errorRate = 100 - tracker.getAccuracy();
        sb.append("Correction Analysis:\n")
          .append("Total Corrections: ").append(FormatterNumber.format(corrections)).append("\n")
          .append("Error Rate: ").append(String.format(Locale.US, "%.2f%%", errorRate)).append("\n")
          .append("Error Tolerance: ").append(String.format(Locale.US, "%.2f%%", errorRate)).append("\n\n")
          .append("Active self-correction shows attention to detail.\n")
          .append("Pattern analysis helps optimize auto-correct algorithms.");
        return sb;
    }

    static {
        register(INSTANCE);
    }
}

