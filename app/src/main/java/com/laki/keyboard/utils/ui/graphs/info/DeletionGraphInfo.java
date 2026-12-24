package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.Locale;

public class DeletionGraphInfo extends GraphInfo {
    public static final DeletionGraphInfo INSTANCE = new DeletionGraphInfo();

    private DeletionGraphInfo() {
        super(new String[]{"deletion", "behavior"}, 2, Graphs.COLOR_ORANGE, "Deletion Behavior");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        return tracker.getMistypedLetters(5);
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        long backspaces = tracker.getBackspaceCount();
        long totalKeys = tracker.getTotalKeys();
        float deletePercentage = totalKeys > 0 ? (float)backspaces / totalKeys * 100 : 0;
        sb.append("Deletion Behavior:\n")
          .append("Characters Removed: ").append(FormatterNumber.format(backspaces)).append("\n")
          .append("Delete Rate: ").append(String.format(Locale.US, "%.2f%%", deletePercentage)).append("\n\n")
          .append("Deletion patterns optimize auto-correct algorithms.\n")
          .append("High awareness of errors shows strong attention quality.");
        return sb;
    }

    static {
        register(INSTANCE);
    }
}

