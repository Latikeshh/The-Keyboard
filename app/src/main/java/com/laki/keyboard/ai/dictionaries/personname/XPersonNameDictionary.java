package com.laki.keyboard.ai.dictionaries.personname;

import java.util.HashMap;
import java.util.Map;

/**
 * Built-in person names starting with 'X'.
 */
public class XPersonNameDictionary {

    private static Map<String, Byte> names;

    public static Map<String, Byte> getDictionary() {
        if (names == null) {
            names = new HashMap<>();
            names.put("Xander", (byte) 95);
            names.put("Xandra", (byte) 75);
            names.put("Xavier", (byte) 100);
            names.put("Xavi", (byte) 85);
            names.put("Xena", (byte) 80);
            names.put("Xenia", (byte) 75);
            names.put("Xerxes", (byte) 70);
            names.put("Xiomara", (byte) 85);
            names.put("Xylia", (byte) 70);
            names.put("Xaveria", (byte) 80);
            names.put("Xaviera", (byte) 82);
            names.put("Xaviour", (byte) 86);
            names.put("Xerina", (byte) 78);
            names.put("Xevier", (byte) 80);
            names.put("Xiti", (byte) 78);
            names.put("Xitija", (byte) 80);
            names.put("Xarika", (byte) 78);
            names.put("Xanish", (byte) 80);
        }
        return names;
    }
}

