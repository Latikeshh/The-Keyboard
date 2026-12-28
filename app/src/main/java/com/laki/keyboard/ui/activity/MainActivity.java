package com.laki.keyboard.ui.activity;

import android.Manifest;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;

import androidx.activity.OnBackPressedCallback;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader;
import com.laki.keyboard.core.SymSpellSingleton;
import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.ui.components.LakiDialog;
import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.ui.components.WhatsNewContentProvider;
import com.laki.keyboard.ui.components.WhatsNewDialog;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.io.File;

public class MainActivity extends BaseSettingsActivity {

    private static final int CONTACTS_PERMISSION_CODE = 101;
    private GitHubDictionaryDownloader.OnSyncListener syncListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        syncListener = status -> {
            runOnUiThread(() -> {
                if (status == GitHubDictionaryDownloader.SyncStatus.DOWNLOADING) {
                    LakiToast.show(this, "Downloading dictionary database...", IconType.DOWNLOAD, Variables.COLOR_ACCENT);
                } else if (status == GitHubDictionaryDownloader.SyncStatus.UPDATED) {
                    LakiToast.showSuccess(this, "Dictionary updated successfully!");
                    refreshData();
                } else if (status == GitHubDictionaryDownloader.SyncStatus.UP_TO_DATE) {
                    refreshData();
                } else if (status == GitHubDictionaryDownloader.SyncStatus.ERROR) {
                    LakiLogger.w("Dictionary sync check finished with error or network unavailable.");
                }
            });
        };
        GitHubDictionaryDownloader.getInstance().addOnSyncListener(syncListener);

        // Initialize AI Engine and check/download dictionary database from GitHub
        SymSpellSingleton.init(this);
        checkAndDownloadDictionaryDatabase();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
            }
        });

        checkAndRequestContactsPermissionAuto();
        checkWhatsNew();
    }

    @Override
    protected void onDestroy() {
        if (syncListener != null) {
            GitHubDictionaryDownloader.getInstance().removeOnSyncListener(syncListener);
        }
        super.onDestroy();
    }

    /**
     * Checks if dictionary.db exists in internal storage.
     * If missing or empty, triggers asynchronous download from GitHub.
     */
    private void checkAndDownloadDictionaryDatabase() {
        try {
            File dictDir = new File(getFilesDir(), "dictionaries");
            File localDb = new File(dictDir, "dictionary.db");
            if (!localDb.exists() || localDb.length() == 0) {
                LakiLogger.d("MainActivity: Internal storage does not have dictionary.db. Downloading from GitHub...");
            }
            GitHubDictionaryDownloader.getInstance().syncManifestAndCoreAsync(getApplicationContext());
        } catch (Exception e) {
            LakiLogger.e("Error checking/downloading dictionary database in MainActivity", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            refreshData();
        }
    }

    @Override
    protected void setupLakiUI() {
        setLakiContentView(
            listView, 
            getHeaderTitle(), 
            "Customize your experience", 
            false, // NO back button
            IconType.HELP, // Help icon on the right
            v -> Navigator.launch(this, HelpActivity.class)
        );
    }

    private void checkWhatsNew() {
        try {
            OverallShared shared = OverallShared.getInstance(this);
            int lastVersion = shared.getInt("last_version_code", 0);
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            int currentVersion = (int) (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? pInfo.getLongVersionCode() : pInfo.versionCode);

            String lastContentId = shared.getString("last_whats_new_content_id", "");
            String currentContentId = WhatsNewContentProvider.getContentId();

            if (currentVersion > lastVersion || !currentContentId.equals(lastContentId)) {
                WhatsNewDialog.show(this);
                shared.putInt("last_version_code", currentVersion);
                shared.putString("last_whats_new_content_id", currentContentId);
            }
        } catch (Exception e) {
            LakiLogger.e("Error checking what's new version", e);
        }
    }

    private void checkAndRequestContactsPermissionAuto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, CONTACTS_PERMISSION_CODE);
        }
    }

    @Override
    protected String getHeaderTitle() {
        return "The Keyboard";
    }

    @Override
    protected void prepareData() {
        items.add(SettingsItem.header("Setup & Configuration"));
        
        boolean isEnabled = Method.isKeyboardEnabled(this);
        SettingsItem enableItem = new SettingsItem("Enable Keyboard", "enable", "Activate in settings", IconType.SETTING);
        enableItem.label = isEnabled ? "Enabled" : "Disabled";
        enableItem.labelColor = isEnabled ? 0xFF4CAF50 : 0xFFF44336;
        enableItem.labelBgColor = isEnabled ? 0x1A4CAF50 : 0x1AF44336;
        items.add(enableItem);

        boolean isSelected = Method.isKeyboardSelected(this);
        SettingsItem selectItem = new SettingsItem("Select Input Method", "select", "Choose Laki Keyboard", IconType.KEYBOARD);
        selectItem.label = isSelected ? "Selected" : "Not Selected";
        selectItem.labelColor = isSelected ? 0xFF4CAF50 : 0xFFF44336;
        selectItem.labelBgColor = isSelected ? 0x1A4CAF50 : 0x1AF44336;
        items.add(selectItem);
        
        items.add(SettingsItem.header("Experience & Features"));
        items.add(new SettingsItem("Testing Area", "test", "Try typing here", IconType.EDITOR));

        // Promoted items for a distinctive look
        items.add(new SettingsItem("Customizations", "go_custom", "Personalize & behavior", IconType.NATURE));
        items.add(new SettingsItem("Play Game", "play_game", "Remove stress Play Games", IconType.GAMEICON));
    }

    @Override
    protected void handleAction(String action) {
        if (action == null) return;
        switch (action) {
            case "enable":
                Navigator.launchAction(this, Settings.ACTION_INPUT_METHOD_SETTINGS);
                break;
            case "select":
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.showInputMethodPicker();
                break;
            case "test":
                LakiDialog.showTestKeyboardDialog(this);
                break;
            case "go_custom":
                Navigator.launch(this, CustomizationActivity.class);
                break;
            case "play_game":
                Navigator.launch(this, PlayActivity.class);
                break;
        }
    }
}
