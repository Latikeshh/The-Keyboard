package com.laki.keyboard.games.dialog.view;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import com.laki.keyboard.games.dialog.config.GameDialogConfig;
import com.laki.keyboard.games.dialog.core.CustomCanvasDialogBox;
import com.laki.keyboard.games.dialog.effects.ParticleSystem;
import com.laki.keyboard.games.dialog.render.DialogRenderer;

public final class GameDialogView extends View {
    private final GameDialogConfig config;
    private final CustomCanvasDialogBox.OnActionListener listener;
    private final DialogRenderer renderer;
    private final ParticleSystem particleSystem;

    private final RectF dialogRect = new RectF();
    private final RectF btnPlayRect = new RectF();
    private final RectF btnExitRect = new RectF();
    private final RectF btnShareRect = new RectF();
    private final RectF iconRect = new RectF();
    private final RectF scoreRect = new RectF();
    private final RectF timeRect = new RectF();

    private final float dp;

    private AlertDialog parentDialog;
    private float rotationAngle = 0f;
    private float pulseScale = 1.0f;
    private float introProgress = 0f;
    private float floatOffset = 0f;
    private float shimmerShift = 0f;
    private ValueAnimator rotateAnim;
    private ValueAnimator pulseAnim;
    private ValueAnimator introAnim;
    private ValueAnimator floatAnim;

