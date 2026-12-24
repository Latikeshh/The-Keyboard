package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class HHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("hai", (byte) 126);
        words.put("haan", (byte) 121);
        words.put("hum", (byte) 116);
        words.put("ho", (byte) 111);
        words.put("hua", (byte) 106);
        words.put("hota", (byte) 101);
        words.put("hoga", (byte) 96);
        words.put("hasna", (byte) 90);
        words.put("haste", (byte) 85);
        words.put("hath", (byte) 80);
        words.put("har", (byte) 76);
        words.put("hakk", (byte) 70);
        words.put("halka", (byte) 65);
        words.put("hansi", (byte) 60);
        words.put("hara", (byte) 56);
        }
        return words;
    }
}

