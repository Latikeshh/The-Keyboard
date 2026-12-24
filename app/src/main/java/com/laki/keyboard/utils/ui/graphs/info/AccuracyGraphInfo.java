package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AccuracyGraphInfo extends GraphInfo {
    public static final AccuracyGraphInfo INSTANCE = new AccuracyGraphInfo();

    private AccuracyGraphInfo() {
        super(new String[]{"accuracy", "precision"}, 6, Graphs.COLOR_ORANGE, "Precision Metrics");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        List<Float> stability = new ArrayList<>();
        float currentAcc = tracker.getAccuracy();
        stability.add(currentAcc);
        stability.add(Math.max(0, currentAcc - 5));
        stability.add(Math.min(100, currentAcc + 2));
        stability.add(currentAcc);
        return stability;
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        long backspaceCount = tracker.getBackspaceCount();
        long totalKeys = tracker.getTotalKeys();
        float currentAcc = tracker.getAccuracy();
        sb.append("Precision Metrics:\n")
          .append("Success Rate: ").append(String.format(Locale.US, "%.2f%%", currentAcc)).append("\n")
          .append("Backspace Count: ").append(FormatterNumber.format(backspaceCount)).append("\n")
          .append("Error Rate: ").append(String.format(Locale.US, "%.2f%%", 100 - currentAcc)).append("\n")
          .append("Total Keys: ").append(FormatterNumber.format(totalKeys)).append("\n\n")
          .append("High precision shows strong motor-cognitive alignment.\n")
          .append("This reduces cognitive load during extended typing sessions.");
        return sb;
    }

    static {
        register(INSTANCE);
    }
}

