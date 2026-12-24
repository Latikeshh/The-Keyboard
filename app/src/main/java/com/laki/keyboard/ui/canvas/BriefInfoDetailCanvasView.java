package com.laki.keyboard.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.ViewConfiguration;
import android.widget.OverScroller;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.ui.graphs.info.GraphInfo;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

public class BriefInfoDetailCanvasView extends BaseCanvasView {

    private String title = "";
    private String description = "";
    private String enrichedStats = "";
    private int headerColor = Graphs.COLOR_BLUE;
    
    private float scrollY = 0;
    private float maxScrollY = 0;
    private final OverScroller scroller;
    private VelocityTracker velocityTracker;
    private final int touchSlop;
    private float lastTouchY;
    private boolean isScrolling = false;

    private final float toolbarHeight;
    private final float headerContentHeight;
    private final float padding;
    private final float cardCornerRadius;

    public interface OnEventListener {
        void onBackClick();
    }

    private OnEventListener listener;

    public BriefInfoDetailCanvasView(Context context) {
        this(context, null);
    }

    public BriefInfoDetailCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        scroller = new OverScroller(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        toolbarHeight = dp(56);
        headerContentHeight = dp(160);
        padding = dp(20);
        cardCornerRadius = dp(24);
        updateColors();
    }

    public void setOnEventListener(OnEventListener listener) {
        this.listener = listener;
    }

    public void setData(String title, String description) {
        this.title = title != null ? title : "";
        this.description = description != null ? description : "";
        
        KeyboardAnalyticsTracker tracker = KeyboardAnalyticsTracker.getInstance();
        StringBuilder sb = new StringBuilder();
        String lowerTitle = this.title.toLowerCase();
        GraphInfo graphInfo = GraphInfo.getByKeywords(lowerTitle);
        headerColor = graphInfo.getColor();
        graphInfo.buildEnrichedStats(tracker, sb);
        this.enrichedStats = sb.toString();
        invalidate();
    }

    @Override
    public void updateColors() {
        invalidate();
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        canvas.drawColor(0xFF08080A);
        
        float topInset = getPaddingTop();
        float fullHeaderHeight = topInset + headerContentHeight;
        
        drawContent(canvas, fullHeaderHeight);
        drawHeader(canvas, topInset, fullHeaderHeight);
    }

    private void drawHeader(Canvas canvas, float topInset, float fullHeaderHeight) {
        float w = getWidth();
        
        // Gradient Header background
        RectF rect = new RectF(0, 0, w, fullHeaderHeight);
        int endColor = (headerColor & 0x00FFFFFF) | 0x22000000;
        LinearGradient gradient = new LinearGradient(0, 0, w, fullHeaderHeight, headerColor, endColor, Shader.TileMode.CLAMP);
        keyPaint.setShader(gradient);
        canvas.drawRect(rect, keyPaint);
        keyPaint.setShader(null);

        // Header Title (Bottom aligned within header)
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(dp(26));
        textPaint.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        canvas.drawText(title.toUpperCase(), padding, fullHeaderHeight - dp(24), textPaint);

        textPaint.setTextSize(dp(11));
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textPaint.setAlpha(160);
        canvas.drawText("ANALYTICS INSIGHT", padding, fullHeaderHeight - dp(56), textPaint);
        textPaint.setAlpha(255);

        // Sticky Toolbar Background (Transparent black when scrolled)
        if (scrollY > fullHeaderHeight - (topInset + toolbarHeight)) {
            keyPaint.setColor(0xEE000000);
            canvas.drawRect(0, 0, w, topInset + toolbarHeight, keyPaint);
        }

        // Back Button
        float toolbarCenterY = topInset + toolbarHeight / 2f;
        float backSize = dp(24);
        RectF backRect = new RectF(padding, toolbarCenterY - backSize/2, padding + backSize, toolbarCenterY + backSize/2);
        Icons.setTint(Color.WHITE);
        Icons.draw(canvas, IconType.BACK, backRect);
        Icons.clearTint();
    }

    private void drawContent(Canvas canvas, float fullHeaderHeight) {
        canvas.save();
        canvas.clipRect(0, 0, getWidth(), getHeight());
        canvas.translate(0, -scrollY + fullHeaderHeight);

        float currentY = padding;
        float w = getWidth() - 2 * padding;

        TextPaint descPaint = new TextPaint(textPaint);
        descPaint.setTextSize(dp(15));
        descPaint.setColor(0xFFBBBBBF);
        descPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        StaticLayout descLayout = StaticLayout.Builder.obtain(description, 0, description.length(), descPaint, (int) (w - dp(48)))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(dp(5), 1.0f)
                .setIncludePad(false)
                .build();

        TextPaint statsPaint = new TextPaint(textPaint);
        statsPaint.setTextSize(dp(13));
        statsPaint.setColor(Color.WHITE);
        statsPaint.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
        StaticLayout statsLayout = StaticLayout.Builder.obtain(enrichedStats, 0, enrichedStats.length(), statsPaint, (int) (w - dp(48)))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(dp(7), 1.0f)
                .setIncludePad(false)
                .build();

        float cardPadding = dp(24);
        float cardHeight = cardPadding * 2 + dp(35) + descLayout.getHeight() + dp(35) + statsLayout.getHeight() + dp(15);
        
        RectF cardRect = new RectF(padding, currentY, padding + w, currentY + cardHeight);
        keyPaint.setColor(0xFF121214);
        canvas.drawRoundRect(cardRect, cardCornerRadius, cardCornerRadius, keyPaint);
        
        keyPaint.setStyle(Paint.Style.STROKE);
        keyPaint.setColor(0x1AFFFFFF);
        keyPaint.setStrokeWidth(dp(1));
        canvas.drawRoundRect(cardRect, cardCornerRadius, cardCornerRadius, keyPaint);
        keyPaint.setStyle(Paint.Style.FILL);

        float innerY = currentY + cardPadding;
        
        textPaint.setColor(0xFF4285F4);
        textPaint.setTextSize(dp(11));
        textPaint.setTypeface(Typeface.create("sans-serif-bold", Typeface.NORMAL));
        textPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("INTELLIGENCE REPORT", padding + cardPadding, innerY + dp(8), textPaint);
        
        innerY += dp(25);
        
        canvas.save();
        canvas.translate(padding + cardPadding, innerY);
        descLayout.draw(canvas);
        canvas.restore();
        
        innerY += descLayout.getHeight() + dp(28);
        
        keyPaint.setColor(0x15FFFFFF);
        canvas.drawLine(padding + cardPadding, innerY, padding + w - cardPadding, innerY, keyPaint);
        
        innerY += dp(32);
        
        textPaint.setColor(0xFF00FFFF);
        textPaint.setTextSize(dp(11));
        canvas.drawText("DATA BREAKDOWN", padding + cardPadding, innerY + dp(8), textPaint);
        
        innerY += dp(22);
        
        canvas.save();
        canvas.translate(padding + cardPadding, innerY);
        statsLayout.draw(canvas);
        canvas.restore();

        currentY += cardHeight + dp(32);
        
        textPaint.setColor(0xFF444448);
        textPaint.setTextSize(dp(10));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        canvas.drawText("PRIVATE • LOCAL • ENCRYPTED", getWidth() / 2f, currentY, textPaint);
        
        currentY += dp(60);

        maxScrollY = Math.max(0, currentY + fullHeaderHeight - (getHeight() - getPaddingBottom()));
        canvas.restore();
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

