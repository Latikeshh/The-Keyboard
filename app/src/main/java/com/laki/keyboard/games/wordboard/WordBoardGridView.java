package com.laki.keyboard.games.wordboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.laki.keyboard.utils.bubble.svg.SvgPathCaseLibrary;
import com.laki.keyboard.utils.ui.PaintUtils;

import java.util.ArrayList;
import java.util.List;

public class WordBoardGridView extends View {
    private final Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint foundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pathPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pathGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint capsulePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final GlyphData[] GLYPH_CACHE = new GlyphData[26];

    private WordBoardCell[][] grid;
    private int rows, cols;
    private WordSelector wordSelector;
    private float cellSize;
    
    private final List<List<WordBoardCell>> foundWordCapsules = new ArrayList<>();

    public WordBoardGridView(Context context) {
        this(context, null);
    }

    public WordBoardGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        PaintUtils.setupFillPaint(cellPaint, WordBoardConstants.COLOR_CELL_BG);
        PaintUtils.setupTextPaint(getContext(), textPaint, WordBoardConstants.COLOR_TEXT, 0f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
        PaintUtils.setupFillPaint(selectedPaint, WordBoardConstants.COLOR_SELECTED);
        PaintUtils.setupFillPaint(foundPaint, WordBoardConstants.COLOR_FOUND);
        
        PaintUtils.setupStrokePaint(getContext(), pathPaint, WordBoardConstants.COLOR_PATH, 0f);
        PaintUtils.setupStrokePaint(getContext(), pathGlowPaint, WordBoardConstants.COLOR_SELECTED, 0f);
        pathGlowPaint.setAlpha(60);

        PaintUtils.setupStrokePaint(getContext(), gridLinePaint, 0x0DFFFFFF, 1f / getResources().getDisplayMetrics().density);
        PaintUtils.setupFillPaint(capsulePaint, WordBoardConstants.COLOR_FOUND);

        glyphFillPaint.setStyle(Paint.Style.FILL);
        glyphStrokePaint.setStyle(Paint.Style.STROKE);
        glyphStrokePaint.setStrokeJoin(Paint.Join.ROUND);
        glyphStrokePaint.setStrokeCap(Paint.Cap.ROUND);

        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setGrid(WordBoardCell[][] grid, WordSelector wordSelector) {
        this.grid = grid;
        if (grid != null) {
            this.rows = grid.length;
            this.cols = grid[0].length;
        }
        this.wordSelector = wordSelector;
        this.foundWordCapsules.clear();
        invalidate();
    }

    public void addFoundWord(List<WordBoardCell> cells) {
        foundWordCapsules.add(new ArrayList<>(cells));
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(width, width);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (grid == null || cols == 0) return;

        cellSize = (float) getWidth() / cols;
        
        drawBackgroundGrid(canvas);
        drawFoundWordCapsules(canvas);
        drawSelectionPath(canvas);
        drawCells(canvas);
    }

    private void drawBackgroundGrid(Canvas canvas) {
        canvas.drawColor(WordBoardConstants.COLOR_BG);
        for (int i = 0; i <= cols; i++) {
            canvas.drawLine(i * cellSize, 0, i * cellSize, getHeight(), gridLinePaint);
        }
        for (int i = 0; i <= rows; i++) {
            canvas.drawLine(0, i * cellSize, getWidth(), i * cellSize, gridLinePaint);
        }
    }

    private void drawFoundWordCapsules(Canvas canvas) {
        for (List<WordBoardCell> word : foundWordCapsules) {
            if (word.isEmpty()) continue;
            
            WordBoardCell first = word.get(0);
            WordBoardCell last = word.get(word.size() - 1);
            
            float x1 = first.col * cellSize + cellSize / 2;
            float y1 = first.row * cellSize + cellSize / 2;
            float x2 = last.col * cellSize + cellSize / 2;
            float y2 = last.row * cellSize + cellSize / 2;

            capsulePaint.setColor(WordBoardConstants.COLOR_FOUND);
            capsulePaint.setAlpha(80);
            
            float radius = cellSize * 0.45f;
            capsulePaint.setStrokeWidth(radius * 2);
            capsulePaint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawLine(x1, y1, x2, y2, capsulePaint);
        }
    }

    private void drawSelectionPath(Canvas canvas) {
        if (wordSelector == null) return;
        List<WordBoardCell> selected = wordSelector.getSelectedCells();
        if (selected.size() < 1) return;

        Path path = new Path();
        for (int i = 0; i < selected.size(); i++) {
            WordBoardCell cell = selected.get(i);
            float x = cell.col * cellSize + cellSize / 2;
            float y = cell.row * cellSize + cellSize / 2;
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }

        pathGlowPaint.setStrokeWidth(cellSize * 0.9f);
        canvas.drawPath(path, pathGlowPaint);

        pathPaint.setStrokeWidth(cellSize * 0.7f);
        canvas.drawPath(path, pathPaint);
    }

    private void drawCells(Canvas canvas) {
        textPaint.setTextSize(cellSize * 0.5f);
        float textOffset = (textPaint.descent() + textPaint.ascent()) / 2;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                WordBoardCell cell = grid[r][c];
                float centerX = c * cellSize + cellSize / 2;
                float centerY = r * cellSize + cellSize / 2;
                
                if (cell.isSelected) {
                    drawStyledCell(canvas, centerX, centerY, cellSize * 0.42f, WordBoardConstants.COLOR_SELECTED);
                } else if (!cell.isFound) {
                    cellPaint.setColor(WordBoardConstants.COLOR_CELL_BG);
                    canvas.drawCircle(centerX, centerY, cellSize * 0.35f, cellPaint);
                }

                if (!drawAlphabetGlyph(canvas, cell.letter, centerX, centerY, cell.isFound)) {
                    textPaint.setColor(cell.isFound ? Color.WHITE : WordBoardConstants.COLOR_TEXT);
                    canvas.drawText(String.valueOf(cell.letter), centerX, centerY - textOffset, textPaint);
                }
            }
        }
    }

    private boolean drawAlphabetGlyph(Canvas canvas, char rawLetter, float centerX, float centerY, boolean isFound) {
        char letter = Character.toUpperCase(rawLetter);
        if (letter < 'A' || letter > 'Z') {
            return false;
        }

        GlyphData glyph = getGlyphData(letter);
        if (glyph == null) {
            return false;
        }

        float targetSide = cellSize * 0.52f;
        float scale = Math.min(targetSide / glyph.bounds.width(), targetSide / glyph.bounds.height());
        if (scale <= 0f) {
            return false;
        }

        glyphFillPaint.setColor(isFound ? Color.WHITE : WordBoardConstants.COLOR_TEXT);
        glyphStrokePaint.setColor(isFound ? 0x3A000000 : 0x52000000);
        glyphStrokePaint.setStrokeWidth(Math.max(1f, cellSize * 0.03f) / Math.max(0.01f, scale));

        canvas.save();
        canvas.translate(centerX, centerY);
        canvas.scale(scale, scale);
        canvas.translate(-glyph.bounds.centerX(), -glyph.bounds.centerY());
        canvas.drawPath(glyph.path, glyphFillPaint);
        canvas.drawPath(glyph.path, glyphStrokePaint);
        canvas.restore();
        return true;
    }

    private GlyphData getGlyphData(char letter) {
        int index = letter - 'A';
        GlyphData cached = GLYPH_CACHE[index];
        if (cached != null) {
            return cached;
        }

        Path path = SvgPathCaseLibrary.getAlphabetPathForLetter(letter);
        if (path == null) {
            return null;
        }

        RectF bounds = new RectF();
        path.computeBounds(bounds, true);
        if (bounds.width() <= 0f || bounds.height() <= 0f) {
            return null;
        }

        GlyphData data = new GlyphData(path, bounds);
        GLYPH_CACHE[index] = data;
        return data;
    }

    private static final class GlyphData {
        final Path path;
        final RectF bounds;

        GlyphData(Path path, RectF bounds) {
            this.path = path;
            this.bounds = bounds;
        }
    }

    private void drawStyledCell(Canvas canvas, float x, float y, float r, int color) {
        PaintUtils.applyShadow(null, cellPaint, cellSize * 0.1f / getResources().getDisplayMetrics().density, 0, 0, color);
        cellPaint.setColor(color);
        canvas.drawCircle(x, y, r, cellPaint);
        cellPaint.clearShadowLayer();

        int darkColor = manipulateColor(color, 0.7f);
        int[] gradientColors = {color, darkColor};
        PaintUtils.setGradient(cellPaint, x - r, y - r, x + r, y + r, gradientColors, Shader.TileMode.CLAMP);
        canvas.drawCircle(x, y, r, cellPaint);
        cellPaint.setShader(null);
    }

    private int manipulateColor(int color, float factor) {
        int a = Color.alpha(color);
        int r = Math.round(Color.red(color) * factor);
        int g = Math.round(Color.green(color) * factor);
        int b = Math.round(Color.blue(color) * factor);
        return Color.argb(a, Math.min(r, 255), Math.min(g, 255), Math.min(b, 255));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (grid == null || wordSelector == null) return false;

        float x = event.getX();
        float y = event.getY();
        
        int col = (int) (x / cellSize);
        int row = (int) (y / cellSize);

        if (row < 0 || row >= rows || col < 0 || col >= cols) {
             if (event.getAction() == MotionEvent.ACTION_UP) {
                wordSelector.finishSelection();
                invalidate();
            }
            return true;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                wordSelector.addCell(grid[row][col]);
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                performClick();
                wordSelector.finishSelection();
                invalidate();
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
