package com.laki.keyboard.utils;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RectShape;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.helpers.Safe;

import java.text.BreakIterator;
import java.util.List;

public class Method extends BaseLakiComponent {
    private static OverallShared overallShared;

    public Method() {
    }

    public static void init(Context context) {
        overallShared = OverallShared.getInstance(context);
    }

    public static int dpToPx(Context context, float dp) {
        if (context == null) return (int) dp;
        return (int) (dp * Safe.run(() -> context.getResources().getDisplayMetrics().density, 1.0f));
    }

    public static String getTxtClr() {
        return Safe.call(overallShared, s -> s.getString("txtclr", Variables.COLOR_DEFAULT_TEXT), Variables.COLOR_DEFAULT_TEXT);
    }

    public static int textclr() {
        return Safe.run(() -> Color.parseColor(getTxtClr()), Color.WHITE);
    }

    public static String getKeyClr() {
        return Safe.call(overallShared, s -> s.getString("kcolor", Variables.COLOR_DEFAULT_KEY), Variables.COLOR_DEFAULT_KEY);
    }

    public static String getBgClr() {
        return Safe.call(overallShared, s -> s.getString("bgclr", Variables.COLOR_DEFAULT_BG), Variables.COLOR_DEFAULT_BG);
    }

    public static boolean showKeyBorders() {
        return Safe.call(overallShared, s -> s.getBoolean("key_borders", true), true);
    }

