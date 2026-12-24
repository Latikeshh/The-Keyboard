package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class MHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("main", (byte) 126);
        words.put("mujhe", (byte) 121);
        words.put("mera", (byte) 116);
        words.put("mere", (byte) 111);
        words.put("meri", (byte) 106);
        words.put("mat", (byte) 101);
        words.put("magar", (byte) 95);
        words.put("maa", (byte) 91);
        words.put("miyan", (byte) 85);
        words.put("milo", (byte) 81);
        words.put("milna", (byte) 76);
        words.put("mina", (byte) 70);
        words.put("mina", (byte) 65);
        words.put("mandir", (byte) 61);
        words.put("mauka", (byte) 55);
        words.put("milega", (byte) 6);
        words.put("manghtoy", (byte) 3);
        }
        return words;
    }
}

