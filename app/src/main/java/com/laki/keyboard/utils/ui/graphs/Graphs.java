package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.RectF;

import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;

import java.util.List;
import java.util.Map;

/**
 * Graphs Facade - central access point for all graph drawing operations.
 * Maintains backward compatibility while delegating to specialized graph classes.
 */
public class Graphs {
    
    // Export color constants from GraphUtils
    public static final int COLOR_BLUE = GraphUtils.COLOR_BLUE;
    public static final int COLOR_PURPLE = GraphUtils.COLOR_PURPLE;
    public static final int COLOR_ORANGE = GraphUtils.COLOR_ORANGE;
    public static final int COLOR_CYAN = GraphUtils.COLOR_CYAN;
    public static final int COLOR_CARD_BG = GraphUtils.COLOR_CARD_BG;
    public static final int COLOR_TEXT_DIM = GraphUtils.COLOR_TEXT_DIM;
    
    // Speed Trend Graph - requires List<Integer>
    public static void drawSpeedTrend(Canvas canvas, RectF bounds, List<Integer> data, float progress, int color, float density) {
        SpeedTrendGraph.draw(canvas, bounds, data, progress, color, density);
    }
    
    // Glow Line Graph - requires List<Integer>
    public static void drawGlowLine(Canvas canvas, RectF bounds, List<Integer> data, float progress, int color, float density) {
        GlowLineGraph.draw(canvas, bounds, data, progress, color, density);
    }
    
    // Pie Chart Graph - requires correct and error values
    public static void drawPieChart(Canvas canvas, RectF bounds, float correct, float error, float density) {
        PieChartGraph.draw(canvas, bounds, correct, error, density);
    }
    
    // Accuracy Bar Graph - requires accuracy value and progress
    public static void drawAccuracyBar(Canvas canvas, RectF bounds, float accuracy, float progress, float density) {
        AccuracyBarGraph.draw(canvas, bounds, accuracy, progress, density);
    }
    
    // Error Scatter Graph - requires map of error patterns
    public static void drawErrorScatter(Canvas canvas, RectF bounds, Map<String, Integer> data, float progress, int color, float density) {
        ErrorScatterGraph.draw(canvas, bounds, data, progress, color, density);
    }
    
    // Lexicon Chart Graph - requires map of word frequencies
    public static void drawLexiconChart(Canvas canvas, RectF bounds, Map<String, Integer> data, float progress, int color, float density) {
        LexiconChartGraph.draw(canvas, bounds, data, progress, color, density);
    }
    
    // Rhythm Wave Graph - animates with time
    public static void drawRhythmWave(Canvas canvas, RectF bounds, float progress, int color, float density) {
        RhythmWaveGraph.draw(canvas, bounds, progress, color, density);
    }
    
    // Radar Chart Graph - requires array of values and labels
    public static void drawRadarChart(Canvas canvas, RectF bounds, float[] values, String[] labels, float progress, int color, float density) {
        RadarChartGraph.draw(canvas, bounds, values, labels, progress, color, density);
    }
    
    // Heat Map Graph - requires int array of data
    public static void drawHeatMap(Canvas canvas, RectF bounds, int[] data, float progress, int color, float density) {
        HeatMapGraph.draw(canvas, bounds, data, progress, color, density);
    }
    
    // Heat Map Graph with title
    public static void drawHeatMap(Canvas canvas, RectF bounds, int[] data, String title, float progress, int color, float density) {
        HeatMapGraph.draw(canvas, bounds, data, title, progress, color, density);
    }
    
    // Step Graph - requires List<Float>
    public static void drawStep(Canvas canvas, RectF bounds, List<Float> data, float progress, int color, float density) {
        StepGraph.draw(canvas, bounds, data, progress, color, density);
    }
    
    // Circular Progress Graph - requires current, target, color, label
    public static void drawCircularProgress(Canvas canvas, RectF bounds, float current, float target, int color, String label, float density) {
        CircularProgressGraph.draw(canvas, bounds, current, target, color, label, density);
    }
    
    // Hourly Usage Graph - requires hourly data as List<Float>
    public static void drawHourlyUsage(Canvas canvas, RectF bounds, List<Float> hourlyData, float progress, int color, float density) {
        HourlyUsageGraph.draw(canvas, bounds, hourlyData, progress, color, density);
    }
    
    // Helper method to draw "no data" state
    public static void drawNoData(Canvas canvas, RectF bounds, String message, float density) {
        GraphUtils.drawNoData(canvas, bounds, message, density);
    }
}