    public GameDialogView(Context context, GameDialogConfig config, CustomCanvasDialogBox.OnActionListener listener) {
        super(context);
        this.config = config;
        this.listener = listener;
        this.dp = context.getResources().getDisplayMetrics().density;
        this.renderer = new DialogRenderer(dp);
        this.particleSystem = new ParticleSystem(40, config.accentColor, dp);

        initAnimations();
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setParentDialog(AlertDialog dialog) {
        this.parentDialog = dialog;
    }

    private void initAnimations() {
        introAnim = ValueAnimator.ofFloat(0f, 1f);
        introAnim.setDuration(420);
        introAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        introAnim.addUpdateListener(animation -> {
            introProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
        introAnim.start();

        rotateAnim = ValueAnimator.ofFloat(0f, 360f);
        rotateAnim.setDuration(12000);
        rotateAnim.setRepeatCount(ValueAnimator.INFINITE);
        rotateAnim.setInterpolator(new LinearInterpolator());
        rotateAnim.addUpdateListener(animation -> {
            rotationAngle = (float) animation.getAnimatedValue();
            shimmerShift = rotationAngle / 360f;
            particleSystem.update();
            invalidate();
        });
        rotateAnim.start();

        pulseAnim = ValueAnimator.ofFloat(1.0f, 1.04f, 1.0f);
        pulseAnim.setDuration(1600);
        pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseAnim.addUpdateListener(animation -> pulseScale = (float) animation.getAnimatedValue());
        pulseAnim.start();

        floatAnim = ValueAnimator.ofFloat(-4f * dp, 4f * dp, -4f * dp);
        floatAnim.setDuration(3200);
        floatAnim.setRepeatCount(ValueAnimator.INFINITE);
        floatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        floatAnim.addUpdateListener(animation -> {
            floatOffset = (float) animation.getAnimatedValue();
            invalidate();
        });
        floatAnim.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        setMeasuredDimension(dm.widthPixels, dm.heightPixels);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float centerX = width / 2f;
        float centerY = height / 2f;

        renderer.drawBackdrop(canvas, width, height, config, rotationAngle, introProgress);
        particleSystem.draw(canvas, width, height, introProgress);

        float dialogWidth = Math.min(width - 52 * dp, 298 * dp);
        float dialogHeight = 346 * dp;
        if (config.showSecondaryAction) dialogHeight += 58 * dp;
        if (config.showShareAction) dialogHeight += 58 * dp;
        
        float panelScale = 0.94f + (0.06f * introProgress);
        float scaledWidth = dialogWidth * panelScale;
        float scaledHeight = dialogHeight * panelScale;
        dialogRect.set(
                centerX - scaledWidth / 2f,
                centerY - scaledHeight / 2f + floatOffset,
                centerX + scaledWidth / 2f,
                centerY + scaledHeight / 2f + floatOffset
        );
        renderer.drawDialogBody(canvas, dialogRect, config, introProgress, shimmerShift);

        float iconCenterY = dialogRect.top + 54 * dp;
        iconRect.set(centerX - 38 * dp, iconCenterY - 38 * dp, centerX + 38 * dp, iconCenterY + 38 * dp);
        renderer.drawHeaderIcon(canvas, iconRect, config, introProgress);

        float titleY = iconRect.bottom + 28 * dp;
        renderer.drawTitle(canvas, config.title, centerX, titleY, config);

        float subtitleY = titleY + 24 * dp;
        renderer.drawSubtitle(canvas, config.subtitle, centerX, subtitleY, dialogRect.width() - 56 * dp, config);

        float statsTop = subtitleY + 28 * dp;
        float statWidth = (dialogRect.width() - 54 * dp) / 2f;
        scoreRect.set(dialogRect.left + 18 * dp, statsTop, dialogRect.left + 18 * dp + statWidth, statsTop + 82 * dp);
        timeRect.set(dialogRect.right - 18 * dp - statWidth, statsTop, dialogRect.right - 18 * dp, statsTop + 82 * dp);
        renderer.drawStatBlock(canvas, scoreRect, config.scoreLabel, config.scoreValue, config, true);
        renderer.drawStatBlock(canvas, timeRect, config.timeLabel, config.timeValue, config, false);

        float currentY = scoreRect.bottom + 26 * dp;
        btnPlayRect.set(dialogRect.left + 18 * dp, currentY, dialogRect.right - 18 * dp, currentY + 48 * dp);
        renderer.drawButton(canvas, btnPlayRect, config.primaryActionLabel, config, true, pulseScale);
        currentY = btnPlayRect.bottom + 14 * dp;

        if (config.showShareAction) {
            btnShareRect.set(dialogRect.left + 18 * dp, currentY, dialogRect.right - 18 * dp, currentY + 42 * dp);
            renderer.drawButton(canvas, btnShareRect, config.shareActionLabel, config, false, introProgress);
            currentY = btnShareRect.bottom + 14 * dp;
        } else {
            btnShareRect.setEmpty();
        }

        if (config.showSecondaryAction) {
            btnExitRect.set(dialogRect.left + 18 * dp, currentY, dialogRect.right - 18 * dp, currentY + 42 * dp);
            renderer.drawButton(canvas, btnExitRect, config.secondaryActionLabel, config, false, introProgress);
        } else {
            btnExitRect.setEmpty();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            float y = event.getY();
            if (btnPlayRect.contains(x, y)) {
                handleAction(config.primaryAction);
            } else if (btnShareRect.contains(x, y)) {
                handleAction(config.shareAction);
            } else if (btnExitRect.contains(x, y)) {
                handleAction(config.secondaryAction);
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    private void handleAction(String action) {
        performClick();
        if (config.shareAction.equals(action)) {
            // Special handling for share: don't dismiss immediately if we want to take a screenshot of the dialog itself?
            // Usually, we want a screenshot of the game state or the dialog.
            // If the user said "capture screenshot by app to users score and window", they probably mean the whole screen including dialog.
            if (listener != null) {
                listener.onAction(action);
            }
            return;
        }

        if (parentDialog != null) {
            parentDialog.dismiss();
        }
        if (listener != null) {
            listener.onAction(action);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (rotateAnim != null) rotateAnim.cancel();
        if (pulseAnim != null) pulseAnim.cancel();
        if (introAnim != null) introAnim.cancel();
        if (floatAnim != null) floatAnim.cancel();
    }
}
