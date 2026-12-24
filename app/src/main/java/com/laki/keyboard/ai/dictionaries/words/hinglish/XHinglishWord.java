package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class XHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
            // X is almost never used for native Hindi/Marathi words
            // Usually English imports like Xmas, X-ray
        }
        return words;
    }
}

