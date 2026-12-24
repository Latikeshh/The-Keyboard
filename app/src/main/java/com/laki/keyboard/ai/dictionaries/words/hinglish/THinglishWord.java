package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class THinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("theek", (byte) 126);
        words.put("tum", (byte) 121);
        words.put("to", (byte) 116);
        words.put("toh", (byte) 111);
        words.put("tu", (byte) 106);
        words.put("tumhara", (byte) 100);
        words.put("tera", (byte) 96);
        words.put("teri", (byte) 91);
        words.put("thoda", (byte) 86);
        words.put("tez", (byte) 81);
        words.put("take", (byte) 75);
        words.put("tak", (byte) 71);
        words.put("tambu", (byte) 65);
        words.put("tana", (byte) 60);
        words.put("tar", (byte) 55);
        words.put("tha", (byte) 3);
        }
        return words;
    }
}

