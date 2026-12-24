package com.laki.keyboard.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.laki.keyboard.utils.bubble.svg.SvgPathCaseLibrary;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BubbleView extends View {
    private final RectF tempRect = new RectF();
    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final float STROKE_RATIO = 0.026f;
    private static final float CELL_GAP_RATIO = 0.05f; // Tighter default gaps
    private static final float CELL_PADDING_RATIO = 0.92f; // More fill
    private String previewText = "";

    public BubbleView(Context context) {
        super(context);
        init();
    }

    public BubbleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BubbleView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        cardPaint.setStyle(Paint.Style.FILL);
        cardPaint.setColor(0xFF121214);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setColor(0x33FFFFFF);
        borderPaint.setStrokeWidth(dp(1f));

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(0xFF2196F3);

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setColor(0xFF000000);
    }

    public void setPreviewText(String previewText) {
        this.previewText = previewText == null ? "" : previewText;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) {
            return;
        }

        float corner = dp(18f);
        tempRect.set(0f, 0f, w, h);
        canvas.drawRoundRect(tempRect, corner, corner, cardPaint);
        canvas.drawRoundRect(tempRect, corner, corner, borderPaint);

        float padX = dp(10f);
        float padY = dp(8f);
        tempRect.set(padX, padY, w - padX, h - padY);
        drawSvgPreview(canvas, tempRect, previewText);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private void drawSvgPreview(Canvas canvas, RectF bounds, String value) {
        drawBubbleGlyphText(
                canvas,
                bounds,
                value,
                fillPaint,
                strokePaint.getColor(),
                CELL_GAP_RATIO,
                CELL_PADDING_RATIO,
                STROKE_RATIO
        );
    }

    public static void drawBubbleGlyphText(Canvas canvas, RectF bounds, String value, int fillColor, int strokeColor) {
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(fillColor);
        drawBubbleGlyphText(canvas, bounds, value, fill, strokeColor, CELL_GAP_RATIO, CELL_PADDING_RATIO, STROKE_RATIO);
    }

    public static void drawBubbleGlyphText(Canvas canvas, RectF bounds, String value, Paint fillPaint, int strokeColor) {
        drawBubbleGlyphText(canvas, bounds, value, fillPaint, strokeColor, CELL_GAP_RATIO, CELL_PADDING_RATIO, STROKE_RATIO);
    }

    public static void drawBubbleGlyphText(
            Canvas canvas,
            RectF bounds,
            String value,
            Paint fillPaint,
            int strokeColor,
            float cellGapRatio,
            float cellPaddingRatio,
            float strokeRatio
    ) {
        if (canvas == null || bounds == null || value == null || value.isEmpty()) {
            return;
        }

        List<BubbleGlyphRun> runs = buildGlyphRuns(value.toUpperCase(Locale.US));
        if (runs.isEmpty()) {
            return;
        }

        int count = runs.size();
        int gaps = Math.max(0, count - 1);

        // Calculate total relative width based on aspect ratios
        float totalRelativeWidth = 0;
        for (int i = 0; i < count; i++) {
            BubbleGlyphRun run = runs.get(i);
            float aspect = run.bounds.width() / Math.max(1f, run.bounds.height());
            // Clamp aspect for consistent bubble feel
            aspect = Math.max(0.35f, Math.min(1.2f, aspect));
            totalRelativeWidth += aspect;
        }
        totalRelativeWidth += cellGapRatio * gaps;

        // Determine the unit size (height of a character)
        float unitSize = Math.min(bounds.height(), bounds.width() / totalRelativeWidth);
        if (unitSize <= 0f) return;

        float gapPx = unitSize * cellGapRatio;
        float strokeWidthPx = Math.max(1.5f, unitSize * strokeRatio);
        float centerY = bounds.centerY();

        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setColor(strokeColor);

        float[] charScales = new float[count];
        float[] charWidths = new float[count];
        float contentWidth = 0;

        for (int i = 0; i < count; i++) {
            BubbleGlyphRun run = runs.get(i);
            float scale = (unitSize * cellPaddingRatio) / Math.max(1f, run.bounds.height());
            charScales[i] = scale;
            charWidths[i] = run.bounds.width() * scale;
            contentWidth += charWidths[i];
        }
        contentWidth += gapPx * gaps;

        float xCursor = bounds.left + (bounds.width() - contentWidth) * 0.5f;
        for (int i = 0; i < count; i++) {
            BubbleGlyphRun run = runs.get(i);
            float drawX = xCursor + (charWidths[i] * 0.5f);
            drawGlyph(canvas, run, drawX, centerY, charScales[i], strokeWidthPx, fillPaint, stroke);
            xCursor += charWidths[i] + gapPx;
        }
    }

    private static List<BubbleGlyphRun> buildGlyphRuns(String text) {
        List<BubbleGlyphRun> runs = new ArrayList<>();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ' ') {
                // Space: proportional width
                runs.add(new BubbleGlyphRun(new Path(), new RectF(0, 0, 300, 1000)));
                continue;
            }
            Path glyph = resolveGlyphPath(c);
            if (glyph == null) continue;

            RectF glyphBounds = new RectF();
            glyph.computeBounds(glyphBounds, true);
            
            // Normalize empty or ultra-thin bounds (e.g., 'I', ':', '!')
            if (glyphBounds.width() < 100) {
                float centerX = glyphBounds.centerX();
                if (glyphBounds.isEmpty()) centerX = 500;
                glyphBounds.set(centerX - 120, 0, centerX + 120, 1000);
            }
            
            runs.add(new BubbleGlyphRun(glyph, glyphBounds));
        }
        return runs;
    }

    private static Path resolveGlyphPath(char c) {
        if (c >= 'A' && c <= 'Z') {
            return SvgPathCaseLibrary.getAlphabetPathForLetter(c);
        }
        if (c >= '0' && c <= '9') {
            return SvgPathCaseLibrary.getNumberPathForDigit(c);
        }
        if (c == ':') {
            Path p = new Path();
            p.addCircle(500, 340, 95, Path.Direction.CW);
            p.addCircle(500, 660, 95, Path.Direction.CW);
            return p;
        }
        if (c == '!') {
            Path p = new Path();
            p.addRoundRect(440, 150, 560, 650, 60, 60, Path.Direction.CW);
            p.addCircle(500, 820, 80, Path.Direction.CW);
            return p;
        }
        if (c == '.') {
            Path p = new Path();
            p.addCircle(500, 850, 80, Path.Direction.CW);
            return p;
        }
        if (c == '?') {
            // Simplified bubble '?'
            Path p = new Path();
            p.moveTo(350, 300);
            p.cubicTo(350, 150, 650, 150, 650, 350);
            p.cubicTo(650, 450, 500, 500, 500, 600);
            p.addCircle(500, 820, 80, Path.Direction.CW);
            return p;
        }
        return null;
    }

    private static void drawGlyph(
            Canvas canvas,
            BubbleGlyphRun run,
            float centerX,
            float centerY,
            float scale,
            float strokeWidthPx,
            Paint fill,
            Paint stroke
    ) {
        // Adjust stroke width back to path space
        stroke.setStrokeWidth(strokeWidthPx / Math.max(0.01f, scale));

        canvas.save();
        canvas.translate(centerX, centerY);
        canvas.scale(scale, scale);
        canvas.translate(-run.bounds.centerX(), -run.bounds.centerY());

        canvas.drawPath(run.path, fill);
        if (stroke.getColor() != Color.TRANSPARENT && stroke.getAlpha() > 0) {
            canvas.drawPath(run.path, stroke);
        }
        canvas.restore();
    }
}
