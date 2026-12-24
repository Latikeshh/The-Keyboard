package com.laki.keyboard.games.wordboard;

public class WordBoardCell {
    public char letter;
    public int row;
    public int col;
    public boolean isSelected = false;
    public boolean isFound = false;
    public int foundColor = 0; // Color of the word if it's found

    public WordBoardCell(int row, int col, char letter) {
        this.row = row;
        this.col = col;
        this.letter = letter;
    }
}

