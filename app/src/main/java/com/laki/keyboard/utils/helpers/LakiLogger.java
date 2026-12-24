package com.laki.keyboard.utils.helpers;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * A powerful logging utility that writes to both Logcat and a persistent file.
 * Modified to specifically track errors for user download.
 */
public class LakiLogger {
    private static final String TAG = "LakiLogger";
    private static final String LOG_FILE_NAME = "logs.txt";
    private static final String ERROR_FILE_NAME = "Error.txt";
    private static final long MAX_FILE_SIZE = 1024 * 1024; // 1MB rotation limit
    private static final int ERROR_LIMIT = 500; // Maximum number of error lines to keep
    
    private static File logFile;
    private static File errorFile;
    private static final ExecutorService logExecutor = Executors.newSingleThreadExecutor();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);

    public static void init(Context context) {
        synchronized (LakiLogger.class) {
            if (logFile != null && errorFile != null) return; // Already initialized

            File dir = context.getExternalFilesDir(null);
            if (dir == null) {
                Log.e(TAG, "External files directory is null. Logger cannot initialize file paths.");
                return;
            }
            logFile = new File(dir, LOG_FILE_NAME);
            errorFile = new File(dir, ERROR_FILE_NAME);
            
            i("================================================================");
            i("LakiLogger Session Started");
            i("Device: " + Build.MANUFACTURER + " " + Build.MODEL + " (API " + Build.VERSION.SDK_INT + ")");
            logSystemHealth(context);
            i("================================================================");
        }
    }

    public static void d(String message) {
        Log.d(TAG, message);
        writeToFile(logFile, "DEBUG", message, false);
    }

    public static void i(String message) {
        Log.i(TAG, message);
        writeToFile(logFile, "INFO", message, false);
    }

    public static void w(String message) {
        Log.w(TAG, message);
        writeToFile(logFile, "WARN", message, false);
    }

    public static void e(String message) {
        Log.e(TAG, message);
        String logLine = formatLogLine("ERROR", message);
        writeToLogAndError(logLine, true);
    }

    public static void e(String message, Throwable throwable) {
        Log.e(TAG, message, throwable);
        String logLine = formatLogLine("ERROR", message + "\n" + Log.getStackTraceString(throwable));
        writeToLogAndError(logLine, true);
    }

    private static String formatLogLine(String level, String message) {
        return String.format("%s [%s] %s\n", dateFormat.format(new Date()), level, message);
    }

    private static void writeToLogAndError(String logLine, boolean sync) {
        if (sync) {
            writeSynchronously(logFile, logLine);
            writeSynchronously(errorFile, logLine);
            limitErrorFile();
        } else {
            logExecutor.execute(() -> {
                writeSynchronously(logFile, logLine);
                writeSynchronously(errorFile, logLine);
                limitErrorFile();
            });
        }
    }

    private static void limitErrorFile() {
        synchronized (LakiLogger.class) {
            if (errorFile == null || !errorFile.exists()) return;
            try {
                List<String> lines = new ArrayList<>();
                try (BufferedReader reader = new BufferedReader(new FileReader(errorFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        lines.add(line);
                    }
                }
                if (lines.size() > ERROR_LIMIT) {
                    List<String> newLines = lines.subList(lines.size() - ERROR_LIMIT, lines.size());
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(errorFile, false))) {
                        for (String l : newLines) {
                            writer.write(l);
                            writer.newLine();
                        }
                    }
                }
            } catch (IOException e) {
                Log.e(TAG, "Failed to limit Error.txt size", e);
            }
        }
    }

    /**
     * Resets the Error.txt file to 0 bytes.
     */
    public static void clearErrorFile() {
        synchronized (LakiLogger.class) {
            if (errorFile != null) {
                try (FileWriter writer = new FileWriter(errorFile, false)) {
                    writer.write("");
                    Log.i(TAG, "Error.txt has been reset to 0 bytes.");
                } catch (IOException e) {
                    Log.e(TAG, "Failed to reset Error.txt", e);
                }
            }
        }
    }

    public static void logSystemHealth(Context context) {
        try {
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (activityManager != null) {
                activityManager.getMemoryInfo(mi);
                Runtime runtime = Runtime.getRuntime();
                long usedMem = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
                long maxMem = runtime.maxMemory() / 1024 / 1024;
                i(String.format(Locale.US, "System Health: App Mem: %dMB/%dMB | System Avail: %dMB | LowMem: %b", 
                        usedMem, maxMem, mi.availMem / 1024 / 1024, mi.lowMemory));
            }
        } catch (Exception ignored) {}
    }

    private static void writeToFile(File targetFile, String level, String message, boolean synchronous) {
        if (targetFile == null) return;
        final String logLine = formatLogLine(level, message);
        if (synchronous) {
            writeSynchronously(targetFile, logLine);
        } else {
            logExecutor.execute(() -> writeSynchronously(targetFile, logLine));
        }
    }

    private static void writeSynchronously(File targetFile, String logLine) {
        if (targetFile == null) return;
        synchronized (LakiLogger.class) {
            try {
                if (targetFile == logFile) checkRotation(targetFile, LOG_FILE_NAME);
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, true))) {
                    writer.write(logLine);
                }
            } catch (IOException e) {
                Log.e(TAG, "Failed to write to " + targetFile.getName(), e);
            }
        }
    }

    private static void checkRotation(File targetFile, String name) {
        if (targetFile.exists() && targetFile.length() > MAX_FILE_SIZE) {
            File backup = new File(targetFile.getParent(), name + ".old");
            if (backup.exists()) backup.delete();
            targetFile.renameTo(backup);
        }
    }

    public static File getErrorFile() {
        return errorFile;
    }
}

