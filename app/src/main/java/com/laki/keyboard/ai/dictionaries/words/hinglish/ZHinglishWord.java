package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class ZHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("zara", (byte) 126);
        words.put("zindagi", (byte) 121);
        words.put("zaroor", (byte) 116);
        words.put("zada", (byte) 110); // zyada - more
        words.put("zhal", (byte) 105); // Marathi: happened
        words.put("zhala", (byte) 100); // Marathi: happened
        words.put("zor", (byte) 95);
        words.put("zalim", (byte) 91);
        words.put("zona", (byte) 85);
        words.put("zonal", (byte) 80);
        }
        return words;
    }
}

