package com.laki.keyboard.games.wordboard;

import java.util.ArrayList;
import java.util.List;

public class WordSelector {
    private final List<WordBoardCell> selectedCells = new ArrayList<>();
    private OnSelectionListener listener;
    
    // Direction tracking: 0 = none, 1 = horizontal, 2 = vertical
    private int establishedDirection = 0;

    public interface OnSelectionListener {
        void onSelectionChanged(String currentWord);
        void onSelectionFinished(String finalWord, List<WordBoardCell> cells);
    }

    public void setOnSelectionListener(OnSelectionListener listener) {
        this.listener = listener;
    }

    public void addCell(WordBoardCell cell) {
        if (selectedCells.isEmpty()) {
            selectedCells.add(cell);
            cell.isSelected = true;
            establishedDirection = 0;
            notifyChanged();
        } else {
            WordBoardCell last = selectedCells.get(selectedCells.size() - 1);
            
            // Check for undo (moving back to previous cell)
            if (selectedCells.size() > 1 && selectedCells.get(selectedCells.size() - 2) == cell) {
                last.isSelected = false;
                selectedCells.remove(selectedCells.size() - 1);
                if (selectedCells.size() == 1) establishedDirection = 0;
                notifyChanged();
                return;
            }

            if (selectedCells.contains(cell)) return;

            // Check if adjacent and valid direction
            int dRow = cell.row - last.row;
            int dCol = cell.col - last.col;

            // Only allow horizontal (abs(dCol)==1, dRow==0) or vertical (abs(dRow)==1, dCol==0)
            boolean isHorizontalMove = Math.abs(dCol) == 1 && dRow == 0;
            boolean isVerticalMove = Math.abs(dRow) == 1 && dCol == 0;

            if (isHorizontalMove || isVerticalMove) {
                int currentMoveDir = isHorizontalMove ? 1 : 2;

                if (establishedDirection == 0) {
                    // Set direction on first move
                    establishedDirection = currentMoveDir;
                    selectedCells.add(cell);
                    cell.isSelected = true;
                    notifyChanged();
                } else if (establishedDirection == currentMoveDir) {
                    // Continue in the same direction
                    selectedCells.add(cell);
                    cell.isSelected = true;
                    notifyChanged();
                }
            }
        }
    }

    private void notifyChanged() {
        if (listener != null) {
            listener.onSelectionChanged(getSelectedWord());
        }
    }

    public String getSelectedWord() {
        StringBuilder sb = new StringBuilder();
        for (WordBoardCell cell : selectedCells) {
            sb.append(cell.letter);
        }
        return sb.toString();
    }

    public void finishSelection() {
        if (listener != null) {
            listener.onSelectionFinished(getSelectedWord(), new ArrayList<>(selectedCells));
        }
        clearSelection();
    }

    public void clearSelection() {
        for (WordBoardCell cell : selectedCells) {
            cell.isSelected = false;
        }
        selectedCells.clear();
        establishedDirection = 0;
        notifyChanged();
    }

    public List<WordBoardCell> getSelectedCells() {
        return selectedCells;
    }
}

