package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class SHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("sab", (byte) 126);
        words.put("saath", (byte) 121);
        words.put("se", (byte) 116);
        words.put("sahi", (byte) 111);
        words.put("samajh", (byte) 105);
        words.put("samay", (byte) 101);
        words.put("sathi", (byte) 95);
        words.put("sang", (byte) 91);
        words.put("sara", (byte) 85);
        words.put("sari", (byte) 81);
        words.put("sat", (byte) 75);
        words.put("sata", (byte) 70);
        words.put("sath", (byte) 66);
        words.put("satu", (byte) 60);
        words.put("sauna", (byte) 55);
        words.put("shabdavar", (byte) 3);
        }
        return words;
    }
}

