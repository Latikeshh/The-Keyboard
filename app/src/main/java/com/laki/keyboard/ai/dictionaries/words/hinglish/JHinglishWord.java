package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class JHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("jo", (byte) 126);
        words.put("ji", (byte) 120);
        words.put("jao", (byte) 116);
        words.put("jaise", (byte) 111);
        words.put("jaisa", (byte) 106);
        words.put("jana", (byte) 101);
        words.put("jevha", (byte) 96); // Marathi: when
        words.put("jithe", (byte) 90); // Marathi: where
        words.put("jab", (byte) 86);
        words.put("jadh", (byte) 80);
        words.put("jagah", (byte) 75);
        words.put("jag", (byte) 70);
        words.put("jahaan", (byte) 65);
        words.put("jar", (byte) 60);
        }
        return words;
    }
}