    public static void applyRipple(View view, int color) {
        Safe.use(view, v -> {
            TypedValue outValue = new TypedValue();
            v.getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true);
            v.setBackgroundResource(outValue.resourceId);
            v.setClickable(true);
            v.setFocusable(true);
        });
    }

    public static void setTheme(String bg, String key, String text, boolean borders) {
        Safe.use(overallShared, s -> s.edit()
                .putString("bgclr", bg)
                .putString("kcolor", key)
                .putString("txtclr", text)
                .putBoolean("key_borders", borders)
                .apply());
    }

    public static boolean isLandscape(Context context) {
        return Safe.run(() -> context.getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE, false);
    }

    public static int getKbdHeight(Context context) {
        boolean isLandscape = isLandscape(context);
        return Safe.run(() -> {
            String h = overallShared.getString("height", String.valueOf(Variables.KeyboardHeight));
            int val = Integer.parseInt(h);
            return isLandscape ? (int) (val * 0.65f) : val;
        }, isLandscape ? 160 : 250);
    }

    public static int adjustColor(int color, float factor, float pressedFactor) {
        int alpha = Color.alpha(color);
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] *= factor;
        return Color.HSVToColor(alpha, hsv);
    }

    public static boolean isDark(int color) {
        if (Color.alpha(color) < 128) return true;
        double darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255;
        return darkness >= 0.5;
    }

    public static int getContrastColor(int color) {
        return isDark(color) ? Color.WHITE : Color.BLACK;
    }

    public static boolean isColorSimilar(int color1, int color2) {
        if (color1 == color2) return true;

        float[] hsv1 = new float[3];
        float[] hsv2 = new float[3];
        Color.colorToHSV(color1, hsv1);
        Color.colorToHSV(color2, hsv2);

        float hueDiff = Math.abs(hsv1[0] - hsv2[0]);
        if (hueDiff > 180) hueDiff = 360 - hueDiff;

        if (hsv1[1] < 0.12 && hsv2[1] < 0.12) {
            return Math.abs(hsv1[2] - hsv2[2]) < 0.2;
        }

        return hueDiff < 30 && Math.abs(hsv1[1] - hsv2[1]) < 0.3 && Math.abs(hsv1[2] - hsv2[2]) < 0.3;
    }

    public static boolean isAppThemeEnabled() {
        return Safe.call(overallShared, s -> s.getBoolean("app_theme_enabled", false), false);
    }

    public static boolean isCustomHighlightEnabled() {
        return Safe.call(overallShared, s -> s.getBoolean("custom_highlight_enabled", false), false);
    }

    public static boolean isCalculatorEnabled() {
        return Safe.call(overallShared, s -> s.getBoolean("calculator_enabled", false), false);
    }

    public static boolean isAutoCorrectEnabled() {
        return Safe.call(overallShared, s -> s.getBoolean("auto_correct_enabled", false), false);
    }

    public static boolean isGitHubDictionaryEnabled() {
        return Safe.call(overallShared, s -> s.getBoolean("use_github_dictionary", true), true);
    }

    public static boolean isContactPermissionGranted(Context context) {
        return Safe.run(() -> androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CONTACTS)
                == android.content.pm.PackageManager.PERMISSION_GRANTED, false);
    }

    public static boolean isKeyboardEnabled(Context context) {
        if (context == null) return false;
        final String pkgName = context.getPackageName();

        // 1. Official InputMethodManager system API check
        try {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                List<InputMethodInfo> imiList = imm.getEnabledInputMethodList();
                if (imiList != null) {
                    for (InputMethodInfo imi : imiList) {
                        if (imi != null && pkgName.equalsIgnoreCase(imi.getPackageName())) {
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error checking enabled input methods via IMM", e);
        }

        // 2. Fallback via Settings.Secure.ENABLED_INPUT_METHODS
        try {
            String list = android.provider.Settings.Secure.getString(context.getContentResolver(), android.provider.Settings.Secure.ENABLED_INPUT_METHODS);
            if (list != null && (list.contains(pkgName) || list.contains(pkgName + "/"))) {
                return true;
            }
        } catch (Exception e) {
            LakiLogger.e("Error checking ENABLED_INPUT_METHODS from Settings.Secure", e);
        }

        return false;
    }

    public static boolean isKeyboardSelected(Context context) {
        if (context == null) return false;
        final String pkgName = context.getPackageName();

        // 1. Check via Settings.Secure.DEFAULT_INPUT_METHOD
        try {
            String currentId = android.provider.Settings.Secure.getString(context.getContentResolver(), android.provider.Settings.Secure.DEFAULT_INPUT_METHOD);
            if (currentId != null && !currentId.isEmpty()) {
                if (currentId.contains(pkgName) || currentId.contains(pkgName + "/")) {
                    return true;
                }
                ComponentName comp = ComponentName.unflattenFromString(currentId);
                if (comp != null && pkgName.equalsIgnoreCase(comp.getPackageName())) {
                    return true;
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error checking DEFAULT_INPUT_METHOD from Settings.Secure", e);
        }

        // 2. Fallback check via InputMethodManager
        try {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                String currentId = android.provider.Settings.Secure.getString(context.getContentResolver(), android.provider.Settings.Secure.DEFAULT_INPUT_METHOD);
                List<InputMethodInfo> enabledList = imm.getEnabledInputMethodList();
                if (enabledList != null && currentId != null) {
                    for (InputMethodInfo imi : enabledList) {
                        if (imi != null && imi.getId().equals(currentId) && pkgName.equalsIgnoreCase(imi.getPackageName())) {
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error checking current input method via IMM", e);
        }

        return false;
    }

    public static void deleteLastChar(InputConnection ic) {
        Safe.use(ic, connection -> {
            CharSequence selected = connection.getSelectedText(0);
            if (selected != null && selected.length() > 0) {
                connection.commitText("", 1);
            } else {
                CharSequence before = connection.getTextBeforeCursor(30, 0);
                if (before != null && before.length() > 0) {
                    BreakIterator iterator = BreakIterator.getCharacterInstance();
                    iterator.setText(before.toString());
                    int end = before.length();
                    int start = iterator.preceding(end);
                    if (start != BreakIterator.DONE && start < end) {
                        connection.deleteSurroundingText(end - start, 0);
                    } else {
                        connection.deleteSurroundingText(1, 0);
                    }
                }
            }
        });
    }

    public static void applyBackground(View view, String colorStr) {
        Safe.use(view, v -> {
            String color = Safe.str(colorStr);
            if ("liquid_glass".equalsIgnoreCase(color) || "glass".equalsIgnoreCase(color) || "#glass".equalsIgnoreCase(color)) {
                GradientDrawable glassBg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xFF1A2130, 0xFF10141E}
                );
                v.setBackground(glassBg);
                if (v instanceof CardView) {
                    ((CardView) v).setCardBackgroundColor(Color.TRANSPARENT);
                }
                return;
            } else if (color.contains(",")) {
                String[] parts = color.split(",");
                int[] colors = new int[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    int finalI = i;
                    colors[i] = Safe.run(() -> Color.parseColor(parts[finalI].trim()), Color.GRAY);
                }
                ShapeDrawable.ShaderFactory shaderFactory = new ShapeDrawable.ShaderFactory() {
                    @Override
                    public Shader resize(int width, int height) {
                        return new LinearGradient(0, 0, 0, height, colors, null, Shader.TileMode.CLAMP);
                    }
                };
                ShapeDrawable shape = new ShapeDrawable(new RectShape());
                shape.setShaderFactory(shaderFactory);
                if (v instanceof CardView) {
                    ViewGroup vg = (ViewGroup) v;
                    if (vg.getChildCount() > 0) {
                        vg.getChildAt(0).setBackground(shape);
                    } else {
                        v.setBackground(shape);
                    }
                } else {
                    v.setBackground(shape);
                }
            } else {
                int c = Safe.run(() -> {
                    if ("rgb".equalsIgnoreCase(color)) {
                        return Color.DKGRAY; // Fallback color for RGB indicator
                    }
                    return Color.parseColor(color);
                }, Color.TRANSPARENT);

                if (v instanceof CardView) {
                    ((CardView) v).setCardBackgroundColor(c);
                    ViewGroup vg = (ViewGroup) v;
                    if (vg.getChildCount() > 0) vg.getChildAt(0).setBackground(null);
                } else {
                    v.setBackgroundColor(c);
                }
            }
        });
    }

    public static void applyRoundedBg(View view, int color, int radiusDp) {
        Safe.use(view, v -> {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(color);
            gd.setCornerRadius(dpToPx(v.getContext(), (float) radiusDp));
            v.setBackground(gd);
        });
    }

    public static android.graphics.drawable.Drawable getRoundedDrawable(Context context, int radiusDp, int color) {
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dpToPx(context, (float) radiusDp));
        return gd;
    }

    public static void styleSwitch(SwitchCompat s) {
        Safe.use(s, sw -> {
            int thumbColorOn = Variables.COLOR_ACCENT;
            int thumbColorOff = 0xFFBBBBBB;
            int trackColorOff = 0x33FFFFFF;

            sw.setThumbTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{thumbColorOn, thumbColorOff}
            ));
            sw.setTrackTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{thumbColorOn & 0x4DFFFFFF | (thumbColorOn & 0x00FFFFFF), trackColorOff}
            ));
        });
    }

    public static void copyToClipboard(Context context, String text) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("LakiKeyboard", text);
        if (clipboard != null) clipboard.setPrimaryClip(clip);
    }
}
