package com.laki.keyboard.utils.ui.graphs.info;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.validators.FormatterNumber;

import java.util.ArrayList;
import java.util.List;

public abstract class GraphInfo {
    protected final String[] keywords;
    protected final int graphType;
    protected final int color;
    protected final String titlePrefix;

    protected GraphInfo(String[] keywords, int graphType, int color, String titlePrefix) {
        this.keywords = keywords;
        this.graphType = graphType;
        this.color = color;
        this.titlePrefix = titlePrefix;
    }

    public abstract Object getGraphData(KeyboardAnalyticsTracker tracker);
    public abstract StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb);

    public boolean matches(String lowerTitle) {
        for (String keyword : keywords) {
            if (lowerTitle.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public int getGraphType() { return graphType; }
    public int getColor() { return color; }
    public String getTitlePrefix() { return titlePrefix; }

    public String[] getExtraLabels() {
        return null;
    }

    private static final List<GraphInfo> ALL_INFOS = new ArrayList<>();

    public static GraphInfo getByKeywords(String lowerTitle) {
        GraphInfo best = DEFAULT;
        int bestScore = 0;
        for (GraphInfo info : ALL_INFOS) {
            int score = info.score(lowerTitle);
            if (score > bestScore) {
                bestScore = score;
                best = info;
            }
        }
        return best;
    }

    public int score(String lowerTitle) {
        int score = 0;
        for (String keyword : keywords) {
            if (lowerTitle.contains(keyword)) {
                score++;
            }
        }
        return score;
    }

    // Register all subclasses automatically via static init
    public static final GraphInfo DEFAULT = new GraphInfo(new String[]{}, 0, Graphs.COLOR_BLUE, "Default") {
        @Override
        public Object getGraphData(KeyboardAnalyticsTracker tracker) { return tracker.getDailyActivity(); }
        @Override
        public StringBuilder buildEnrichedStats(KeyboardAnalyticsTracker tracker, StringBuilder sb) {
            sb.append("Intelligence Summary:\n")
              .append("Activity recorded: ").append(FormatterNumber.format(tracker.getTotalKeys())).append(" keystrokes.\n\n")
              .append("Your data is being analyzed to provide more specific insights in this category.");
            return sb;
        }
    };

    static {
        ALL_INFOS.add(SpeedGraphInfo.INSTANCE);
        ALL_INFOS.add(AccuracyGraphInfo.INSTANCE);
        ALL_INFOS.add(CorrectionGraphInfo.INSTANCE);
        ALL_INFOS.add(VocabGraphInfo.INSTANCE);
        ALL_INFOS.add(UsageGraphInfo.INSTANCE);
        ALL_INFOS.add(RhythmGraphInfo.INSTANCE);
        ALL_INFOS.add(BurstGraphInfo.INSTANCE);
        ALL_INFOS.add(DeletionGraphInfo.INSTANCE);
        ALL_INFOS.add(TemporalGraphInfo.INSTANCE);
        ALL_INFOS.add(DnaGraphInfo.INSTANCE);
    }

    // Subclasses must call this in static initializer
    protected static void register(GraphInfo info) {
        ALL_INFOS.add(info);
    }
}

