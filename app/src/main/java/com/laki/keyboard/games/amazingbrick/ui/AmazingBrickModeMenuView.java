package com.laki.keyboard.games.amazingbrick.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import com.laki.keyboard.games.amazingbrick.effects.FloatingBrick;
import com.laki.keyboard.games.amazingbrick.modes.DarkMode;
import com.laki.keyboard.games.amazingbrick.modes.GameMode;
import com.laki.keyboard.games.amazingbrick.modes.NormalMode;
import com.laki.keyboard.games.amazingbrick.modes.WindyValleyMode;

import java.util.ArrayList;
import java.util.List;

public class AmazingBrickModeMenuView extends View {
    private final List<AmazingBrickModeButton> modeButtons = new ArrayList<>();
    private final RectF backButtonRect = new RectF();
    private final List<FloatingBrick> floatingBricks = new ArrayList<>();
    private final AmazingBrickModeMenuRenderer renderer = new AmazingBrickModeMenuRenderer();

    private AmazingBrickModeButton pressedButton;
    private boolean isBackButtonPressed;
    private OnModeSelectedListener listener;
    private float scrollY = 0;
    private float lastTouchY = 0;

    public interface OnModeSelectedListener {
        void onModeSelected(GameMode mode);
        void onBack();
    }

    public AmazingBrickModeMenuView(Context context) {
        super(context);
        initBackground();
        initModes();
    }

    private void initBackground() {
        for (int i = 0; i < 20; i++) {
            floatingBricks.add(new FloatingBrick());
        }
    }

    private void initModes() {
        modeButtons.add(new AmazingBrickModeButton(new NormalMode()));
        modeButtons.add(new AmazingBrickModeButton(new DarkMode()));
        modeButtons.add(new AmazingBrickModeButton(new WindyValleyMode()));
    }

    public void setListener(OnModeSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        renderer.drawBackground(canvas, getWidth(), getHeight(), floatingBricks);
        renderer.drawUI(canvas, getWidth(), getHeight(), scrollY, modeButtons, pressedButton, backButtonRect, isBackButtonPressed);
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchY = y;
                isBackButtonPressed = backButtonRect.contains(x, y);
                pressedButton = findPressedButton(x, y);
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                float deltaY = y - lastTouchY;
                if (Math.abs(deltaY) > 8) {
                    scrollY += deltaY;
                    lastTouchY = y;
                    pressedButton = null;
                }
                invalidate();
                return true;

            case MotionEvent.ACTION_UP:
                handleTouchRelease(x, y);
                return true;

            case MotionEvent.ACTION_CANCEL:
                resetPressState();
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }

    private AmazingBrickModeButton findPressedButton(float x, float y) {
        for (AmazingBrickModeButton button : modeButtons) {
            if (button.rect.contains(x, y)) {
                return button;
            }
        }
        return null;
    }

    private void handleTouchRelease(float x, float y) {
        if (isBackButtonPressed && backButtonRect.contains(x, y)) {
            performClick();
            if (listener != null) {
                listener.onBack();
            }
        } else if (pressedButton != null && pressedButton.rect.contains(x, y)) {
            performClick();
            if (listener != null) {
                listener.onModeSelected(pressedButton.mode);
            }
        }
        resetPressState();
        invalidate();
    }

    private void resetPressState() {
        pressedButton = null;
        isBackButtonPressed = false;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
