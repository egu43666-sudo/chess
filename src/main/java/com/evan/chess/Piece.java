package com.evan.chess;

import java.util.ArrayList;

abstract class Piece {
    boolean white;
    char letter;

    Piece(boolean white, char letter) {
        this.white = white;
        this.letter = letter;
    }

    abstract ArrayList<int[]> targets(Piece[][] board, int row, int col);

    boolean canLandOn(Piece[][] board, int row, int col) {
        if (row < 0 || row > 7 || col < 0 || col > 7) {
            return false;
        }
        return board[row][col] == null || board[row][col].white != white;
    }
}