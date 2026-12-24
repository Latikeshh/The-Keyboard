package com.laki.keyboard.games.wordboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.laki.keyboard.utils.Method;
import java.util.ArrayList;
import java.util.List;

public class WordTargetView extends View {
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    
    private List<String> targetWords = new ArrayList<>();
    private List<String> foundWords = new ArrayList<>();
    
    private final float padding = 8f;
    private final float margin = 12f;
    private final float chipHeight = 36f;
    private final float cornerRadius = 18f;

    public WordTargetView(Context context) {
        this(context, null);
    }

    public WordTargetView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setFakeBoldText(true);
        
        checkPaint.setColor(WordBoardConstants.COLOR_FOUND);
        checkPaint.setStrokeWidth(3f);
        checkPaint.setStyle(Paint.Style.STROKE);
        checkPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setWords(List<String> targetWords, List<String> foundWords) {
        this.targetWords = targetWords != null ? targetWords : new ArrayList<>();
        this.foundWords = foundWords != null ? foundWords : new ArrayList<>();
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        if (width <= 0) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }
        
        // Calculate required height based on wrapping chips
        float currentX = Method.dpToPx(getContext(), margin);
        float currentY = Method.dpToPx(getContext(), margin);
        float chipH = Method.dpToPx(getContext(), chipHeight);
        float spacing = Method.dpToPx(getContext(), 8);
        
        textPaint.setTextSize(Method.dpToPx(getContext(), 14));
        
        for (String word : targetWords) {
            float wordWidth = textPaint.measureText(word) + Method.dpToPx(getContext(), 32); // Word + icon space
            if (currentX + wordWidth > width - Method.dpToPx(getContext(), margin)) {
                currentX = Method.dpToPx(getContext(), margin);
                currentY += chipH + spacing;
            }
            currentX += wordWidth + spacing;
        }
        
        int totalHeight = (int) (currentY + chipH + Method.dpToPx(getContext(), margin));
        setMeasuredDimension(width, totalHeight);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (targetWords == null || targetWords.isEmpty()) return;

        float currentX = Method.dpToPx(getContext(), margin);
        float currentY = Method.dpToPx(getContext(), margin);
        float chipH = Method.dpToPx(getContext(), chipHeight);
        float spacing = Method.dpToPx(getContext(), 8);
        float radius = Method.dpToPx(getContext(), cornerRadius);
        
        textPaint.setTextSize(Method.dpToPx(getContext(), 14));
        float textOffset = (textPaint.descent() + textPaint.ascent()) / 2;

        for (String word : targetWords) {
            boolean isFound = foundWords.contains(word.toUpperCase());
            float wordWidth = textPaint.measureText(word) + Method.dpToPx(getContext(), 32);
            
            if (currentX + wordWidth > getWidth() - Method.dpToPx(getContext(), margin)) {
                currentX = Method.dpToPx(getContext(), margin);
                currentY += chipH + spacing;
            }

            RectF chipRect = new RectF(currentX, currentY, currentX + wordWidth, currentY + chipH);
            
            // Draw Chip Background
            bgPaint.setColor(isFound ? 0x3300E676 : 0x1AFFFFFF);
            bgPaint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(chipRect, radius, radius, bgPaint);
            
            // Draw Border if found
            if (isFound) {
                bgPaint.setStyle(Paint.Style.STROKE);
                bgPaint.setStrokeWidth(Method.dpToPx(getContext(), 1));
                bgPaint.setColor(WordBoardConstants.COLOR_FOUND);
                canvas.drawRoundRect(chipRect, radius, radius, bgPaint);
                bgPaint.setStyle(Paint.Style.FILL);
            }

            // Draw Checkmark or Bullet
            float iconSize = Method.dpToPx(getContext(), 12);
            float iconX = currentX + Method.dpToPx(getContext(), 10);
            float iconY = currentY + chipH / 2;
            
            if (isFound) {
                canvas.drawLine(iconX, iconY, iconX + iconSize/3, iconY + iconSize/3, checkPaint);
                canvas.drawLine(iconX + iconSize/3, iconY + iconSize/3, iconX + iconSize, iconY - iconSize/3, checkPaint);
            } else {
                bgPaint.setColor(0x88FFFFFF);
                canvas.drawCircle(iconX + iconSize/2, iconY, Method.dpToPx(getContext(), 3), bgPaint);
            }

            // Draw Text
            textPaint.setColor(isFound ? Color.WHITE : 0xBBFFFFFF);
            canvas.drawText(word, currentX + Method.dpToPx(getContext(), 26), currentY + chipH / 2 - textOffset, textPaint);

            currentX += wordWidth + spacing;
        }
    }
}

