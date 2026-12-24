package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class LHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("le", (byte) 126);
        words.put("lo", (byte) 120);
        words.put("lekin", (byte) 116);
        words.put("lagta", (byte) 111);
        words.put("ladka", (byte) 105);
        words.put("ladki", (byte) 100);
        words.put("laga", (byte) 96);
        words.put("lag", (byte) 90);
        words.put("lena", (byte) 86);
        words.put("lage", (byte) 80);
        words.put("langa", (byte) 75);
        words.put("lank", (byte) 70);
        words.put("lapak", (byte) 65);
        words.put("lata", (byte) 60);
        words.put("lath", (byte) 55);
        words.put("lagtil", (byte) 3);
        words.put("lega", (byte) 6);
        words.put("legi", (byte) 6);
        words.put("lvkr", (byte) 6);
        }
        return words;
    }
}

