package com.laki.keyboard.ai.dictionaries.words.hinglish;

import java.util.HashMap;
import java.util.Map;

public class FHinglishWord {
    private static Map<String, Byte> words;
    public static Map<String, Byte> getDictionary() {
        if (words == null) {
            words = new HashMap<>();
        words.put("fir", (byte) 126);
        words.put("fayda", (byte) 120);
        words.put("fakt", (byte) 115); // Marathi: only
        words.put("faltu", (byte) 111);
        words.put("fukat", (byte) 105); // Marathi: free
        words.put("faisla", (byte) 100);
        words.put("fan", (byte) 95);
        words.put("fanda", (byte) 90);
        words.put("farjand", (byte) 85);
        words.put("fasad", (byte) 80);
        words.put("fal", (byte) 125); // fruit/result
        words.put("fala", (byte) 124); // result (variant)
        words.put("falak", (byte) 123); // sky/firmament
        words.put("falakna", (byte) 122); // to struggle
        words.put("falakti", (byte) 121); // struggling
        words.put("falana", (byte) 120); // so and so/that person
        words.put("falata", (byte) 119); // fluttering/waving
        words.put("falati", (byte) 118); // waving
        words.put("falatu", (byte) 117); // meaningless (variant of faltu)
        words.put("faldya", (byte) 116); // spoiled/expired (Marathi)
        words.put("falika", (byte) 115); // small fruit
        words.put("falir", (byte) 114); // fruit-bearing
        words.put("falodam", (byte) 113); // result-bearing
        words.put("faloda", (byte) 112); // dessert/result (Marathi)
        words.put("falodya", (byte) 111); // fruit pudding (Marathi)
        words.put("falsat", (byte) 110); // ripeness
        words.put("falushi", (byte) 109); // sweet preparation
        words.put("falvanta", (byte) 108); // fruitful
        words.put("falyad", (byte) 107); // result-giver
        words.put("faraza", (byte) 106); // duty/obligation (Islamic/Hindi)
        words.put("fard", (byte) 105); // duty/single
        words.put("farda", (byte) 104); // tomorrow (archaic Hindi)
        words.put("fardan", (byte) 103); // single/individual
        words.put("fardardar", (byte) 102); // individual by individual
        words.put("fardaripur", (byte) 101); // place knowledge
        words.put("fardariya", (byte) 100); // individual (variant)
        words.put("fardi", (byte) 99); // individual/personal
        words.put("fardiat", (byte) 98); // individuality
        words.put("fardil", (byte) 97); // unique/special
        words.put("fardiya", (byte) 96); // personal/individual
        words.put("fardiyan", (byte) 95); // individuals
        words.put("farengi", (byte) 94); // foreigner (variant)
        words.put("farenza", (byte) 93); // forgetting
        words.put("farha", (byte) 92); // happiness (Marathi/Hindi)
        words.put("farhad", (byte) 91); // legendary lover (name/concept)
        words.put("farkal", (byte) 73); // distinction/difference
        words.put("farkali", (byte) 72); // different/varied
        words.put("farkana", (byte) 71); // to distinguish
        words.put("farkat", (byte) 70); // difference
        words.put("farkati", (byte) 69); // differential
        words.put("farkha", (byte) 68); // chick/young bird
        words.put("farkhandi", (byte) 67); // chicken-like
        words.put("farkhat", (byte) 66); // happiness/joy (variant)
        words.put("farkhi", (byte) 65); // young/fresh
        words.put("farkuri", (byte) 64); // difference (Marathi variant)
        words.put("farak", (byte) 3);
        }
        return words;
    }
}

