package com.laki.keyboard.ui.components;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;

import java.util.ArrayList;
import java.util.List;

/**
 * A custom Canvas-based dialog to show "What's New" in the application.
 */
public class WhatsNewDialog {

    public static void show(Context context) {
        WhatsNewView dialogView = new WhatsNewView(context);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setCancelable(false)
                .create();

        dialog.setView(dialogView, 0, 0, 0, 0);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialogView.setParentDialog(dialog);
        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            dialog.getWindow().setGravity(Gravity.CENTER);
        }
    }

    private static class WhatsNewView extends View {
        private AlertDialog parentDialog;
        private final WhatsNewRenderer renderer;
        private final List<WhatsNewRenderer.Feature> features = new ArrayList<>();
        
        private final RectF dialogRect = new RectF();
        private final RectF btnOkRect = new RectF();
        
        private final float dp;
        private float btnScale = 1.0f;
        private ValueAnimator pulseAnim;
        private final int accentColor = 0xFF4285F4;

        public WhatsNewView(Context context) {
            super(context);
            this.dp = context.getResources().getDisplayMetrics().density;
            this.renderer = new WhatsNewRenderer(dp);
            
            initFeatures();
            initAnimations();
            setLayerType(LAYER_TYPE_SOFTWARE, null);
        }

        private void initFeatures() {
            features.addAll(WhatsNewContentProvider.getFeatures());
        }

        private void initAnimations() {
            pulseAnim = ValueAnimator.ofFloat(1.0f, 1.05f, 1.0f);
            pulseAnim.setDuration(2000);
            pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            pulseAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            pulseAnim.addUpdateListener(animation -> {
                btnScale = (float) animation.getAnimatedValue();
                invalidate();
            });
            pulseAnim.start();
        }

        public void setParentDialog(AlertDialog dialog) {
            this.parentDialog = dialog;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            DisplayMetrics dm = getResources().getDisplayMetrics();
            setMeasuredDimension(dm.widthPixels, dm.heightPixels);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float centerX = w / 2;
            float centerY = h / 2;

            // 1. Background Dim
            renderer.drawBackgroundDim(canvas, w, h);

            // 2. Main Dialog Body
            float dialogW = Math.min(w - 48 * dp, 320 * dp);
            float dialogH = Math.min(h - 100 * dp, renderer.calculateTotalHeight(features, dialogW));
            
            dialogRect.set(centerX - dialogW/2, centerY - dialogH/2, centerX + dialogW/2, centerY + dialogH/2);
            renderer.drawDialogBody(canvas, dialogRect, accentColor);

            // 3. Header
            renderer.drawHeader(canvas, dialogRect, "WHAT'S NEW", accentColor);

            // 4. Features
            float listStartY = dialogRect.top + 130 * dp;
            renderer.drawFeatureList(canvas, dialogRect, features, listStartY);

            // 5. Button
            float btnW = 140 * dp;
            float btnH = 48 * dp;
            btnOkRect.set(centerX - btnW/2, dialogRect.bottom - 20 * dp - btnH, centerX + btnW/2, dialogRect.bottom - 20 * dp);
            renderer.drawButton(canvas, btnOkRect, "AWESOME!", accentColor, btnScale);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                if (btnOkRect.contains(event.getX(), event.getY())) {
                    performClick();
                    if (parentDialog != null) parentDialog.dismiss();
                }
                return true;
            }
            return super.onTouchEvent(event);
        }

        @Override
        public boolean performClick() { return super.performClick(); }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (pulseAnim != null) pulseAnim.cancel();
        }
    }
}


