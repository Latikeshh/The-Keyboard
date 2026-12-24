package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class UHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("us", (byte) 126);
        words.put("use", (byte) 121);
        words.put("uska", (byte) 116);
        words.put("uski", (byte) 111);
        words.put("usko", (byte) 106);
        words.put("udhar", (byte) 101);
        words.put("uni", (byte) 95);
        words.put("unta", (byte) 90);
        words.put("untis", (byte) 85);
        words.put("upari", (byte) 80);
        words.put("upar", (byte) 75);
        words.put("upatna", (byte) 70);
        words.put("upay", (byte) 65);
        words.put("upayan", (byte) 60);
        }
        return words;
    }
}

