package com.laki.keyboard.managers;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import androidx.palette.graphics.Palette;

import com.laki.keyboard.base.BaseLakiComponent;

import java.util.ArrayList;
import java.util.List;

public class AppThemeManager extends BaseLakiComponent {

    private final Context context;

    public AppThemeManager(Context context) {
        this.context = context;
    }

    public static class ThemeColors {
        public final String highlightKey;
        public final int highlightColor;
        public final String appName;
        public final String packageName;
        public final boolean isSystemApp;

        public ThemeColors(String highlightKey, int highlightColor, String appName, String packageName, boolean isSystemApp) {
            this.highlightKey = highlightKey;
            this.highlightColor = highlightColor;
            this.appName = appName;
            this.packageName = packageName;
            this.isSystemApp = isSystemApp;
        }
    }

    public List<ThemeColors> getApps(boolean includeSystem, boolean includeUser) {
        List<ThemeColors> apps = new ArrayList<>();
        try {
            PackageManager pm = context.getPackageManager();
            List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);

            for (ApplicationInfo packageInfo : packages) {
                boolean isSystem = (packageInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                
                if (isSystem && !includeSystem) continue;
                if (!isSystem && !includeUser) continue;

                // Only include apps that can actually be opened (have a launcher intent)
                if (pm.getLaunchIntentForPackage(packageInfo.packageName) != null) {
                    ThemeColors theme = getThemeForApp(packageInfo.packageName);
                    if (theme != null) {
                        apps.add(theme);
                    }
                }
            }
        } catch (Exception e) {
            recordError("Getting installed apps list", e);
        }
        return apps;
    }

    public ThemeColors getThemeForApp(String packageName) {
        if (packageName == null || context == null) return null;

        // Legacy hardcoded themes for consistency
        switch (packageName) {
            case "com.snapchat.android":
                return new ThemeColors("s", Color.parseColor("#FFFC00"), "Snapchat", packageName, false);
            case "com.whatsapp":
                return new ThemeColors("w", Color.parseColor("#25D366"), "WhatsApp", packageName, false);
            case "com.instagram.android":
                return new ThemeColors("i", Color.parseColor("#C13584"), "Instagram", packageName, false);
            case "com.facebook.katana":
                return new ThemeColors("f", Color.parseColor("#1877F2"), "Facebook", packageName, false);
        }

        try {
            PackageManager pm = context.getPackageManager();
            ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
            String appName = pm.getApplicationLabel(appInfo).toString();
            Drawable icon = pm.getApplicationIcon(appInfo);
            boolean isSystem = (appInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;

            int extractedColor = extractVibrantColor(icon);
            String firstLetter = appName.length() > 0 ? appName.substring(0, 1).toLowerCase() : "a";

            return new ThemeColors(firstLetter, extractedColor, appName, packageName, isSystem);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        } catch (Exception e) {
            recordError("Getting theme for app: " + packageName, e);
            return null;
        }
    }

    private int extractVibrantColor(Drawable drawable) {
        if (drawable == null) return Color.GRAY;

        try {
            Bitmap bitmap;
            if (drawable instanceof BitmapDrawable) {
                bitmap = ((BitmapDrawable) drawable).getBitmap();
            } else {
                int width = drawable.getIntrinsicWidth() > 0 ? drawable.getIntrinsicWidth() : 100;
                int height = drawable.getIntrinsicHeight() > 0 ? drawable.getIntrinsicHeight() : 100;
                bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                drawable.draw(canvas);
            }

            Palette palette = Palette.from(bitmap).generate();
            return palette.getVibrantColor(palette.getDominantColor(Color.GRAY));
        } catch (Exception e) {
            recordError("Extracting color from app icon", e);
            return Color.GRAY;
        }
    }
}



