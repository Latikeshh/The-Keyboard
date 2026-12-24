package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class YHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("yeh", (byte) 125);
        words.put("ya", (byte) 121);
        words.put("yaha", (byte) 115);
        words.put("yaar", (byte) 111);
        words.put("yahi", (byte) 105);
        words.put("yatra", (byte) 101); // journey
        words.put("yajaman", (byte) 95);
        words.put("yajamani", (byte) 90);
        words.put("yagyaval", (byte) 85);
        words.put("yag", (byte) 80);
        words.put("yan", (byte) 75);
        words.put("yana", (byte) 70);
        words.put("yantra", (byte) 65);
        words.put("yanty", (byte) 60);
        words.put("yech", (byte) 6);
        words.put("yechat", (byte) 9);
        }
        return words;
    }
}

