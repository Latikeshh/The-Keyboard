package com.laki.keyboard.ui.activity;

import android.os.Bundle;
import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.ui.canvas.DashboardCanvasView;

public class DashboardActivity extends BaseActivity {

    private DashboardCanvasView dashboardView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logD("onCreate: DashboardActivity starting");

        // 1. Create DashboardCanvasView programmatically
        dashboardView = new DashboardCanvasView(this, null);
        dashboardView.setOverScrollMode(DashboardCanvasView.OVER_SCROLL_NEVER);

        // 2. Setup standard Laki UI with Toolbar
        // Title: Intelligence Hub, Subtitle: Live behavioral data
        setLakiContentView(dashboardView, "Intelligence Hub", "Real-time AI insights");

        // 3. Initialize Analytics
        KeyboardAnalyticsTracker tracker = KeyboardAnalyticsTracker.getInstance();
        if (tracker == null) {
            KeyboardAnalyticsTracker.init(this);
            tracker = KeyboardAnalyticsTracker.getInstance();
        }
        
        if (dashboardView != null && tracker != null) {
            dashboardView.updateData(tracker);
        } else {
            logE("Dashboard setup failed!");
        }
    }
}
