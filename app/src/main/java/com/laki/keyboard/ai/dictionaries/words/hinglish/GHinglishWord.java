package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class GHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("gaya", (byte) 126);
        words.put("gayi", (byte) 121);
        words.put("ghar", (byte) 116);
        words.put("galti", (byte) 110);
        words.put("gaana", (byte) 106);
        words.put("galat", (byte) 101);
        words.put("gaja", (byte) 95);
        words.put("gazal", (byte) 90);
        words.put("gana", (byte) 85);
        words.put("garav", (byte) 80);
        words.put("garm", (byte) 75);
        words.put("garib", (byte) 70);
        words.put("garj", (byte) 65);
        words.put("garina", (byte) 60);
        words.put("garwand", (byte) 55);
        words.put("gavala", (byte) 3);
        words.put("ghart", (byte) 3);
        }
        return words;
    }
}

