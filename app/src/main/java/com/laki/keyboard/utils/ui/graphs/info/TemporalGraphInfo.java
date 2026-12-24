package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;

public class TemporalGraphInfo extends GraphInfo {
    public static final TemporalGraphInfo INSTANCE = new TemporalGraphInfo();

    private TemporalGraphInfo() {
        super(new String[]{"temporal", "history", "engagement", "insight"}, 5, Graphs.COLOR_CYAN, "Temporal Patterns");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        int[] today = tracker.getHourlyActivity();
        if (today == null || today.length < 24) {
            today = new int[24];
        }
        return today;
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        int[] today = tracker.getHourlyActivity() != null ? tracker.getHourlyActivity() : new int[24];
        int peakHour = 0, peakValue = 0, totalKeys = 0;
        int morningKeys = 0, afternoonKeys = 0, eveningKeys = 0;
        for (int i = 0; i < 24; i++) {
            totalKeys += today[i];
            if (today[i] > peakValue) {
                peakValue = today[i];
                peakHour = i;
            }
            if (i >= 6 && i < 12) morningKeys += today[i];
            if (i >= 12 && i < 18) afternoonKeys += today[i];
            if (i >= 18 || i < 6) eveningKeys += today[i];
        }
        String peakTimeStr = formatHour(peakHour);
        String mostActiveTime = getMostActiveTimeOfDay(morningKeys, afternoonKeys, eveningKeys);
        sb.append("📊 TEMPORAL PATTERNS:\n")
          .append("Peak Activity: ").append(peakTimeStr).append(" (").append(peakValue).append(" keys)\n")
          .append("Total Keystrokes: ").append(totalKeys).append("\n")
          .append("Most Active Period: ").append(mostActiveTime).append("\n\n")
          .append("Morning (6am-12pm): ").append(morningKeys).append(" keys\n\n")
          .append("Afternoon (12pm-6pm): ").append(afternoonKeys).append(" keys \n\n")
          .append("Evening (6pm-6am): ").append(eveningKeys).append(" keys\n\n")
          .append("💡 INSIGHTS:\n")
          .append("Your keyboard shows clear activity peaks that match your daily routine.\n")
          .append("The heatmap reveals when you're most productive—use this to schedule focused work during peak hours.");
        return sb;
    }

    private String formatHour(int hour) {
        if (hour == 0) return "12:00 AM";
        if (hour < 12) return hour + ":00 AM";
        if (hour == 12) return "12:00 PM";
        return (hour - 12) + ":00 PM";
    }

    private String getMostActiveTimeOfDay(int morning, int afternoon, int evening) {
        if (morning >= afternoon && morning >= evening) return "Morning (6am-12pm)";
        if (afternoon >= evening) return "Afternoon (12pm-6pm)";
        return "Evening (6pm-6am)";
    }

    static {
        register(INSTANCE);
    }
}

