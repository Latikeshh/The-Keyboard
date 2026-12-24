package com.laki.keyboard.games;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Environment;
import android.util.Log;

import com.laki.keyboard.games.stats.StatsConstants;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;
import java.util.Arrays;
import java.util.List;

public class GameDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "laki_games_internal.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_WORDBOARD = "wordboard_save";
    public static final String TABLE_AMAZINGBRICK = "amazingbrick_save";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_DATA = "data";
    private static final String COLUMN_TIME = "timestamp";
    
    private final Context context;

    public GameDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
        restoreFromDownloads();
        cleanupRemovedGames();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createTable(db, TABLE_WORDBOARD);
        createTable(db, TABLE_AMAZINGBRICK);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
    }

    private void createTable(SQLiteDatabase db, String tableName) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + tableName + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY, " +
                COLUMN_DATA + " TEXT, " +
                COLUMN_TIME + " LONG)");
    }

    private void cleanupRemovedGames() {
        try {
            SQLiteDatabase db = getWritableDatabase();
            List<String> supported = Arrays.asList(StatsConstants.SUPPORTED_GAMES);

            if (!supported.contains(StatsConstants.GAME_WORDBOARD)) {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORDBOARD);
            }
            
            // Explicitly remove legacy games
            db.execSQL("DROP TABLE IF EXISTS sudoku_save");
            
        } catch (Exception e) {
            Log.e("GameDatabase", "Error during cleanup", e);
        }
    }

    private String getTableName(String gameId) {
        if (StatsConstants.GAME_WORDBOARD.equals(gameId)) return TABLE_WORDBOARD;
        if (StatsConstants.GAME_AMAZINGBRICK.equals(gameId)) return TABLE_AMAZINGBRICK;
        return "generic_save";
    }

    public void saveGame(String gameId, String jsonData) {
        SQLiteDatabase db = getWritableDatabase();
        String tableName = getTableName(gameId);
        
        createTable(db, tableName);
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_ID, 1);
        values.put(COLUMN_DATA, jsonData);
        values.put(COLUMN_TIME, System.currentTimeMillis());
        db.insertWithOnConflict(tableName, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        
        backupToDownloads();
    }

    public String loadGame(String gameId) {
        try {
            SQLiteDatabase db = getReadableDatabase();
            String tableName = getTableName(gameId);
            
            Cursor cursor = db.query(tableName, new String[]{COLUMN_DATA}, COLUMN_ID + "=1", null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                String data = cursor.getString(0);
                cursor.close();
                return data;
            }
            if (cursor != null) cursor.close();
        } catch (Exception e) {
            Log.e("GameDatabase", "Error loading game: " + gameId, e);
        }
        return null;
    }

    public void clearSave(String gameId) {
        try {
            getWritableDatabase().delete(getTableName(gameId), COLUMN_ID + "=1", null);
            backupToDownloads();
        } catch (Exception ignored) {}
    }

    private void backupToDownloads() {
        try {
            File dbFile = context.getDatabasePath(DATABASE_NAME);
            File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadDir.exists()) downloadDir.mkdirs();
            File backupFile = new File(downloadDir, "laki_games_backup.db");

            if (dbFile.exists()) {
                try (FileInputStream inStream = new FileInputStream(dbFile);
                     FileOutputStream outStream = new FileOutputStream(backupFile)) {
                    FileChannel inChannel = inStream.getChannel();
                    FileChannel outChannel = outStream.getChannel();
                    inChannel.transferTo(0, inChannel.size(), outChannel);
                }
            }
        } catch (Exception e) {
            Log.e("GameDatabase", "Failed to backup database", e);
        }
    }

    private void restoreFromDownloads() {
        try {
            File dbFile = context.getDatabasePath(DATABASE_NAME);
            if (dbFile.exists() && dbFile.length() > 0) return; // Don't restore if local DB exists and is not empty

            File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File backupFile = new File(downloadDir, "laki_games_backup.db");

            if (backupFile.exists()) {
                dbFile.getParentFile().mkdirs();
                try (FileInputStream inStream = new FileInputStream(backupFile);
                     FileOutputStream outStream = new FileOutputStream(dbFile)) {
                    FileChannel inChannel = inStream.getChannel();
                    FileChannel outChannel = outStream.getChannel();
                    inChannel.transferTo(0, inChannel.size(), outChannel);
                }
                Log.d("GameDatabase", "Database restored from Downloads");
            }
        } catch (Exception e) {
            Log.e("GameDatabase", "Failed to restore database", e);
        }
    }
}
