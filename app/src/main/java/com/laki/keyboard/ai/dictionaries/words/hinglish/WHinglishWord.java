package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class WHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("wah", (byte) 126);
        words.put("waisa", (byte) 120);
        words.put("waise", (byte) 115);
        words.put("waha", (byte) 110);
        words.put("waq", (byte) 105);
        words.put("war", (byte) 100);
        words.put("wara", (byte) 95);
        words.put("wari", (byte) 90);
        words.put("warna", (byte) 85);
        words.put("was", (byte) 80);
        words.put("wasa", (byte) 75);
        }
        return words;
    }
}

