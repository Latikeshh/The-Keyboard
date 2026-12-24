package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class NHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("nahi", (byte) 126);
        words.put("na", (byte) 121);
        words.put("ne", (byte) 116);
        words.put("niche", (byte) 111);
        words.put("naya", (byte) 106);
        words.put("nahin", (byte) 101);
        words.put("nach", (byte) 95);
        words.put("nagan", (byte) 90);
        words.put("naha", (byte) 85);
        words.put("nahane", (byte) 80);
        words.put("najar", (byte) 75);
        words.put("nakli", (byte) 71);
        words.put("nam", (byte) 65);
        words.put("nami", (byte) 60);
        words.put("nashk", (byte) 3);
        words.put("nahich", (byte) 3);
        }
        return words;
    }
}

