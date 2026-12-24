package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.Locale;

public class BurstGraphInfo extends GraphInfo {
    public static final BurstGraphInfo INSTANCE = new BurstGraphInfo();

    private BurstGraphInfo() {
        super(new String[]{"burst"}, 2, Graphs.COLOR_CYAN, "Burst Analysis");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        return tracker.getTopLetters(5);
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        long rapidPresses = tracker.getRapidPressCount();
        float rapidPercentage = tracker.getTotalKeys() > 0 ? (float)rapidPresses / tracker.getTotalKeys() * 100 : 0;
        sb.append("Burst Analysis:\n")
          .append("Rapid Press Events: ").append(FormatterNumber.format(rapidPresses)).append("\n")
          .append("Burst Frequency: ").append(String.format(Locale.US, "%.1f%%", rapidPercentage)).append("\n\n")
          .append("High-speed bursts indicate familiar word patterns.\n")
          .append("Usually occur with frequently-used phrases.");
        return sb;
    }

    static {
        register(INSTANCE);
    }
}

