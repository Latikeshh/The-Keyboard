package com.laki.keyboard.ai.loaders;

import android.content.Context;

import com.laki.keyboard.utils.helpers.LakiLogger;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages downloading and updating the single optimized SQLite dictionary database (dictionary.db)
 * from GitHub Raw repository.
 * Remote URL: <a href="https://raw.githubusercontent.com/Latikeshh/dictionary/main/">...</a>
 */
public class GitHubDictionaryDownloader {
    private static final String BASE_URL = "https://raw.githubusercontent.com/Latikeshh/dictionary/main/";
    private static GitHubDictionaryDownloader instance;

    public interface OnSyncListener {
        void onSyncStateChanged(boolean syncing);
    }

    private final List<OnSyncListener> listeners = new CopyOnWriteArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean isSyncing = false;

    public static synchronized GitHubDictionaryDownloader getInstance() {
        if (instance == null) {
            instance = new GitHubDictionaryDownloader();
        }
        return instance;
    }

    private GitHubDictionaryDownloader() {}

    public void addOnSyncListener(OnSyncListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeOnSyncListener(OnSyncListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public boolean isSyncing() {
        return isSyncing;
    }

    private void notifySyncState(boolean syncing) {
        for (OnSyncListener l : listeners) {
            try {
                l.onSyncStateChanged(syncing);
            } catch (Exception e) {
                LakiLogger.e("Error notifying sync listener", e);
            }
        }
    }

    /**
     * Performs background check on GitHub manifest.json and downloads updated dictionary.db if new version available.
     */
    public synchronized void syncManifestAndCoreAsync(Context context) {
        if (context == null || isSyncing) return;
        isSyncing = true;
        notifySyncState(true);

        executor.execute(() -> {
            try {
                LakiLogger.d("Checking GitHub for dictionary.db updates...");
                String manifestStr = fetchUrlString();
                String dbFileName = "dictionary.db";
                String remoteMd5 = "";
                String downloadUrl = "https://github.com/Latikeshh/dictionary/releases/download/v1.1/dictionary.db";

                if (manifestStr != null && !manifestStr.isEmpty()) {
                    try {
                        JSONObject manifestJson = new JSONObject(manifestStr);
                        if (manifestJson.has("database")) {
                            JSONObject dbMeta = manifestJson.getJSONObject("database");
                            dbFileName = dbMeta.optString("file", "dictionary.db");
                            remoteMd5 = dbMeta.optString("md5", "");
                            downloadUrl = dbMeta.optString("download_url", downloadUrl);
                        }
                    } catch (Exception ignored) {}
                }

                File dictDir = new File(context.getFilesDir(), "dictionaries");
                if (!dictDir.exists()) {
                    boolean created = dictDir.mkdirs();
                    LakiLogger.d("Created dictionary directory: " + created);
                }

                File localDb = new File(dictDir, "dictionary.db");
                if (localDb.exists() && localDb.length() > 0 && !remoteMd5.isEmpty()) {
                    String localMd5 = calculateMd5(localDb);
                    if (remoteMd5.equalsIgnoreCase(localMd5)) {
                        LakiLogger.d("Local dictionary.db is already up to date with GitHub (MD5 match).");
                        return;
                    }
                }

                LakiLogger.d("Downloading " + dbFileName + " from " + downloadUrl);
                File tmpFile = new File(dictDir, "dictionary.db.tmp");
                boolean downloaded = downloadFile(downloadUrl, tmpFile);

                if (downloaded && tmpFile.exists() && tmpFile.length() > 0) {
                    boolean replaced = SQLiteDictionaryHelper.getInstance(context).replaceDatabaseFile(tmpFile);
                    LakiLogger.d("Dictionary database updated successfully from GitHub: " + replaced);
                } else {
                    if (tmpFile.exists()) {
                        boolean deleted = tmpFile.delete();
                        LakiLogger.d("Deleted temp file: " + deleted);
                    }
                    LakiLogger.w("Failed to download valid dictionary.db from GitHub.");
                }

            } catch (Exception e) {
                LakiLogger.e("Error syncing dictionary.db from GitHub", e);
            } finally {
                isSyncing = false;
                notifySyncState(false);
            }
        });
    }

    private String fetchUrlString() {
        String urlStr = BASE_URL + "manifest.json";
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "LakiKeyboard-AndroidApp");

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                    return sb.toString();
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error fetching URL: " + urlStr, e);
        } finally {
            if (conn != null) conn.disconnect();
        }
        return null;
    }

    private boolean downloadFile(String fullUrl, File targetFile) {
        HttpURLConnection conn = null;
        try (FileOutputStream out = new FileOutputStream(targetFile)) {
            URL url = new URL(fullUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "LakiKeyboard-AndroidApp");

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                try (InputStream in = conn.getInputStream()) {
                    byte[] buffer = new byte[16384];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                    out.flush();
                    return true;
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error downloading file: " + fullUrl, e);
        } finally {
            if (conn != null) conn.disconnect();
        }
        return false;
    }

    private String calculateMd5(File file) {
        try (InputStream in = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            byte[] hashBytes = digest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
