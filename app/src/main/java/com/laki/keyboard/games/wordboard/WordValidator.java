package com.laki.keyboard.games.wordboard;

import java.util.List;

public class WordValidator {
    public static boolean isValid(String word, List<String> wordList) {
        if (word == null || word.isEmpty()) return false;
        for (String w : wordList) {
            if (w.equalsIgnoreCase(word)) {
                return true;
            }
        }
        return false;
    }
}

