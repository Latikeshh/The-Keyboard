package com.laki.keyboard.ui.canvas;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import com.laki.keyboard.utils.ui.graphs.Graphs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Reusable detail graph view that leverages specialized methods in Graphs utility.
 * Supports all unique analytics categories with appropriate visualization types.
 */
public class DetailGraphView extends View {
    private static final float DEFAULT_HEIGHT_DP = 220f;
    private static final float SINGLE_HEATMAP_HEIGHT_DP = 280f;
    private static final float COMPARISON_HEATMAP_HEIGHT_DP = 420f;

    private final float density;
    private final RectF bounds = new RectF();
    
    // Graph Types:
    // 0: Speed Trend (Area), 1: Lexicon (Bars), 2: Errors (Scatter), 
    // 3: Rhythm (Wave), 4: DNA (Radar), 5: Activity (Heatmap), 6: Accuracy (Step), 7: Hourly (Bar)
    private int type = -1; 
    private Object data;
    private String[] labels;
    private int color = 0xFF4285F4;
    private float animProgress = 0f;
    private long startTime;

    public DetailGraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        startTime = System.currentTimeMillis();
    }

    public void setGraphData(int type, Object data, int color) {
        setGraphData(type, data, null, color);
    }

    public void setGraphData(int type, Object data, String[] labels, int color) {
        this.type = type;
        this.data = data;
        this.labels = labels;
        this.color = color;
        this.startTime = System.currentTimeMillis();
        updatePreferredHeight();
        invalidate();
    }

    private void updatePreferredHeight() {
        ViewGroup.LayoutParams layoutParams = getLayoutParams();
        if (layoutParams == null) return;

        int desiredHeight = Math.round(getPreferredHeightDp() * density);
        if (layoutParams.height != desiredHeight) {
            layoutParams.height = desiredHeight;
            setLayoutParams(layoutParams);
        } else {
            requestLayout();
        }
    }

    private float getPreferredHeightDp() {
        if (type == 5) {
            return data instanceof int[][] ? COMPARISON_HEATMAP_HEIGHT_DP : SINGLE_HEATMAP_HEIGHT_DP;
        }
        return DEFAULT_HEIGHT_DP;
    }

    private void updateBounds() {
        if (type == 5) {
            bounds.set(
                10 * density,
                8 * density,
                getWidth() - 10 * density,
                getHeight() - 12 * density
            );
            return;
        }

        bounds.set(
            30 * density,
            40 * density,
            getWidth() - 30 * density,
            getHeight() - 50 * density
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (type == -1) return;

        long elapsed = System.currentTimeMillis() - startTime;
        animProgress = Math.min(1.0f, elapsed / 1000f);
        float t = animProgress * animProgress * (3 - 2 * animProgress);

        updateBounds();

        try {
            switch (type) {
                case 0: // Speed Trend / Session Flow (Area Chart)
                    if (data instanceof Map) {
                        List<Integer> values = new ArrayList<>(((Map<String, Integer>) data).values());
                        Graphs.drawSpeedTrend(canvas, bounds, values, t, color, density);
                    }
                    break;
                case 1: // Lexicon / Vocab (Horizontal Bars)
                    if (data instanceof Map) {
                        Graphs.drawLexiconChart(canvas, bounds, (Map<String, Integer>) data, t, color, density);
                    }
                    break;
                case 2: // Error analysis / Burst / Deletions (Scatter Plot)
                    if (data instanceof Map) {
                        Graphs.drawErrorScatter(canvas, bounds, (Map<String, Integer>) data, t, color, density);
                    }
                    break;
                case 3: // Rhythm / Flow (Animated Wave)
                    Graphs.drawRhythmWave(canvas, bounds, t, color, density);
                    break;
                case 4: // DNA Profile (Radar Chart)
                    if (data instanceof float[] && labels != null) {
                        Graphs.drawRadarChart(canvas, bounds, (float[]) data, labels, t, color, density);
                    }
                    break;
                case 5: // Activity Heatmap / Engagement - 24 hour heatmap with optional comparison
                    if (data instanceof int[]) {
                        Graphs.drawHeatMap(canvas, bounds, (int[]) data, "TODAY", t, color, density);
                    } else if (data instanceof int[][]) {
                        int[][] multi = (int[][]) data;
                        if (multi.length > 0) {
                            float gapBetweenGraphs = 18 * density;
                            float heatmapHeight = (bounds.height() - gapBetweenGraphs) / 2f;

                            @SuppressLint("DrawAllocation") RectF boundsToday = new RectF(
                                bounds.left,
                                bounds.top,
                                bounds.right,
                                bounds.top + heatmapHeight
                            );
                            Graphs.drawHeatMap(canvas, boundsToday, multi[0], "TODAY", t, color, density);

                            if (multi.length > 1) {
                                @SuppressLint("DrawAllocation") RectF boundsYesterday = new RectF(
                                    bounds.left,
                                    boundsToday.bottom + gapBetweenGraphs,
                                    bounds.right,
                                    boundsToday.bottom + gapBetweenGraphs + heatmapHeight
                                );
                                Graphs.drawHeatMap(canvas, boundsYesterday, multi[1], "YESTERDAY", t, color, density);
                            }
                        }
                    }
                    break;
                case 6: // Accuracy Step Graph
                    if (data instanceof List) {
                        Graphs.drawStep(canvas, bounds, (List<Float>) data, t, color, density);
                    }
                    break;
                case 7: // Hourly Bar Graph
                    if (data instanceof List) {
                        Graphs.drawHourlyUsage(canvas, bounds, (List<Float>) data, t, color, density);
                    }
                    break;
            }
        } catch (Exception e) {
            // Silently fail or log
        }

        if (animProgress < 1.0f || type == 3) invalidate();
    }
}
