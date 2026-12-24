package com.laki.keyboard.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.ViewConfiguration;
import android.widget.OverScroller;

import com.laki.keyboard.models.HelpItem;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.ArrayList;
import java.util.List;

public class HelpCanvasView extends BaseCanvasView {

    private final List<HelpItem> helpItems = new ArrayList<>();
    private float scrollY = 0;
    private float maxScrollY = 0;
    private final OverScroller scroller;
    private VelocityTracker velocityTracker;
    private final int touchSlop;
    private float lastTouchY;
    private boolean isScrolling = false;

    private int textColor, bgColor, cardColor, accentColor;
    private final float toolbarHeight;
    private final float padding;

    public interface OnHelpEventListener {
        void onBackClick();
    }

    private OnHelpEventListener listener;

    public HelpCanvasView(Context context) {
        this(context, null);
    }

    public HelpCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        scroller = new OverScroller(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        toolbarHeight = dp(56);
        padding = dp(20);
        updateColors();
        initData();
    }

    public void setOnHelpEventListener(OnHelpEventListener listener) {
        this.listener = listener;
    }

    private void initData() {
        helpItems.add(new HelpItem("Smart AI Suggestions", "Real-time, context-aware word suggestions powered by advanced SymSpell algorithms. Our AI learns your unique vocabulary and slang.", IconType.HINT, "AI Benefit: Type 'helol' and see 'hello' appear instantly."));
        helpItems.add(new HelpItem("Intelligent Auto-Correction", "Advanced AI-driven correction that understands your typing rhythm and personal vocabulary. It detects manual corrections in real-time.", IconType.KEYBOARD, "Smart Tip: Manually fix a word once, and the AI remembers it."));
        helpItems.add(new HelpItem("AI-Powered Calculator", "Perform complex calculations instantly without leaving your chat. Simply type an equation to see the result.", IconType.SYMBOL, "Example: Type '12+4' to see '16' or 'sin(pi/2)' for '1.0'."));
        helpItems.add(new HelpItem("Context-Aware Guessing", "The AI tailors its behavior based on where you type. It offers email domain completions and capitalizes names automatically.", IconType.EDITOR, "Intelligence: Type 'john' in a name field to see 'John'."));
        helpItems.add(new HelpItem("Smart Unit & Data Conversion", "Intelligent measurement detection. Convert weight, volume, length, data, and time on the fly as you type.", IconType.RESIZER, "Examples: '1000g to kg', '1l in ml', '1024mb to gb'."));
        helpItems.add(new HelpItem("Adaptive App Themes", "The keyboard detects the app you are in and automatically changes its color to match the app's brand for a seamless experience.", IconType.PALETTE, "Showcase: Green for WhatsApp, Blue for Facebook."));
        helpItems.add(new HelpItem("Predictive Emoji Engine", "Express yourself better with emoji suggestions that match the sentiment and context of your sentences.", IconType.EMOJI, "AI Perk: Type 'happy' or 'love' to see relevant emojis."));
        helpItems.add(new HelpItem("Diverse Theme Library", "Choose from a wide variety of beautifully crafted themes. Each theme has a unique personality to match your style.", IconType.PALETTE, "Themes: Midnight Blue, Sunset Glow, Matrix."));
        helpItems.add(new HelpItem("Intelligent Clipboard", "Never lose a copied text. The smart clipboard history saves multiple items and suggests them exactly when you need them.", IconType.CLIPBOARD, "Tap the clipboard icon to access your history."));
        helpItems.add(new HelpItem("Precision Text Edit", "AI-assisted cursor control for pixel-perfect editing. Move easily through long texts and perform bulk actions with one tap.", IconType.EDITOR, "Use arrow keys for effortless navigation."));
    }

    @Override
    public void updateColors() {
        textColor = Color.WHITE;
        bgColor = Color.BLACK;
        cardColor = Color.parseColor("#121214");
        accentColor = Color.parseColor("#4285F4");
        invalidate();
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        canvas.drawColor(bgColor);
        
        float topInset = getPaddingTop();
        float fullHeaderHeight = topInset + toolbarHeight;
        
        drawItems(canvas, fullHeaderHeight);
        drawHeader(canvas, topInset, fullHeaderHeight);
    }

    private void drawHeader(Canvas canvas, float topInset, float fullHeaderHeight) {
        // Toolbar background with slight transparency for glass effect if needed
        keyPaint.setColor(0xEE000000);
        canvas.drawRect(0, 0, getWidth(), fullHeaderHeight, keyPaint);

        float centerY = topInset + toolbarHeight / 2f;
        float backSize = dp(24);
        
        // Back Button (Left side)
        RectF backRect = new RectF(padding, centerY - backSize/2, padding + backSize, centerY + backSize/2);
        Icons.setTint(textColor);
        Icons.draw(canvas, IconType.BACK, backRect);
        Icons.clearTint();

        // Title text
        textPaint.setColor(textColor);
        textPaint.setTextSize(dp(20));
        textPaint.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        textPaint.setTextAlign(Paint.Align.LEFT);
        
        float titleBaseline = centerY - ((textPaint.descent() + textPaint.ascent()) / 2);
        canvas.drawText("Help & Features", padding + backSize + dp(16), titleBaseline, textPaint);
        
        // Bottom divider
        keyPaint.setColor(0x22FFFFFF);
        canvas.drawLine(0, fullHeaderHeight - 1, getWidth(), fullHeaderHeight - 1, keyPaint);
    }

