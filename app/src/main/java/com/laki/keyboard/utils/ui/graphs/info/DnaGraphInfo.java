package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.Locale;

public class DnaGraphInfo extends GraphInfo {
    public static final DnaGraphInfo INSTANCE = new DnaGraphInfo();

    private DnaGraphInfo() {
        super(new String[]{"dna", "profile", "performance"}, 4, Graphs.COLOR_BLUE, "Digital DNA Profile");
    }

    @Override
    public Object getGraphData(KeyboardAnalyticsTracker tracker) {
        float[] profileValues = { 
            Math.min(1.0f, tracker.getWpm() / 100f), 
            tracker.getAccuracy() / 100f, 
            Math.min(1.0f, tracker.getTotalWords() / 5000f), 
            Math.min(1.0f, (float) tracker.getUsageMinutes() / 1440f), 
            1.0f 
        };
        return profileValues;
    }

    @Override
    public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
        sb.append("Digital DNA Profile:\n")
          .append("Typing Speed: ").append(tracker.getWpm()).append(" WPM\n")
          .append("Accuracy Rate: ").append(String.format(Locale.US, "%.2f%%", tracker.getAccuracy())).append("\n")
          .append("Vocabulary: ").append(FormatterNumber.format(tracker.getTotalWords())).append(" words\n")
          .append("Total Keystrokes: ").append(FormatterNumber.format(tracker.getTotalKeys())).append("\n\n")
          .append("Your unique digital signature combines speed, precision,\n")
          .append("and vocabulary richness in a personalized profile.");
        return sb;
    }

    @Override
    public String[] getExtraLabels() {
        return new String[]{"SPEED", "PRECISION", "VOCAB", "TIME", "STABILITY"};
    }

    static {
        register(INSTANCE);
    }
}

