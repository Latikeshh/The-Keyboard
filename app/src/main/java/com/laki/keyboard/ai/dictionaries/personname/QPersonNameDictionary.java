package com.laki.keyboard.ai.dictionaries.personname;

import java.util.HashMap;
import java.util.Map;

/**
 * Built-in person names starting with 'Q'.
 */
public class QPersonNameDictionary {

    private static Map<String, Byte> names;

    public static Map<String, Byte> getDictionary() {
        if (names == null) {
            names = new HashMap<>();
            names.put("Quentin", (byte) 85);
            names.put("Quincy", (byte) 80);
            names.put("Quinn", (byte) 95);
            names.put("Quinton", (byte) 80);
            names.put("Quiana", (byte) 70);
            names.put("Queenie", (byte) 65);
            names.put("Qamar", (byte) 84);
            names.put("Qaiser", (byte) 84);
            names.put("Qasim", (byte) 88);
            names.put("Qirat", (byte) 84);
            names.put("Qudsia", (byte) 82);
            names.put("Quaiser", (byte) 82);
            names.put("Qurrat", (byte) 80);
            names.put("Qasira", (byte) 80);
            names.put("Qamra", (byte) 80);
            names.put("Qudrat", (byte) 84);
            names.put("Qaisar", (byte) 82);
        }
        return names;
    }
}