    private void drawItems(Canvas canvas, float headerOffset) {
        canvas.save();
        canvas.clipRect(0, headerOffset, getWidth(), getHeight());
        canvas.translate(0, -scrollY + headerOffset);

        float currentY = padding;
        float itemWidth = getWidth() - 2 * padding;

        for (HelpItem item : helpItems) {
            currentY += drawHelpCard(canvas, item, padding, currentY, itemWidth);
            currentY += dp(16);
        }

        maxScrollY = Math.max(0, currentY + padding - (getHeight() - headerOffset - getPaddingBottom()));
        canvas.restore();
    }

    private float drawHelpCard(Canvas canvas, HelpItem item, float x, float y, float w) {
        float cardPadding = dp(20);
        float iconColWidth = dp(40);
        
        TextPaint titlePaint = new TextPaint(textPaint);
        titlePaint.setTextSize(dp(18));
        titlePaint.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        titlePaint.setColor(textColor);
        titlePaint.setTextAlign(Paint.Align.LEFT);
        
        TextPaint descPaint = new TextPaint(textPaint);
        descPaint.setTextSize(dp(14));
        descPaint.setColor(0xFFBBBBBF);
        descPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        
        StaticLayout descLayout = StaticLayout.Builder.obtain(item.getDescription(), 0, item.getDescription().length(), descPaint, (int) (w - 2 * cardPadding))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(dp(4), 1.0f)
                .setIncludePad(false)
                .build();

        TextPaint showcasePaint = new TextPaint(textPaint);
        showcasePaint.setTextSize(dp(12));
        showcasePaint.setColor(accentColor);
        showcasePaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.ITALIC));
        
        StaticLayout showcaseLayout = StaticLayout.Builder.obtain(item.getShowcase(), 0, item.getShowcase().length(), showcasePaint, (int) (w - 2 * cardPadding))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0, 1.0f)
                .setIncludePad(false)
                .build();

        float headerH = dp(32);
        float totalHeight = cardPadding * 2 + headerH + dp(10) + descLayout.getHeight() + dp(12) + showcaseLayout.getHeight();

        RectF cardRect = new RectF(x, y, x + w, y + totalHeight);
        keyPaint.setColor(cardColor);
        canvas.drawRoundRect(cardRect, dp(20), dp(20), keyPaint);
        
        keyPaint.setStyle(Paint.Style.STROKE);
        keyPaint.setColor(0x1AFFFFFF);
        keyPaint.setStrokeWidth(dp(1));
        canvas.drawRoundRect(cardRect, dp(20), dp(20), keyPaint);
        keyPaint.setStyle(Paint.Style.FILL);

        float innerX = x + cardPadding;
        float innerY = y + cardPadding;
        float centerY = innerY + headerH / 2f;
        
        // Icon
        float iconSize = dp(24);
        RectF iconRect = new RectF(innerX, centerY - iconSize/2, innerX + iconSize, centerY + iconSize/2);
        Icons.setTint(textColor);
        Icons.draw(canvas, item.getIcon(), iconRect);
        Icons.clearTint();
        
        // Title
        float titleBaseline = centerY - ((titlePaint.descent() + titlePaint.ascent()) / 2);
        canvas.drawText(item.getTitle(), innerX + iconColWidth, titleBaseline, titlePaint);
        
        innerY += headerH + dp(10);
        
        canvas.save();
        canvas.translate(innerX, innerY);
        descLayout.draw(canvas);
        canvas.restore();
        
        innerY += descLayout.getHeight() + dp(12);
        
        canvas.save();
        canvas.translate(innerX, innerY);
        showcaseLayout.draw(canvas);
        canvas.restore();

        return totalHeight;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (velocityTracker == null) velocityTracker = VelocityTracker.obtain();
        velocityTracker.addMovement(event);
        float x = event.getX();
        float y = event.getY();
        float topInset = getPaddingTop();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (!scroller.isFinished()) scroller.abortAnimation();
                lastTouchY = y;
                isScrolling = false;
                break;
            case MotionEvent.ACTION_MOVE:
                float dy = lastTouchY - y;
                if (!isScrolling && Math.abs(dy) > touchSlop) isScrolling = true;
                if (isScrolling) {
                    scrollY += dy;
                    scrollY = Math.max(0, Math.min(scrollY, maxScrollY));
                    lastTouchY = y;
                    invalidate();
                }
                break;
            case MotionEvent.ACTION_UP:
                if (isScrolling) {
                    velocityTracker.computeCurrentVelocity(1000);
                    scroller.fling(0, (int) scrollY, 0, (int) -velocityTracker.getYVelocity(), 0, 0, 0, (int) maxScrollY);
                    postInvalidateOnAnimation();
                } else {
                    if (y < topInset + toolbarHeight && x < dp(80)) {
                        if (listener != null) listener.onBackClick();
                    }
                    performClick();
                }
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() { return super.performClick(); }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollY = scroller.getCurrY();
            invalidate();
            postInvalidateOnAnimation();
        }
    }
}


