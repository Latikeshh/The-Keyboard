package com.laki.keyboard.ui.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.laki.keyboard.BuilddConfig;
import com.laki.keyboard.ui.components.LakiButton;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.Navigator;

public class UpdateControlActivity extends BaseActivity {

    private TextView tvStatus;
    private boolean isFirstResume = true;
    String buildType = BuilddConfig.DEBUG ? "DEBUG VERSION" : "RELEASED VERSION";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#121212"));
        root.setPadding(Method.dpToPx(this, 16), Method.dpToPx(this, 40), Method.dpToPx(this, 16), 0);

        TextView tvTitle = LakiText.header(this, "Update Management"+buildType);
        tvTitle.setTextColor(Color.YELLOW);
        tvTitle.setGravity(Gravity.CENTER);
        root.addView(tvTitle);

        // Status Panel
        tvStatus = LakiText.body(this, "Loading Firebase Stats...");
        tvStatus.setBackgroundColor(Color.parseColor("#1E1E1E"));
        tvStatus.setPadding(30, 30, 30, 30);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = 40;
        root.addView(tvStatus, statusParams);

        // Firebase Refresh Button
        Button btnCheckUpdate = LakiButton.primary(this, "Fetch Latest Config");
        btnCheckUpdate.setOnClickListener(v -> refreshFirebaseStats());
        root.addView(btnCheckUpdate);

        // Mock Update Button
        Button btnMockUpdate = LakiButton.secondary(this, "Preview Update Dialog");
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = Method.dpToPx(this, 16);
        btnMockUpdate.setLayoutParams(params);
        btnMockUpdate.setOnClickListener(v -> showMockUpdate());
        root.addView(btnMockUpdate);

        setContentView(root);
        setupBackButton();
        refreshFirebaseStats();
    }

    private void refreshFirebaseStats() {
        FirebaseRemoteConfig config = FirebaseRemoteConfig.getInstance();
        config.fetchAndActivate().addOnCompleteListener(task -> {
            String url = config.getString("laki_kb_update_url");
            long version = config.getLong("laki_kb_latest_version_code");
            boolean force = config.getBoolean("laki_kb_force_update");

            String buildType = BuilddConfig.DEBUG ? "DEBUG VERSION" : "RELEASED VERSION";
            
            String status = "CURRENT APP STATS:\n" +
                    "Build Type: " + buildType + "\n" +
                    "Local Version: " + BuilddConfig.VERSION_CODE + "\n\n" +
                    "FIREBASE PUSHED STATS:\n" +
                    "Target Version: " + version + "\n" +
                    "Force Update: " + (force ? "YES" : "NO") + "\n" +
                    "URL: " + (url.isEmpty() ? "Not Set" : url);
            
            tvStatus.setText(status);
            if (task.isSuccessful()) {
                LakiToast.showSuccess(this, "Synced with Firebase");
            }
        });
    }

    private void showMockUpdate() {
        String buildType = BuilddConfig.DEBUG ? "Debug Mode" : "Released Version";
        
        new android.app.AlertDialog.Builder(this)
                .setTitle("Update Test (" + buildType + ")")
                .setMessage("This is a test dialog.\n\nYou are currently running: " + buildType + 
                        "\nApp Version: " + BuilddConfig.VERSION_CODE)
                .setPositiveButton("Update", (dialog, which) -> {
                     LakiToast.showInfo(this, "Mocking update redirect...");
                })
                .setNegativeButton("Later", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFirstResume) {
            Navigator.launch(this, CustomizationActivity.class);
            finish();
        }
        isFirstResume = false;
    }
}
