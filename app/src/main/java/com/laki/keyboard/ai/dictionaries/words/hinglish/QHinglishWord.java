package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class QHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
            // Q is rare in Romanized Hindi/Marathi, often replaced by K
        words.put("qila", (byte) 100);
        words.put("qasam", (byte) 95);
        words.put("qadam", (byte) 90);
        }
        return words;
    }
}

