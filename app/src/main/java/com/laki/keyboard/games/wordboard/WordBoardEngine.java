package com.laki.keyboard.games.wordboard;

import com.laki.keyboard.ai.dictionaries.words.english.AWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.BWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.CWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.DWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.EWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.FWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.GWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.HWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.IWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.JWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.KWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.LWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.MWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.NWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.OWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.PWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.QWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.RWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.SWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.TWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.UWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.VWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.WWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.XWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.YWordDictionary;
import com.laki.keyboard.ai.dictionaries.words.english.ZWordDictionary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class WordBoardEngine {
    private final int rows;
    private final int cols;
    private WordBoardCell[][] grid;
    private final List<String> wordList = new ArrayList<>(); // Words actually on the board
    private final List<String> foundWords = new ArrayList<>();
    private final Random random = new Random();

    // Cache dictionaries to prevent reloading delay
    private static final Map<Character, List<String>> dictCache = new HashMap<>();

    public WordBoardEngine(int rows, int cols, List<String> wordsToTry) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new WordBoardCell[rows][cols];
        if (wordsToTry != null) {
            generateBoard(wordsToTry);
        }
    }

    private void generateBoard(List<String> wordsToTry) {
        // Initialize with spaces
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new WordBoardCell(r, c, ' ');
            }
        }

        // Place words and only keep those that fit
        for (String word : wordsToTry) {
            if (placeWord(word.toUpperCase())) {
                wordList.add(word.toUpperCase());
            }
        }

        // Fill remaining with random letters
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c].letter == ' ') {
                    grid[r][c].letter = (char) ('A' + random.nextInt(26));
                }
            }
        }
    }

    private boolean placeWord(String word) {
        int attempts = 0;
        while (attempts < 500) { // Increased attempts for better fill
            int row = random.nextInt(rows);
            int col = random.nextInt(cols);
            
            int dRow = 0;
            int dCol = 0;
            
            if (random.nextBoolean()) {
                dCol = random.nextBoolean() ? 1 : -1;
                dRow = 0;
            } else {
                dRow = random.nextBoolean() ? 1 : -1;
                dCol = 0;
            }

            if (canPlace(word, row, col, dRow, dCol)) {
                for (int i = 0; i < word.length(); i++) {
                    grid[row + i * dRow][col + i * dCol].letter = word.charAt(i);
                }
                return true;
            }
            attempts++;
        }
        return false;
    }

    private boolean canPlace(String word, int row, int col, int dRow, int dCol) {
        if (row + (word.length() - 1) * dRow < 0 || row + (word.length() - 1) * dRow >= rows) return false;
        if (col + (word.length() - 1) * dCol < 0 || col + (word.length() - 1) * dCol >= cols) return false;

        for (int i = 0; i < word.length(); i++) {
            char existing = grid[row + i * dRow][col + i * dCol].letter;
            if (existing != ' ' && existing != word.charAt(i)) return false;
        }
        return true;
    }

    public WordBoardCell[][] getGrid() {
        return grid;
    }

    public void setGrid(WordBoardCell[][] grid) {
        this.grid = grid;
    }

    public void setWordList(List<String> words) {
        this.wordList.clear();
        this.wordList.addAll(words);
    }

    public void setFoundWords(List<String> foundWords) {
        this.foundWords.clear();
        this.foundWords.addAll(foundWords);
    }

    public boolean isWordValid(String word) {
        for (String w : wordList) {
            if (w.equalsIgnoreCase(word) && !foundWords.contains(w.toUpperCase())) {
                foundWords.add(w.toUpperCase());
                return true;
            }
        }
        return false;
    }

    public boolean isGameOver() {
        return !wordList.isEmpty() && foundWords.size() == wordList.size();
    }

    public List<String> getWordList() {
        return wordList;
    }

    public List<String> getFoundWords() {
        return foundWords;
    }

    public static List<String> getRandomWords(int count) {
        List<String> selectedWords = new ArrayList<>();
        List<Character> allLetters = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) allLetters.add(c);
        Collections.shuffle(allLetters);

        // Try to pick one word from each randomly selected dictionary
        for (char letter : allLetters) {
            if (selectedWords.size() >= count) break;
            
            List<String> wordsFromDict = getWordsFromDictionary(letter);
            if (!wordsFromDict.isEmpty()) {
                Collections.shuffle(wordsFromDict);
                for (String w : wordsFromDict) {
                    // Filter: length 3-9, only letters
                    if (w.length() >= 3 && w.length() <= 9 && w.matches("[a-zA-Z]+")) {
                        String cleanWord = w.toUpperCase();
                        if (!selectedWords.contains(cleanWord)) {
                            selectedWords.add(cleanWord);
                            break; // Successfully picked one word from this dictionary
                        }
                    }
                }
            }
        }
        
        // If we still need more words, just pick randomly from any cached dictionaries
        if (selectedWords.size() < count) {
            List<String> allAvailableWords = new ArrayList<>();
            for (List<String> cached : dictCache.values()) {
                allAvailableWords.addAll(cached);
            }
            Collections.shuffle(allAvailableWords);
            for (String w : allAvailableWords) {
                if (selectedWords.size() >= count) break;
                if (w.length() >= 3 && w.length() <= 9 && w.matches("[a-zA-Z]+")) {
                    String cleanWord = w.toUpperCase();
                    if (!selectedWords.contains(cleanWord)) {
                        selectedWords.add(cleanWord);
                    }
                }
            }
        }

        return selectedWords;
    }

    private static List<String> getWordsFromDictionary(char letter) {
        letter = Character.toUpperCase(letter);
        if (dictCache.containsKey(letter)) return dictCache.get(letter);

        Map<String, Byte> dict = null;
        switch (letter) {
            case 'A': dict = AWordDictionary.getDictionary(); break;
            case 'B': dict = BWordDictionary.getDictionary(); break;
            case 'C': dict = CWordDictionary.getDictionary(); break;
            case 'D': dict = DWordDictionary.getDictionary(); break;
            case 'E': dict = EWordDictionary.getDictionary(); break;
            case 'F': dict = FWordDictionary.getDictionary(); break;
            case 'G': dict = GWordDictionary.getDictionary(); break;
            case 'H': dict = HWordDictionary.getDictionary(); break;
            case 'I': dict = IWordDictionary.getDictionary(); break;
            case 'J': dict = JWordDictionary.getDictionary(); break;
            case 'K': dict = KWordDictionary.getDictionary(); break;
            case 'L': dict = LWordDictionary.getDictionary(); break;
            case 'M': dict = MWordDictionary.getDictionary(); break;
            case 'N': dict = NWordDictionary.getDictionary(); break;
            case 'O': dict = OWordDictionary.getDictionary(); break;
            case 'P': dict = PWordDictionary.getDictionary(); break;
            case 'Q': dict = QWordDictionary.getDictionary(); break;
            case 'R': dict = RWordDictionary.getDictionary(); break;
            case 'S': dict = SWordDictionary.getDictionary(); break;
            case 'T': dict = TWordDictionary.getDictionary(); break;
            case 'U': dict = UWordDictionary.getDictionary(); break;
            case 'V': dict = VWordDictionary.getDictionary(); break;
            case 'W': dict = WWordDictionary.getDictionary(); break;
            case 'X': dict = XWordDictionary.getDictionary(); break;
            case 'Y': dict = YWordDictionary.getDictionary(); break;
            case 'Z': dict = ZWordDictionary.getDictionary(); break;
        }

        List<String> words = new ArrayList<>();
        if (dict != null) {
            words.addAll(dict.keySet());
        }
        dictCache.put(letter, words);
        return words;
    }
}

