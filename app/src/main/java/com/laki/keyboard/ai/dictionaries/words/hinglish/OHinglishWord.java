package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class OHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("oye", (byte) 110);
        words.put("or", (byte) 101); // Common typo/short for 'aur'
        words.put("o", (byte) 90);            words.put("oar", (byte) 110);
        words.put("oarya", (byte) 95);
        words.put("oat", (byte) 100);
        words.put("oater", (byte) 105);
        words.put("oathari", (byte) 90);
        words.put("oati", (byte) 110);
        words.put("oberoi", (byte) 85);
        words.put("obi", (byte) 100);
        words.put("obia", (byte) 95);
        words.put("obiaye", (byte) 105);
        words.put("oca", (byte) 90);
        words.put("ochai", (byte) 110);
        words.put("ochal", (byte) 100);        }
        return words;
    }
}

