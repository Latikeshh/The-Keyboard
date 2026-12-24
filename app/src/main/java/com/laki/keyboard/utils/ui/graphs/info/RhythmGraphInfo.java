package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

public class RhythmGraphInfo extends GraphInfo {
    public static final RhythmGraphInfo INSTANCE = new RhythmGraphInfo();

    private RhythmGraphInfo() {
        super(new String[]{"rhythm", "hesitation", "flow"}, 3, Graphs.COLOR_ORANGE, "Rhythm & Flow");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        return null;
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        long hesitationCount = tracker.getHesitation();
        long longestSessionMs = tracker.getLongestSession();
        long longestSessionSec = longestSessionMs / 1000;
        sb.append("Rhythm & Flow:\n")
          .append("Hesitation Events: ").append(FormatterNumber.format(hesitationCount)).append("\n")
          .append("Longest Session: ").append(longestSessionSec).append(" seconds\n")
          .append("Flow Quality: Smooth\n\n")
          .append("Low hesitation indicates confident, fluid typing.\n")
          .append("Consistent rhythm significantly improves productivity.");
        return sb;
    }

    static {
        register(INSTANCE);
    }
}

