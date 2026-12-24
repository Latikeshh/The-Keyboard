package com.laki.keyboard.ai.dictionaries;

import java.util.Map;

public class DictionaryStats {

    public static long getTotalWordsCount() {
        long totalWordsCount = 0;

        for (char c = 'A'; c <= 'Z'; c++) {
            try {
                Map<String, Byte> dict = DictionaryCall.getDictionaryByLetter(c);
                if (dict != null) {
                    totalWordsCount += dict.size();
                }
            } catch (Exception ignored) {}
        }
        return totalWordsCount;
    }
}

