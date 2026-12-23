package com.evan.chess;

import java.util.ArrayList;

abstract class JumpingPiece extends Piece {
    int[][] jumps; 

    JumpingPiece(boolean white, char letter, int[][] jumps) {
        super(white, letter);
        this.jumps = jumps;
    }

    ArrayList<int[]> targets(Piece[][] board, int row, int col) {
        ArrayList<int[]> targets = new ArrayList<>();
        for (int[] jump : jumps) {
            int r = row + jump[0];
            int c = col + jump[1];
            if (canLandOn(board, r, c)) {
                targets.add(new int[] { r, c });
            }
        }
        return targets;
    }
}