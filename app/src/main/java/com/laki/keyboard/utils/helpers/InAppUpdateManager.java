package com.laki.keyboard.utils.helpers;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import androidx.appcompat.app.AlertDialog;

import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.laki.keyboard.BuilddConfig;

import java.util.HashMap;
import java.util.Map;

/**
 * Manager for in-app updates using Firebase Remote Config.
 */
public class InAppUpdateManager {

    private static final String TAG = "InAppUpdateManager";
    
    // Remote Config Keys
    private static final String KEY_LATEST_VERSION = "laki_kb_latest_version_code";
    private static final String KEY_UPDATE_URL = "laki_kb_update_url";
    private static final String KEY_FORCE_UPDATE = "laki_kb_force_update";

    private final Context context;
    private FirebaseRemoteConfig remoteConfig;

    public InAppUpdateManager(Context context) {
        this.context = context;
        
        // Allow initialization in debug mode too for testing purposes
        if (isProductionRelease() || BuilddConfig.DEBUG) {
            try {
                this.remoteConfig = FirebaseRemoteConfig.getInstance();
                
                // Config settings: 1 hour fetch interval
                FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                        .setMinimumFetchIntervalInSeconds(3600)
                        .build();
                remoteConfig.setConfigSettingsAsync(configSettings);

                // Default values
                Map<String, Object> defaultValues = new HashMap<>();
                defaultValues.put(KEY_LATEST_VERSION, (long) BuilddConfig.VERSION_CODE);
                defaultValues.put(KEY_UPDATE_URL, "https://play.google.com/store/apps/details?id=" + context.getPackageName());
                defaultValues.put(KEY_FORCE_UPDATE, false);
                remoteConfig.setDefaultsAsync(defaultValues);
                
            } catch (Exception e) {
                Log.e(TAG, "Firebase initialization failed. Ensure google-services.json is present.", e);
            }
        }
    }

    /**
     * Checks if the current app instance is the official released version.
     */
    private boolean isProductionRelease() {
        if (BuilddConfig.DEBUG) return false;
        return context.getPackageName().equals("com.laki.keyboard");
    }

    public void checkForUpdate() {
        // Allow update check in debug mode for development verification
        if (!isProductionRelease() && !BuilddConfig.DEBUG) {
            Log.d(TAG, "Skipping update check: Not a production release.");
            return;
        }

        if (remoteConfig == null) return;

        remoteConfig.fetchAndActivate()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        long latestVersion = remoteConfig.getLong(KEY_LATEST_VERSION);
                        if (latestVersion > BuilddConfig.VERSION_CODE) {
                            showUpdateDialog(
                                    remoteConfig.getString(KEY_UPDATE_URL),
                                    remoteConfig.getBoolean(KEY_FORCE_UPDATE)
                            );
                        }
                    } else {
                        Log.e(TAG, "Fetch failed");
                    }
                });
    }

    public void showUpdateDialog(String updateUrl, boolean forceUpdate) {
        String buildStatus = BuilddConfig.DEBUG ? "[DEBUG MODE]" : "[RELEASED]";
        
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
                .setTitle("Update Available " + buildStatus)
                .setMessage("A new version of Laki Keyboard is available.\n\n" +
                        "Current Status: " + buildStatus + "\n" +
                        "Current Version: " + BuilddConfig.VERSION_CODE + "\n\n" +
                        "Please update to get the latest features.")
                .setPositiveButton("Update", (dialog, which) -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl));
                        context.startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Could not open update URL", e);
                    }
                    if (forceUpdate) System.exit(0);
                })
                .setCancelable(!forceUpdate);

        if (!forceUpdate) {
            builder.setNegativeButton("Later", null);
        }

        builder.show();
    }

    public void resumeUpdate() {
        // Handled via onResume in MainActivity calling checkForUpdate if needed
    }
}
