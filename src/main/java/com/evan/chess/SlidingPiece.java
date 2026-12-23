package com.evan.chess;

import java.util.ArrayList;

abstract class SlidingPiece extends Piece {
    int[][] directions; 

    SlidingPiece(boolean white, char letter, int[][] directions) {
        super(white, letter);
        this.directions = directions;
    }

    ArrayList<int[]> targets(Piece[][] board, int row, int col) {
        ArrayList<int[]> targets = new ArrayList<>();
        for (int[] direction : directions) {
            int r = row + direction[0];
            int c = col + direction[1];
            while (canLandOn(board, r, c)) {
                targets.add(new int[] { r, c });
                if (board[r][c] != null) {
                    break;  
                }
                r += direction[0];
                c += direction[1];
            }
        }
        return targets;
    }
}