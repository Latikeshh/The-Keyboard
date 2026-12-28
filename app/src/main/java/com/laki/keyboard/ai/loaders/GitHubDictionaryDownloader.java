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

    public enum SyncStatus {
        CHECKING,
        DOWNLOADING,
        UP_TO_DATE,
        UPDATED,
        ERROR
    }

    public interface OnSyncListener {
        void onSyncStateChanged(SyncStatus status);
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

    private void notifySyncState(SyncStatus status) {
        for (OnSyncListener l : listeners) {
            try {
                l.onSyncStateChanged(status);
            } catch (Exception e) {
                LakiLogger.e("Error notifying sync listener", e);
            }
        }
    }

    /**
     * Performs background check on GitHub manifest.json and downloads updated dictionary.db if new version available.
     */
    public synchronized void syncManifestAndCoreAsync(Context context) {
        syncManifestAndCoreAsync(context, false);
    }

    public synchronized void syncManifestAndCoreAsync(Context context, boolean force) {
        if (context == null || isSyncing) return;

        if (!force) {
            long lastCheck = com.laki.keyboard.managers.OverallShared.getInstance(context).getLong("last_manifest_check_time", 0);
            long now = System.currentTimeMillis();
            if (now - lastCheck < 12 * 60 * 60 * 1000L) {
                LakiLogger.d("Dictionary sync check skipped (12h cooldown active).");
                return;
            }
        }

        com.laki.keyboard.managers.OverallShared.getInstance(context).putLong("last_manifest_check_time", System.currentTimeMillis());

        isSyncing = true;
        notifySyncState(SyncStatus.CHECKING);

        executor.execute(() -> {
            try {
                LakiLogger.d("Checking GitHub for dictionary.db updates...");
                String manifestStr = fetchUrlString();
                if (manifestStr == null || manifestStr.trim().isEmpty()) {
                    LakiLogger.d("Could not fetch remote manifest.json, skipping update check.");
                    notifySyncState(SyncStatus.ERROR);
                    return;
                }

                incrementManifestDownloadCount(context);

                String remoteVersion = "";
                String remoteMd5 = "";
                String downloadUrl = "https://github.com/Latikeshh/dictionary/releases/download/v1.0/dictionary.db";
                String dbFileName = "dictionary.db";

                try {
                    JSONObject manifestJson = new JSONObject(manifestStr);
                    remoteVersion = String.valueOf(manifestJson.opt("version"));
                    if (manifestJson.has("database")) {
                        JSONObject dbMeta = manifestJson.getJSONObject("database");
                        dbFileName = dbMeta.optString("file", "dictionary.db");
                        remoteMd5 = dbMeta.optString("md5", "");
                        downloadUrl = dbMeta.optString("download_url", downloadUrl);
                    }
                } catch (Exception e) {
                    LakiLogger.e("Error parsing manifest.json", e);
                }

                File dictDir = new File(context.getFilesDir(), "dictionaries");
                if (!dictDir.exists()) {
                    boolean created = dictDir.mkdirs();
                    LakiLogger.d("Created dictionary directory: " + created);
                }

                File localDb = new File(dictDir, "dictionary.db");
                File localManifestFile = new File(dictDir, "manifest.json");

                // Compare remote manifest vs local manifest & local file MD5
                if (localDb.exists() && localDb.length() > 0 && localManifestFile.exists()) {
                    String localManifestStr = readStringFromFile(localManifestFile);
                    if (localManifestStr != null && !localManifestStr.trim().isEmpty()) {
                        try {
                            JSONObject localJson = new JSONObject(localManifestStr);
                            String localVersion = String.valueOf(localJson.opt("version"));
                            String localMd5 = "";
                            if (localJson.has("database")) {
                                localMd5 = localJson.getJSONObject("database").optString("md5", "");
                            }

                            if (!remoteMd5.isEmpty() && remoteMd5.equalsIgnoreCase(localMd5) && remoteVersion.equals(localVersion)) {
                                LakiLogger.d("Local manifest & MD5 match GitHub (version=" + remoteVersion + ", md5=" + remoteMd5 + "). Skipping 28MB download.");
                                notifySyncState(SyncStatus.UP_TO_DATE);
                                return;
                            }
                        } catch (Exception ignored) {}
                    }

                    // Fallback direct file MD5 check
                    if (!remoteMd5.isEmpty()) {
                        String computedMd5 = calculateMd5(localDb);
                        if (remoteMd5.equalsIgnoreCase(computedMd5)) {
                            saveStringToFile(localManifestFile, manifestStr);
                            LakiLogger.d("Local dictionary.db MD5 matches remote. Saved manifest.json and skipping download.");
                            notifySyncState(SyncStatus.UP_TO_DATE);
                            return;
                        }
                    }
                }

                LakiLogger.d("Downloading " + dbFileName + " (version=" + remoteVersion + ") from " + downloadUrl);
                notifySyncState(SyncStatus.DOWNLOADING);
                File tmpFile = new File(dictDir, "dictionary.db.tmp");
                boolean downloaded = downloadFile(downloadUrl, tmpFile);

                if (downloaded && tmpFile.exists() && tmpFile.length() > 0) {
                    boolean replaced = SQLiteDictionaryHelper.getInstance(context).replaceDatabaseFile(tmpFile);
                    if (replaced) {
                        incrementDictionaryDownloadCount(context);
                        // Explicitly download and save local manifest.json alongside dictionary.db
                        boolean manifestDownloaded = downloadManifestFile(localManifestFile);
                        if (!manifestDownloaded) {
                            saveStringToFile(localManifestFile, manifestStr);
                        }
                        LakiLogger.d("Dictionary database & manifest.json downloaded and updated successfully from GitHub: version=" + remoteVersion);
                        notifySyncState(SyncStatus.UPDATED);
                    } else {
                        LakiLogger.w("Failed to replace database file.");
                        notifySyncState(SyncStatus.ERROR);
                    }
                } else {
                    if (tmpFile.exists()) {
                        boolean deleted = tmpFile.delete();
                        LakiLogger.d("Deleted temp file: " + deleted);
                    }
                    LakiLogger.w("Failed to download valid dictionary.db from GitHub.");
                    notifySyncState(SyncStatus.ERROR);
                }

            } catch (Exception e) {
                LakiLogger.e("Error syncing dictionary.db from GitHub", e);
                notifySyncState(SyncStatus.ERROR);
            } finally {
                isSyncing = false;
            }
        });
    }

    private String fetchUrlString() {
        String urlStr = BASE_URL + "manifest.json";
        HttpURLConnection conn = null;
        try {
            String currentUrl = urlStr;
            int redirectCount = 0;
            while (redirectCount < 5) {
                URL url = new URL(currentUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", "LakiKeyboard-AndroidApp");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_MOVED_PERM ||
                    responseCode == HttpURLConnection.HTTP_MOVED_TEMP ||
                    responseCode == HttpURLConnection.HTTP_SEE_OTHER ||
                    responseCode == 307 || responseCode == 308) {

                    String newUrl = conn.getHeaderField("Location");
                    if (newUrl != null && !newUrl.trim().isEmpty()) {
                        currentUrl = newUrl.trim();
                        redirectCount++;
                        conn.disconnect();
                        continue;
                    }
                }

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line);
                        }
                        return sb.toString();
                    }
                } else {
                    LakiLogger.w("HTTP response code for fetchUrl: " + responseCode);
                    return null;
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
        try {
            String currentUrl = fullUrl;
            int redirectCount = 0;
            while (redirectCount < 5) {
                URL url = new URL(currentUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(45000);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", "LakiKeyboard-AndroidApp");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_MOVED_PERM ||
                    responseCode == HttpURLConnection.HTTP_MOVED_TEMP ||
                    responseCode == HttpURLConnection.HTTP_SEE_OTHER ||
                    responseCode == 307 || responseCode == 308) {

                    String newUrl = conn.getHeaderField("Location");
                    if (newUrl != null && !newUrl.trim().isEmpty()) {
                        currentUrl = newUrl.trim();
                        redirectCount++;
                        conn.disconnect();
                        continue;
                    }
                }

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    try (InputStream in = conn.getInputStream();
                         FileOutputStream out = new FileOutputStream(targetFile)) {
                        byte[] buffer = new byte[16384];
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }
                        out.flush();
                        return true;
                    }
                } else {
                    LakiLogger.w("HTTP response code for downloadFile: " + responseCode);
                    return false;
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

    public boolean downloadManifestFile(File localManifestFile) {
        if (localManifestFile == null) return false;
        String manifestUrl = BASE_URL + "manifest.json";
        File tmpManifest = new File(localManifestFile.getParentFile(), "manifest.json.tmp");
        boolean downloaded = downloadFile(manifestUrl, tmpManifest);
        if (downloaded && tmpManifest.exists() && tmpManifest.length() > 0) {
            if (localManifestFile.exists()) {
                boolean deleted = localManifestFile.delete();
                LakiLogger.d("Deleted old local manifest file: " + deleted);
            }
            boolean renamed = tmpManifest.renameTo(localManifestFile);
            if (!renamed) {
                try (InputStream in = new FileInputStream(tmpManifest);
                     FileOutputStream out = new FileOutputStream(localManifestFile)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                    out.flush();
                    renamed = true;
                    boolean deletedTmp = tmpManifest.delete();
                    LakiLogger.d("Deleted tmp manifest file: " + deletedTmp);
                } catch (Exception e) {
                    LakiLogger.e("Error copying tmp manifest to local manifest", e);
                }
            }
            return renamed;
        }
        return false;
    }

    private String readStringFromFile(File file) {
        if (file == null || !file.exists() || file.length() == 0) return null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } catch (Exception e) {
            LakiLogger.e("Error reading file: " + file.getAbsolutePath(), e);
            return null;
        }
    }

    private void saveStringToFile(File file, String content) {
        if (file == null || content == null) return;
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes());
            out.flush();
        } catch (Exception e) {
            LakiLogger.e("Error saving file: " + file.getAbsolutePath(), e);
        }
    }

    private static final String PREF_DICT_DOWNLOAD_COUNT = "dict_db_download_count";
    private static final String PREF_MANIFEST_DOWNLOAD_COUNT = "manifest_download_count";

    public int getDictionaryDownloadCount(Context context) {
        if (context == null) return 0;
        return com.laki.keyboard.managers.OverallShared.getInstance(context).getInt(PREF_DICT_DOWNLOAD_COUNT, 0);
    }

    public int getManifestDownloadCount(Context context) {
        if (context == null) return 0;
        return com.laki.keyboard.managers.OverallShared.getInstance(context).getInt(PREF_MANIFEST_DOWNLOAD_COUNT, 0);
    }

    private void incrementManifestDownloadCount(Context context) {
        if (context == null) return;
        int current = getManifestDownloadCount(context);
        com.laki.keyboard.managers.OverallShared.getInstance(context).putInt(PREF_MANIFEST_DOWNLOAD_COUNT, current + 1);
    }

    private void incrementDictionaryDownloadCount(Context context) {
        if (context == null) return;
        int current = getDictionaryDownloadCount(context);
        com.laki.keyboard.managers.OverallShared.getInstance(context).putInt(PREF_DICT_DOWNLOAD_COUNT, current + 1);
    }
}
