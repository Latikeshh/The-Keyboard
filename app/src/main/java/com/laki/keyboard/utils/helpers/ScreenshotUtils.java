package com.laki.keyboard.utils.helpers;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;

import androidx.core.content.FileProvider;
import androidx.palette.graphics.Palette;

import com.laki.keyboard.games.stats.GameStats;
import com.laki.keyboard.games.stats.StatsManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;

public class ScreenshotUtils {

    /**
     * Standard share method. Automatically detects a vibrant color from the screenshot 
     * to use for the score rendering.
     */
    public static void shareScreenshot(Activity activity, View view, String gameId, String score) {
        Bitmap bitmap = captureView(view);
        if (bitmap == null) return;

        int themeColor = Color.TRANSPARENT;
        
        // Extract a vibrant color from the game screenshot for dynamic theme
        Palette palette = Palette.from(bitmap).generate();
        themeColor = palette.getVibrantColor(palette.getMutedColor(Color.TRANSPARENT));

        boolean isHighScore = checkIsHighScore(activity, gameId, score);
        if ("wordboard".equals(normalizeGameKey(gameId))) {
            ScreenshotScoreboardRenderer.drawWordBoardTopScoreArt(bitmap, normalizeScore(score), themeColor, isHighScore);
        } else {
            ScreenshotScoreboardRenderer.drawAmazingBrickTopScoreArt(bitmap, normalizeScore(score), themeColor, isHighScore);
        }

        Uri uri = saveBitmap(activity, bitmap);
        if (uri != null) {
            shareImageUri(activity, uri, gameId, score);
        }
    }

    /**
     * Share method with an explicit color for the score rendering.
     */
    public static void shareScreenshot(Activity activity, View view, String gameId, String score, int obstacleColor) {
        Bitmap bitmap = captureView(view);
        if (bitmap == null) return;
        
        boolean isHighScore = checkIsHighScore(activity, gameId, score);
        drawCenterScoreArt(bitmap, gameId, score, obstacleColor, isHighScore);

        Uri uri = saveBitmap(activity, bitmap);
        if (uri != null) {
            shareImageUri(activity, uri, gameId, score);
        }
    }

    private static boolean checkIsHighScore(Context context, String gameId, String scoreStr) {
        try {
            int currentScore = Integer.parseInt(scoreStr.replaceAll("[^0-9]", ""));
            String gameKey = normalizeGameKey(gameId).toUpperCase(Locale.US);
            
            // Get stats from StatsManager which loads them from JSON (as per your current setup)
            GameStats gameStats = StatsManager.getInstance().getStats(gameKey);
            return currentScore >= gameStats.bestScore && currentScore > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static Bitmap captureView(View view) {
        try {
            Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            view.draw(canvas);
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Uri saveBitmap(Context context, Bitmap bitmap) {
        File imagesFolder = new File(context.getCacheDir(), "images");
        Uri uri = null;
        try {
            if (!imagesFolder.exists()) {
                imagesFolder.mkdirs();
            }
            File file = new File(imagesFolder, "shared_score.png");
            FileOutputStream stream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
            stream.flush();
            stream.close();
            uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return uri;
    }

    private static void drawCenterScoreArt(Bitmap bitmap, String gameId, String score, int themeColor, boolean isHighScore) {
        if (bitmap == null) return;

        String scoreText = normalizeScore(score);
        String gameKey = normalizeGameKey(gameId);

        if ("amazingbrick".equals(gameKey)) {
            if (themeColor != Color.TRANSPARENT) {
                ScreenshotScoreboardRenderer.drawAmazingBrickTopScoreArt(bitmap, scoreText, themeColor, isHighScore);
            } else {
                ScreenshotScoreboardRenderer.drawAmazingBrickTopScoreArt(bitmap, scoreText, isHighScore);
            }
        } else if ("wordboard".equals(gameKey)) {
            ScreenshotScoreboardRenderer.drawWordBoardTopScoreArt(bitmap, scoreText, isHighScore);
        } else {
            // Default coloring for other games
            String gameName = getGameDisplayName(gameId);
            String labelText = isHighScore ? "HIGH SCORE" : "SCORE";
            if (themeColor != Color.TRANSPARENT) {
                int[] scoreGradient = ScreenshotScoreboardRenderer.generateGradientFromColor(themeColor);
                int[] footerGradient = ScreenshotScoreboardRenderer.generateGradientFromColor(themeColor);
                ScreenshotScoreboardRenderer.drawDynamicScoreboard(
                        bitmap, 
                        scoreText, 
                        gameName, 
                        labelText,
                        new int[]{0xFFFFD54F, 0xFFFF8F00}, // Default Orange Label
                        scoreGradient,
                        footerGradient
                );
            } else {
                // Fallback to default style
                ScreenshotScoreboardRenderer.drawWordBoardTopScoreArt(bitmap, scoreText, isHighScore);
            }
        }
    }

    private static String getGameDisplayName(String gameId) {
        String gameKey = normalizeGameKey(gameId);
        if ("amazingbrick".equals(gameKey)) return "Amazing Brick";
        if ("wordboard".equals(gameKey)) return "Word Board";
        if (gameId == null || gameId.trim().isEmpty()) return "The Game";
        return gameId;
    }

    private static String normalizeScore(String score) {
        if (score == null) return "0";

        String trimmed = score.trim();
        if (trimmed.isEmpty()) return "0";

        String numeric = trimmed.replaceAll("[^0-9-]", "");
        if (numeric.isEmpty() || "-".equals(numeric)) return trimmed;

        try {
            long value = Long.parseLong(numeric);
            return String.format(Locale.US, "%,d", value);
        } catch (NumberFormatException ignored) {
            return trimmed;
        }
    }

    private static void shareImageUri(Activity activity, Uri uri, String gameId, String score) {
        String gameName = getGameDisplayName(gameId);

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setType("image/png");
        intent.putExtra(Intent.EXTRA_TEXT, "I just scored " + score + " in " + gameName + "! Can you beat me? #TheKeyboard");
        activity.startActivity(Intent.createChooser(intent, "Share Score"));
    }

    private static String normalizeGameKey(String gameId) {
        if (gameId == null) return "";
        return gameId.toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
    }
}
