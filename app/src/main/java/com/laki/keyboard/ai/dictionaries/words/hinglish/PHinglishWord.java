package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class PHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("par", (byte) 126);
        words.put("pe", (byte) 121);
        words.put("pehle", (byte) 115);
        words.put("paisa", (byte) 110);
        words.put("pura", (byte) 106);
        words.put("pal", (byte) 100);
        words.put("palak", (byte) 96);
        words.put("palka", (byte) 90);
        words.put("pani", (byte) 86);
        words.put("para", (byte) 80);
        words.put("parka", (byte) 75);
        words.put("parkri", (byte) 70);
        words.put("parna", (byte) 65);
        words.put("part", (byte) 60);
        words.put("pata", (byte) 56);
        words.put("palyachi", (byte) 3);
        words.put("paghun", (byte) 3);
        words.put("pudhun", (byte) 3);
        words.put("porgi", (byte) 3);
        words.put("pori", (byte) 3);
        words.put("pora", (byte) 9);
        words.put("padun", (byte) 3);
        words.put("piych", (byte) 6);
        }
        return words;
    }
}

