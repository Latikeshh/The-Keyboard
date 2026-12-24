package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class IHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("is", (byte) 126);
        words.put("iske", (byte) 120);
        words.put("itna", (byte) 115);
        words.put("idhar", (byte) 111);
        words.put("isi", (byte) 105);
        words.put("itka", (byte) 100); // Marathi: this much
        words.put("ithe", (byte) 95); // Marathi: here
        words.put("ini", (byte) 90);
        words.put("isi", (byte) 85);
        words.put("iska", (byte) 3);
        words.put("isne", (byte) 3);
        words.put("isme", (byte) 14);
        }
        return words;
    }
}

