package com.laki.keyboard.utils;

import android.content.res.Resources;
import java.util.HashMap;
import java.util.Map;

public class Variables {
    public static final int AppIcons = 48;
    public static final int KeyboardIcons = 30;
    public static final int KeyboardHeight = 266;
    public static final float density = Resources.getSystem().getDisplayMetrics().density;
    public static final int topHeight = (int) (48 * density);
    // Brand Colors
    public static final int COLOR_ACCENT = 0xFF4285F4;
    public static final int COLOR_DIALOG_BG = 0xFF1C1C1E;
    public static final String COLOR_DEFAULT_BG = "#1A1A1B";
    public static final String COLOR_DEFAULT_KEY = "#2D2D2E";
    public static final String COLOR_DEFAULT_TEXT = "#FFFFFF";
    public static final String COLOR_LIQUID_GLASS_KEY = "liquid_glass";


    public static final String[] HOUR_LABELS = {
            "12am", "1am", "2am", "3am", "4am", "5am", "6am", "7am", "8am", "9am", "10am", "11a",
            "12pm", "1pm", "2pm", "3pm", "4pm", "5pm", "6pm", "7pm", "8pm", "9pm", "10pm", "11pm"
    };

    public static final String[] keyIds = {
        "key_1", "key_2", "key_3", "key_4", "key_5", "key_6", "key_7", "key_8", "key_9", "key_0",
        "key_q", "key_w", "key_e", "key_r", "key_t", "key_y", "key_u", "key_i", "key_o", "key_p",
        "key_a", "key_s", "key_d", "key_f", "key_g", "h_key", "key_j", "key_k", "key_l",
        "key_z", "key_x", "key_c", "key_v", "key_b", "key_n", "key_m","key_comma", "key_dot"
    };
    public static final String[] letters = {
        "1", "2", "3", "4", "5", "6", "7", "8", "9", "0",
        "q", "w", "e", "r", "t", "y", "u", "i", "o", "p",
        "a", "s", "d", "f", "g", "h", "j", "k", "l",
        "z", "x", "c", "v", "b", "n", "m", ",", "."
    };
    public static final String[] symbols = {
        "1", "2", "3", "4", "5", "6", "7", "8", "9", "0",
        "@", "#", "$", "_", "&", "-", "+", "(", ")", "/",
        "%", "^", "[", "]", "|", "{", "}", "~", "=",
        "*", "\"", "'", ":", ";", "!", "?", ",", "."
    };
    public static final String[] shiftSymbols = {
        "`", "\\", "©", "™", "¢", "£", "¤", "§", "°", "•",
        "÷", "×", "¶", "¿", "¡", "¬", "±", "∞", "µ", "†",
        "‡", "¦", "^", "≠", "≈", "<", ">", "∑", "√", "π",
        "₹", "¢", "«", "»", "⊕", "®", ",", "."
    };

    public static final Map<String, String[]> variants = new HashMap<>();

    static {
        variants.put("1", new String[]{"¹"});
        variants.put("2", new String[]{"²"});
        variants.put("3", new String[]{"³"});
        variants.put("4", new String[]{"⁴"});
        variants.put("5", new String[]{"⁵"});
        variants.put("6", new String[]{"⁶"});
        variants.put("7", new String[]{"⁷"});
        variants.put("8", new String[]{"⁸"});
        variants.put("9", new String[]{"⁹"});
        variants.put("0", new String[]{"⁰"});
        
        variants.put("q", new String[]{"1"});
        variants.put("w", new String[]{"2"});
        variants.put("e", new String[]{"3", "é", "è", "ê", "ë", "ē", "ė", "ę"});
        variants.put("r", new String[]{"4"});
        variants.put("t", new String[]{"5"});
        variants.put("y", new String[]{"6"});
        variants.put("u", new String[]{"7", "û", "ü", "ù", "ú", "ū"});
        variants.put("i", new String[]{"8", "î", "ï", "í", "ī", "ì"});
        variants.put("o", new String[]{"9", "ô", "ö", "ò", "ó", "œ", "ø", "ō", "õ"});
        variants.put("p", new String[]{"0"});
        
        variants.put("a", new String[]{"@", "á", "à", "â", "ä", "ã", "å", "ā", "ă", "ą", "æ"});
        variants.put("s", new String[]{"#", "ß", "ś", "š"});
        variants.put("d", new String[]{"$"});
        variants.put("f", new String[]{"_"});
        variants.put("g", new String[]{"&"});
        variants.put("h", new String[]{"-"});
        variants.put("j", new String[]{"+"});
        variants.put("k", new String[]{"("});
        variants.put("l", new String[]{")"});
        
        variants.put("z", new String[]{"*"});
        variants.put("x", new String[]{"\""});
        variants.put("c", new String[]{"'", "ç", "ć", "č"});
        variants.put("v", new String[]{":"});
        variants.put("b", new String[]{";"});
        variants.put("n", new String[]{"!", "ñ", "ń"});
        variants.put("m", new String[]{"?"});
    }
}

