package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.Locale;

public class UsageGraphInfo extends GraphInfo {
    public static final UsageGraphInfo INSTANCE = new UsageGraphInfo();

    private UsageGraphInfo() {
        super(new String[]{"usage", "intensity"}, 0, Graphs.COLOR_PURPLE, "Engagement Metrics");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        return tracker.getDailyActivity();
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        long usageMinutes = tracker.getUsageMinutes();
        long totalKeys = tracker.getTotalKeys();
        float avgKeysPerMin = usageMinutes > 0 ? (float)totalKeys / usageMinutes : 0;
        sb.append("Engagement Metrics:\n")
          .append("Total Usage: ").append(usageMinutes).append(" minutes\n")
          .append("Total Keystrokes: ").append(FormatterNumber.format(totalKeys)).append("\n")
          .append("Avg Keys/Minute: ").append(String.format(Locale.US, "%.0f", avgKeysPerMin)).append("\n\n")
          .append("Peak usage periods reveal your most active hours.\n")
          .append("Schedule focused work during high-engagement times.");
        return sb;
    }

    static {
        register(INSTANCE);
    }
}

