package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.utils.Method;

import java.util.List;

public class AppThemeInfoActivity extends BaseActivity {

    private GridView gridView;
    private AppThemeManager themeManager;
    private Spinner filterSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        themeManager = new AppThemeManager(this);
        setupLakiUI();
        updateGrid(0);
    }

    private void setupLakiUI() {
        LinearLayout content = LakiLayout.vertical(this, MATCH, MATCH);

        // 1. Filter Spinner
        filterSpinner = new Spinner(this);
        filterSpinner.setBackgroundColor(0xFF1A1A1D);
        String[] filters = {"All Apps", "Installed Apps", "System Apps"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filters);
        filterSpinner.setAdapter(spinnerAdapter);
        
        LakiLayout.add(content, filterSpinner, MATCH, WRAP);
        LakiParams.margin(filterSpinner, 30, 20, 30, 20);

        // 2. GridView
        gridView = new GridView(this);
        gridView.setNumColumns(2);
        gridView.setVerticalSpacing(Method.dpToPx(this, 12));
        gridView.setHorizontalSpacing(Method.dpToPx(this, 12));
        gridView.setPadding(Method.dpToPx(this, 16), 0, Method.dpToPx(this, 16), Method.dpToPx(this, 40));
        gridView.setClipToPadding(false);
        gridView.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);
        
        LakiLayout.add(content, gridView, MATCH, MATCH);

        setLakiContentView(content, "App-Specific Themes", null, true, null, null);

        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { updateGrid(pos); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void updateGrid(int filterType) {
        List<AppThemeManager.ThemeColors> apps;
        switch (filterType) {
            case 1: apps = themeManager.getApps(false, true); break;
            case 2: apps = themeManager.getApps(true, false); break;
            default: apps = themeManager.getApps(true, true); break;
        }
        gridView.setAdapter(new AppGridAdapter(this, apps));
    }

    private static class AppGridAdapter extends BaseAdapter {
        private final Context context;
        private final List<AppThemeManager.ThemeColors> apps;
        public AppGridAdapter(Context c, List<AppThemeManager.ThemeColors> a) { this.context = c; this.apps = a; }
        @Override public int getCount() { return apps.size(); }
        @Override public Object getItem(int p) { return apps.get(p); }
        @Override public long getItemId(int p) { return p; }
        @Override public View getView(int p, View v, ViewGroup pr) {
            AppPreviewCard card = (v instanceof AppPreviewCard) ? (AppPreviewCard) v : new AppPreviewCard(context, apps.get(p));
            if (v != null) card.updateApp(apps.get(p));
            return card;
        }
    }

    private static class AppPreviewCard extends View {
        private AppThemeManager.ThemeColors app;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF keyRect = new RectF();
        private final float density;

        public AppPreviewCard(Context context, AppThemeManager.ThemeColors app) {
            super(context);
            this.app = app;
            this.density = context.getResources().getDisplayMetrics().density;
        }

        public void updateApp(AppThemeManager.ThemeColors app) { this.app = app; invalidate(); }

        @Override protected void onMeasure(int w, int h) { setMeasuredDimension(MeasureSpec.getSize(w), (int) (180 * density)); }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth(), h = getHeight();
            float centerX = w / 2f;
            String upperKey = app.highlightKey.toUpperCase();
            rect.set(0, 0, w, h);
            
            // Background
            paint.reset(); paint.setAntiAlias(true);
            paint.setShader(new LinearGradient(0, 0, w, h, new int[]{0xFF1A1A1D, 0xFF121214}, null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, 20 * density, 20 * density, paint);

            // Border
            paint.reset(); paint.setAntiAlias(true); paint.setColor(0xFF2A2A2E); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1 * density);
            canvas.drawRoundRect(rect, 20 * density, 20 * density, paint);

            // Large Letter Shadow
            drawText(canvas, upperKey, centerX, h - 15 * density, 80, app.highlightColor, 15, Typeface.create("sans-serif-black", Typeface.NORMAL));

            // App Name
            String name = app.appName.length() > 15 ? app.appName.substring(0, 13) + ".." : app.appName;
            drawText(canvas, name, centerX, 35 * density, 14, Color.WHITE, 255, Typeface.create("sans-serif-medium", Typeface.NORMAL));

            // Category
            drawText(canvas, app.isSystemApp ? "SYSTEM" : "USER APP", centerX, 52 * density, 9, app.isSystemApp ? 0xFF888888 : 0xFF00AAFF, 255, Typeface.DEFAULT);

            // Key Preview
            float keySize = 50 * density, keyX = (w - keySize) / 2f, keyY = 75 * density;
            keyRect.set(keyX, keyY, keyX + keySize, keyY + keySize);
            paint.reset(); paint.setAntiAlias(true); paint.setColor(0xFF2C2C2E); paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(keyRect, 10 * density, 10 * density, paint);
            paint.setColor(app.highlightColor); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2 * density);
            canvas.drawRoundRect(keyRect, 10 * density, 10 * density, paint);

            drawText(canvas, upperKey, keyRect.centerX(), keyRect.centerY() + 7 * density, 20, app.highlightColor, 255, Typeface.DEFAULT);
        }

        private void drawText(Canvas c, String t, float x, float y, float s, int clr, int a, Typeface tf) {
            paint.reset(); paint.setAntiAlias(true); paint.setColor(clr); paint.setAlpha(a); paint.setTextSize(s * density); paint.setTextAlign(Paint.Align.CENTER); paint.setTypeface(tf);
            c.drawText(t, x, y, paint);
        }
    }
}
