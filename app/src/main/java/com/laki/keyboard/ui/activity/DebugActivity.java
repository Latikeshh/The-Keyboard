package com.laki.keyboard.ui.activity;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.laki.keyboard.ai.ContactSyncManager;
import com.laki.keyboard.ai.engine.AIEngine;
import com.laki.keyboard.core.SymSpellSingleton;
import com.laki.keyboard.managers.UserDictionaryDatabase;
import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.validators.InputValidator;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class DebugActivity extends BaseSettingsActivity {

    private static final int CONTACTS_PERMISSION_CODE = 201;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void setupLakiUI() {
        setLakiContentView(listView, getHeaderTitle(), "Advanced developer options", true, null, null);
        
        if (toolbarView != null) {
            toolbarView.setOnLongClickListener(v -> {
                Navigator.launch(this, SecretPasswordActivity.class);
                return true;
            });
        }
    }

    @Override
    protected String getHeaderTitle() {
        return "Debug Options";
    }

    @Override
    protected void prepareData() {
        items.add(new SettingsItem("GitHub Dictionary Status", "check_dict_stats", "View 384k+ SQLite word count & sync status", IconType.SYNC));
        items.add(new SettingsItem("Keyboard Playground", "playground", "Test QWERTY, Emojis, Numbers & Themes", IconType.GAMEICON));
        items.add(new SettingsItem("Check Error Log", "check_error", "Verify if Error.txt is being generated", IconType.HELP));
        items.add(new SettingsItem("Sync Contact Names", "sync_contacts", "Help AI recognize your friends", IconType.NATURE));
        items.add(new SettingsItem("Download Data (ZIP)", "download_words", "Export vocabulary and Error.txt", IconType.CLIPBOARD));
    }

    @Override
    protected void handleAction(String action) {
        switch (action) {
            case "check_dict_stats":
                showDictionaryStatsDialog();
                break;
            case "playground":
                Navigator.launch(this, TestKeyboardActivity.class);
                break;
            case "check_error":
                checkErrorStatus();
                break;

            case "sync_contacts":
                checkAndRequestContactsPermission();
                break;
            case "download_words":
                downloadDataZip();
                break;
        }
    }

    private void showDictionaryStatsDialog() {
        String info = com.laki.keyboard.ai.dictionaries.DictionaryStats.getDetailedDictionaryInfo(this);
        android.widget.TextView tv = new android.widget.TextView(this);
        tv.setText(info);
        tv.setTextSize(13);
        tv.setTextColor(0xFF00E5FF);
        tv.setBackgroundColor(0x2200E5FF);
        tv.setPadding(30, 30, 30, 30);
        tv.setTypeface(android.graphics.Typeface.MONOSPACE);

        new com.laki.keyboard.ui.components.LakiDialog(this)
                .setTitle("GitHub Dictionary Status")
                .setCustomView(tv)
                .setPositiveButton("Force GitHub Sync", v -> {
                    LakiToast.showInfo(this, "Checking GitHub for updates...");
                    com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader.getInstance().syncManifestAndCoreAsync(getApplicationContext());
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void checkAndRequestContactsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, CONTACTS_PERMISSION_CODE);
        } else {
            reinitAIWithContacts();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CONTACTS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                ContactSyncManager.getInstance(this).startAutoSync();
                reinitAIWithContacts();
            } else {
                LakiToast.showError(this, "Permission denied. AI will not learn contact names.");
            }
        }
    }

    private void reinitAIWithContacts() {
        LakiToast.showInfo(this, "Syncing contacts with AI...");
        SymSpellSingleton.forceInit(this);
        LakiToast.showSuccess(this, "Success! AI now recognizes your friends.");
    }

    private void checkErrorStatus() {
        File errorFile = LakiLogger.getErrorFile();
        if (errorFile != null && errorFile.exists()) {
            long size = errorFile.length();
            LakiToast.showInfo(this, "Error.txt is active (" + size + " bytes).");
        } else {
            LakiLogger.e("Manual check: Initializing Error.txt for verification.");
            LakiToast.showInfo(this, "Error.txt was missing. Created a test entry now.");
        }
    }

    private void downloadDataZip() {
        try {
            UserDictionaryDatabase db = UserDictionaryDatabase.getInstance(this);
            Map<String, Long> wordMap = db.getLearnedWords();
            Set<String> systemWords = AIEngine.getInstance().getSystemWords();
            InputValidator validator = new InputValidator();

            Set<String> invalidWordsToErase = new HashSet<>();
            List<Map.Entry<String, Long>> filteredWords = new ArrayList<>();

            for (Map.Entry<String, Long> entry : wordMap.entrySet()) {
                String word = entry.getKey();
                if (!validator.shouldSave(word)) {
                    invalidWordsToErase.add(word);
                } else if (!systemWords.contains(word)) {
                    filteredWords.add(entry);
                }
            }
            
            if (!invalidWordsToErase.isEmpty()) {
                db.removeLearnedWords(invalidWordsToErase);
                LakiLogger.i("Data Sanitization: Erased " + invalidWordsToErase.size() + " invalid words during ZIP export.");
            }
            
            String zipFileName = "Laki_Debug_Data_" + System.currentTimeMillis() + ".zip";
            OutputStream outputStream;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, zipFileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/zip");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new Exception("Failed to create MediaStore entry");
                outputStream = getContentResolver().openOutputStream(uri);
            } else {
                File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File file = new File(downloadDir, zipFileName);
                outputStream = new FileOutputStream(file);
            }

            if (outputStream == null) return;

            try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {
                if (!filteredWords.isEmpty()) {
                    int wordsPerFile = 666;
                    int totalWords = filteredWords.size();
                    int fileIndex = 1;

                    for (int start = 0; start < totalWords; start += wordsPerFile) {
                        int end = Math.min(start + wordsPerFile, totalWords);
                        List<Map.Entry<String, Long>> subList = filteredWords.subList(start, end);
                        
                        zos.putNextEntry(new ZipEntry("words" + fileIndex + ".txt"));
                        OutputStreamWriter writer = new OutputStreamWriter(zos);
                        for (Map.Entry<String, Long> entry : subList) {
                            writer.append(entry.getKey()).append(",").append(String.valueOf(entry.getValue())).append("\n");
                        }
                        writer.flush();
                        zos.closeEntry();
                        fileIndex++;
                    }
                }

                File errorFile = LakiLogger.getErrorFile();
                if (errorFile != null && errorFile.exists()) {
                    zos.putNextEntry(new ZipEntry("Error.txt"));
                    try (InputStream fis = new FileInputStream(errorFile)) {
                        byte[] buffer = new byte[4096];
                        int len;
                        while ((len = fis.read(buffer)) > 0) {
                            zos.write(buffer, 0, len);
                        }
                    }
                    zos.flush();
                    zos.closeEntry();
                }

                zos.finish();
                LakiLogger.clearErrorFile();
            }

            String successMsg = "ZIP Saved (" + filteredWords.size() + " words).";
            if (!invalidWordsToErase.isEmpty()) {
                successMsg += " Erased " + invalidWordsToErase.size() + " invalid entries.";
            }
            LakiToast.showSuccess(this, successMsg);
        } catch (Exception e) {
            LakiToast.showError(this, "Export failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
