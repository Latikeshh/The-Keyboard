package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;

import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.ui.canvas.BriefInfoCanvasView;
import com.laki.keyboard.ui.canvas.DetailGraphView;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.graphs.Graphs;
import com.laki.keyboard.utils.ui.graphs.info.GraphInfo;

/**
 * Programmatic BriefInfoActivity.
 * Optimized using universal Laki components while preserving exact UI.
 */
public class BriefInfoActivity extends BaseActivity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_DESC = "extra_desc";
    public static final String EXTRA_STATS = "extra_stats";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Transparent status bar
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(Color.TRANSPARENT);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String desc = getIntent().getStringExtra(EXTRA_DESC);

        // Root Container
        LinearLayout root = LakiLayout.vertical(this, MATCH, MATCH);
        root.setBackgroundColor(0xFF08080A);

        // 1. Header Area (FrameLayout to overlay Toolbar on Canvas)
        FrameLayout headerFrame = LakiLayout.add(root, LakiLayout.frame(this, MATCH, 220), MATCH, 220);

        // 2. Setup Header Canvas Area
        BriefInfoCanvasView canvasHeader = LakiLayout.add(headerFrame, new BriefInfoCanvasView(this, null), MATCH, MATCH);

        // 3. Navigation Toolbar Overlay
        View toolbar = createLakiToolbar(title != null ? title.toUpperCase() : "REPORT", null, true, null, null);
        if (toolbar instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) toolbar;
            if (vg.getChildCount() > 0) {
                vg.getChildAt(0).setBackgroundColor(Color.TRANSPARENT); 
                if (vg.getChildCount() > 1) vg.getChildAt(1).setVisibility(View.GONE);
            }
        }
        headerFrame.addView(toolbar);

        // 4. Scrollable Content
        NestedScrollView scrollView = LakiLayout.nestedScroll(this, MATCH, 0);
        scrollView.setFillViewport(true);
        scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LakiLayout.add(root, scrollView, MATCH, 0);
        LakiParams.weight(scrollView, 1.0f);

        LinearLayout contentContainer = LakiLayout.vertical(this, MATCH, WRAP);
        LakiView.padding(contentContainer, 20);
        scrollView.addView(contentContainer);

        // 5. Intelligence Card
        CardView card = LakiLayout.add(contentContainer, LakiLayout.card(this, MATCH, WRAP), MATCH, WRAP);
        card.setCardBackgroundColor(0xFF121214);

        LinearLayout cardContent = LakiLayout.add(card, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(cardContent, 24);

        // Labels and content optimized using LakiText parameters for maximum LOC reduction
        LakiLayout.add(cardContent, LakiText.create(this, "INTELLIGENCE REPORT", 0xFF4285F4, 10, true, 0.1f, 1.0f), MATCH, WRAP);
        LakiParams.margin(cardContent.getChildAt(cardContent.getChildCount()-1), 0, 0, 0, 12);

        LakiLayout.add(cardContent, LakiText.create(this, desc != null ? desc : "Analyzing patterns...", 0xFFBBBBBF, 15), MATCH, WRAP);

        DetailGraphView detailGraph = LakiLayout.add(cardContent, new DetailGraphView(this, null), MATCH, 220);
        LakiParams.margin(detailGraph, 0, 24, 0, 0);
        detailGraph.setVisibility(View.GONE);

        View divider = LakiLayout.add(cardContent, new View(this), MATCH, 1);
        divider.setBackgroundColor(0x1AFFFFFF);
        LakiParams.margin(divider, 0, 28, 0, 28);

        LakiLayout.add(cardContent, LakiText.create(this, "DATA BREAKDOWN", 0xFF00FFFF, 10, true, 0.1f, 1.0f), MATCH, WRAP);
        LakiParams.margin(cardContent.getChildAt(cardContent.getChildCount()-1), 0, 0, 0, 14);

        TextView tvDetailedStats = LakiLayout.add(cardContent, LakiText.small(this, "..."), MATCH, WRAP);
        tvDetailedStats.setTypeface(android.graphics.Typeface.MONOSPACE);
        tvDetailedStats.setLineSpacing(Method.dpToPx(this, 8), 1.0f);
        tvDetailedStats.setTextColor(Color.WHITE);

        LakiLayout.add(contentContainer, LakiText.create(this, "PRIVATE • LOCAL • ENCRYPTED", 0xFF444448, 10, false, 0.2f, 1.0f), MATCH, WRAP);
        TextView tvFooter = (TextView) contentContainer.getChildAt(contentContainer.getChildCount()-1);
        tvFooter.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        LakiParams.margin(tvFooter, 0, 40, 0, 20);

        setContentView(root);

        // Logic
        KeyboardAnalyticsTracker tracker = KeyboardAnalyticsTracker.getInstance();
        StringBuilder enrichedStats = new StringBuilder();
        int headerColor = Graphs.COLOR_BLUE;
        
        if (title != null) {
            GraphInfo graphInfo = GraphInfo.getByKeywords(title.toLowerCase());
            headerColor = graphInfo.getColor();
            detailGraph.setVisibility(View.VISIBLE);
            Object graphData = graphInfo.getGraphData(tracker);
            String[] labels = graphInfo.getExtraLabels();
            if (labels != null) {
                detailGraph.setGraphData(graphInfo.getGraphType(), graphData, labels, headerColor);
            } else {
                detailGraph.setGraphData(graphInfo.getGraphType(), graphData, headerColor);
            }
            graphInfo.buildEnrichedStats(tracker, enrichedStats);
        }
        
        tvDetailedStats.setText(enrichedStats.toString());
        canvasHeader.setData(title, headerColor);
    }
}
