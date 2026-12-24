package com.laki.keyboard.utils.helpers;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/**
 * Global navigation utility to handle all Intent operations safely.
 * Centralizes error handling and flags management.
 */
public class Navigator {

    /**
     * Basic activity launch.
     */
    public static void launch(Context context, Class<?> cls) {
        launch(context, cls, null, false);
    }

    /**
     * Launch activity and finish the current one.
     */
    public static void launchAndFinish(Context context, Class<?> cls) {
        launch(context, cls, null, true);
    }

    /**
     * Launch activity with a single String extra.
     */
    public static void launchWithExtra(Context context, Class<?> cls, String key, String value) {
        Bundle bundle = new Bundle();
        bundle.putString(key, value);
        launch(context, cls, bundle, false);
    }

    /**
     * Launch activity with a single Boolean extra.
     */
    public static void launchWithExtra(Context context, Class<?> cls, String key, boolean value) {
        Bundle bundle = new Bundle();
        bundle.putBoolean(key, value);
        launch(context, cls, bundle, false);
    }

    /**
     * Launch system actions (e.g., Settings screens).
     */
    public static void launchAction(Context context, String action) {
        if (context == null || action == null) return;
        try {
            Intent intent = new Intent(action);
            prepareIntent(context, intent);
            context.startActivity(intent);
        } catch (Exception e) {
            LakiLogger.e("Navigator: Failed to launch action " + action, e);
        }
    }

    /**
     * Core internal launch method with full safety.
     */
    public static void launch(Context context, Class<?> cls, Bundle extras, boolean finishCurrent) {
        if (context == null || cls == null) return;

        try {
            Intent intent = new Intent(context, cls);
            if (extras != null) {
                intent.putExtras(extras);
            }
            prepareIntent(context, intent);
            context.startActivity(intent);

            if (finishCurrent && context instanceof Activity) {
                ((Activity) context).finish();
            }
        } catch (Exception e) {
            LakiLogger.e("Navigator: Failed to launch " + cls.getSimpleName(), e);
        }
    }

    /**
     * Helper to add necessary flags if context is not an Activity.
     */
    private static void prepareIntent(Context context, Intent intent) {
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
    }
}

