package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class KHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("ka", (byte) 126);
        words.put("ki", (byte) 125);
        words.put("ke", (byte) 124);
        words.put("kya", (byte) 121);
        words.put("kar", (byte) 116);
        words.put("kaisa", (byte) 111);
        words.put("kaun", (byte) 106);
        words.put("kab", (byte) 101);
        words.put("kyun", (byte) 95);
        words.put("karta", (byte) 91);
        words.put("karti", (byte) 86);
        words.put("kas", (byte) 80);
        words.put("kana", (byte) 75);
        words.put("kamaal", (byte) 71);
        words.put("kanun", (byte) 65);
        words.put("kashyat", (byte) 6);
        words.put("konashish", (byte) 3);
        }
        return words;
    }
}

