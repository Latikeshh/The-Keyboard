package com.laki.keyboard.games.dialog.core;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.WindowManager;

import com.laki.keyboard.games.dialog.config.GameDialogConfig;
import com.laki.keyboard.games.dialog.view.GameDialogView;
import com.laki.keyboard.utils.helpers.ScreenshotUtils;

public final class CustomCanvasDialogBox {

    public interface OnActionListener {
        void onAction(String action);
    }

    private CustomCanvasDialogBox() {
    }

    public static void show(
            Context context,
            String title,
            String score,
            String time,
            String gameType,
            OnActionListener listener
    ) {
        show(context, GameDialogConfig.create(title, score, time, gameType), listener);
    }

    public static void show(
            Context context,
            GameDialogConfig config,
            OnActionListener listener
    ) {
        GameDialogView dialogView = new GameDialogView(context, config, action -> {
            if (config.shareAction.equals(action) && context instanceof Activity) {
                Activity activity = (Activity) context;
                ScreenshotUtils.shareScreenshot(activity, 
                        activity.getWindow().getDecorView().getRootView(), 
                        config.gameType, config.scoreValue);
            }
            if (listener != null) {
                listener.onAction(action);
            }
        });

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
            dialog.getWindow().setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
            );
            dialog.getWindow().setGravity(Gravity.CENTER);
        }
    }
}
