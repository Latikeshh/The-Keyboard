package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

public class SpeedGraphInfo extends GraphInfo {
    public static final SpeedGraphInfo INSTANCE = new SpeedGraphInfo();

    private SpeedGraphInfo() {
        super(new String[]{"speed"}, 0, Graphs.COLOR_PURPLE, "Speed Analytics");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        return tracker.getDailyActivity();
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        long totalKeys = tracker.getTotalKeys();
        long totalWords = tracker.getTotalWords();
        long avgKeysPerWord = totalWords > 0 ? totalKeys / totalWords : 0;
        sb.append("Speed Analytics:\n")
          .append("Current WPM: ").append(tracker.getWpm()).append(" words/min\n")
          .append("Total Words Typed: ").append(FormatterNumber.format(totalWords)).append("\n")
          .append("Total Keystrokes: ").append(FormatterNumber.format(totalKeys)).append("\n")
          .append("Avg Keys per Word: ").append(avgKeysPerWord).append("\n\n")
          .append("Your typing velocity demonstrates processing efficiency.\n")
          .append("Steady flow and consistent rhythm enhance output quality.");
        return sb;
    }

    static {
        register(INSTANCE);
    }
}

