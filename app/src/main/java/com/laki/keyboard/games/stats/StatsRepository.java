package com.laki.keyboard.games.stats;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatsRepository {
    private static final String TAG = "StatsRepository";
    private final Gson gson = new Gson();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public interface LoadCallback {
        void onLoaded(Map<String, GameStats> stats);
    }

    public void loadStats(Context context, LoadCallback callback) {
        executor.execute(() -> {
            Map<String, GameStats> stats = loadStatsSync(context);
            if (callback != null) {
                callback.onLoaded(stats);
            }
        });
    }

    public Map<String, GameStats> loadStatsSync(Context context) {
        Map<String, GameStats> stats = loadFromInternal(context);
        boolean restoredFromBackup = false;
        
        // If internal stats are missing or empty, try restoring from Downloads
        if (stats == null || stats.isEmpty()) {
            stats = loadFromDownloads();
            if (stats != null && !stats.isEmpty()) {
                restoredFromBackup = true;
                Log.d(TAG, "Stats restored from Downloads folder");
            }
        }
        
        if (stats == null) {
            stats = new HashMap<>();
        }
        
        // If we restored from backup, save it back to internal storage immediately
        if (restoredFromBackup) {
            saveToInternal(context, gson.toJson(stats));
        }
        
        return stats;
    }

    public void saveStats(Context context, Map<String, GameStats> stats) {
        executor.execute(() -> {
            String json = gson.toJson(stats);
            saveToInternal(context, json);
            saveToDownloads(json);
        });
    }

    private Map<String, GameStats> loadFromInternal(Context context) {
        File file = new File(context.getFilesDir(), StatsConstants.FILE_NAME);
        return readFile(file);
    }

    private void saveToInternal(Context context, String json) {
        File file = new File(context.getFilesDir(), StatsConstants.FILE_NAME);
        writeFile(file, json);
    }

    private Map<String, GameStats> loadFromDownloads() {
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), StatsConstants.FILE_NAME);
        return readFile(file);
    }

    private void saveToDownloads(String json) {
        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }
            File file = new File(downloadsDir, StatsConstants.FILE_NAME);
            writeFile(file, json);
        } catch (Exception e) {
            Log.e(TAG, "Error saving to downloads. This may be due to storage permissions.", e);
        }
    }

    private Map<String, GameStats> readFile(File file) {
        if (!file.exists()) return null;
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            fis.read(data);
            String json = new String(data, StandardCharsets.UTF_8);
            Type type = new TypeToken<Map<String, GameStats>>() {}.getType();
            return gson.fromJson(json, type);
        } catch (IOException e) {
            Log.e(TAG, "Error reading file: " + file.getAbsolutePath(), e);
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing JSON from: " + file.getAbsolutePath(), e);
            return null;
        }
    }

    private void writeFile(File file, String json) {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Log.e(TAG, "Error writing file: " + file.getAbsolutePath(), e);
        }
    }
}
