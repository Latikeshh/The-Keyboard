package com.laki.keyboard.games.wordboard;

import java.util.List;

/**
 * Model class representing the state of a WordBoard game for persistence.
 */
public class WordBoardState {
    public WordBoardCell[][] grid;
    public List<String> words;
    public List<String> foundWords;
    public long seconds;
    public int score;
    public String difficulty;
}
