package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class RHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("raha", (byte) 126);
        words.put("rahe", (byte) 121);
        words.put("rahi", (byte) 115);
        words.put("raat", (byte) 111);
        words.put("rahna", (byte) 105);
        words.put("raj", (byte) 100);
        words.put("raaj", (byte) 95);
        words.put("rang", (byte) 91);
        words.put("rani", (byte) 85);
        words.put("raza", (byte) 80);
        words.put("radi", (byte) 75);
        words.put("rado", (byte) 70);
        words.put("ranga", (byte) 66);
        words.put("ranji", (byte) 60);
        words.put("rao", (byte) 3);
        words.put("ragad", (byte) 3);
        }
        return words;
    }
}

