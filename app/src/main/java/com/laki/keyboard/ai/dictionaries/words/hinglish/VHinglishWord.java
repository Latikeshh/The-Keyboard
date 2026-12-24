package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class VHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("vo", (byte) 126);
        words.put("vaha", (byte) 121);
        words.put("vaisa", (byte) 115);
        words.put("vaise", (byte) 111);
        words.put("vichar", (byte) 106);
        words.put("vai", (byte) 100);
        words.put("vaipak", (byte) 95);
        words.put("vaisya", (byte) 90);
        words.put("val", (byte) 85);
        words.put("vala", (byte) 81);
        words.put("valaya", (byte) 75);
        words.put("valhai", (byte) 70);
        words.put("valsa", (byte) 65);
        words.put("vani", (byte) 60);
        words.put("vagta", (byte) 3);
        words.put("vagto", (byte) 3);
        words.put("visrnar", (byte) 3);
        }
        return words;
    }
}

