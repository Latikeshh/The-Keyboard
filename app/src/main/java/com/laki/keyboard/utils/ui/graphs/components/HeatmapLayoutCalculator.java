package com.laki.keyboard.utils.ui.graphs.components;

import android.graphics.RectF;

/**
 * HeatmapLayoutCalculator - Handles precise layout calculations for 24-hour heatmap
 * Ensures proper spacing between rows, labels, and maintains zero overlap in all activities
 * Adaptively adjusts spacing based on available bounds
 */
public class HeatmapLayoutCalculator {

    public static class LayoutDimensions {
        public float boxWidth;
        public float boxHeight;
        public float boxGap;        // Gap between columns
        public float rowGap;        // Gap between rows (with labels)
        public float labelHeight;   // Height reserved for labels
        public float startX;        // Starting X position
        public float startY;        // Starting Y position
    }

    /**
     * Calculates precise layout dimensions with adaptive spacing
     * Guarantees NO overlap between rows in all conditions
     */
    public static LayoutDimensions calculate(RectF bounds, boolean hasTitle, float density) {
        LayoutDimensions dims = new LayoutDimensions();
        
        // Adaptive margins based on density
        float leftMargin = 10 * density;
        float rightMargin = 10 * density;
        float topMargin = 12 * density;
        float bottomMargin = 12 * density;
        float columnGap = 3 * density;
        
        // CRITICAL: Ensure sufficient label and row spacing
        float labelHeight = 16 * density;           // Space for hour labels
        float betweenRowSpace = 25 * density;       // GUARANTEED gap between rows - increased
        
        dims.boxGap = columnGap;
        dims.labelHeight = labelHeight;
        
        // Title space
        float titleSpace = hasTitle ? 30 * density : 0;
        
        // ===== WIDTH CALCULATION =====
        float availableWidth = bounds.width() - leftMargin - rightMargin;
        float totalColumnGaps = 11 * columnGap;
        dims.boxWidth = (availableWidth - totalColumnGaps) / 12;
        
        // ===== HEIGHT CALCULATION - ADAPTIVE & NO OVERLAP GUARANTEE =====
        float totalHeight = bounds.height();
        float fixedContent = topMargin + bottomMargin + titleSpace;
        
        // Space absolutely required: 2 rows of labels + guaranteed gap
        float minRequiredForLabelsAndGap = (labelHeight * 2) + betweenRowSpace;
        
        // Remaining space for boxes
        float remainingForBoxes = totalHeight - fixedContent - minRequiredForLabelsAndGap;
        
        // If space is tight, ensure boxes get fair share (minimum 30dp per box)
        float minBoxHeight = 25 * density;
        if (remainingForBoxes / 2 < minBoxHeight) {
            remainingForBoxes = minBoxHeight * 2; // Use minimum
        }
        
        dims.boxHeight = remainingForBoxes / 2;
        
        // ===== CRITICAL ROW GAP CALCULATION =====
        // This ensures second row never overlaps with first row's labels
        // Row 0 ends at: boxHeight + labelHeight
        // Row 1 must start at least: boxHeight + labelHeight + 25dp
        dims.rowGap = labelHeight + betweenRowSpace;
        
        // Starting positions
        dims.startX = bounds.left + leftMargin;
        dims.startY = bounds.top + topMargin + titleSpace;
        
        return dims;
    }

    /**
     * Calculates the position of a specific box in the heatmap
     * Prevents overlap by using row-based positioning
     */
    public static float[] getBoxPosition(int hourIndex, LayoutDimensions dims, float startX, float startY) {
        int col = hourIndex % 12;      // Column: 0-11
        int row = hourIndex / 12;      // Row: 0-1
        
        // X position: standard column layout
        float x = startX + col * (dims.boxWidth + dims.boxGap);
        
        // Y position: SAFE row spacing with rowGap protection
        float y = startY + row * (dims.boxHeight + dims.rowGap);
        
        return new float[]{x, y};
    }

    /**
     * Calculates label position for a box below the box
     */
    public static float[] getLabelPosition(float boxX, float boxY, float boxWidth, float boxHeight) {
        float labelX = boxX + boxWidth / 2;      // Centered under box
        float labelY = boxY + boxHeight + 7 * 1.0f; // Below box
        
        return new float[]{labelX, labelY};
    }

    /**
     * Validates that rows don't overlap - debugging helper
     * Returns true if layout is safe, false if overlap detected
     */
    public static boolean validateNoOverlap(LayoutDimensions dims) {
        // Row 0 content range: [0, boxHeight + labelHeight]
        // Row 1 content range: [boxHeight + rowGap, boxHeight + rowGap + boxHeight + labelHeight]
        
        float row0BottomEdge = dims.boxHeight + dims.labelHeight;
        float row1TopEdge = dims.rowGap;
        
        // Safe if row1 starts after row0 ends
        boolean isSafe = row1TopEdge >= row0BottomEdge + (2 * 1.0f); // 2dp buffer
        
        return isSafe;
    }

    /**
     * Gets diagnostic information for debugging layout issues
     */
    public static String getDiagnostics(LayoutDimensions dims) {
        float row0End = dims.boxHeight + dims.labelHeight;
        float row1Start = dims.rowGap;
        float gap = row1Start - row0End;
        
        return String.format(
            "BoxH:%.1f Label:%.1f RowGap:%.1f | Row0End:%.1f Row1Start:%.1f Gap:%.1f Safe:%s",
            dims.boxHeight, dims.labelHeight, dims.rowGap,
            row0End, row1Start, gap,
            gap > 0 ? "YES" : "NO"
        );
    }
}
