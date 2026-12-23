package com.evan.chess;

import java.util.ArrayList;

class Pawn extends Piece {
    Pawn(boolean white) {
        super(white, 'P');
    }

    ArrayList<int[]> targets(Piece[][] board, int row, int col) {
        ArrayList<int[]> targets = new ArrayList<>();

        int forward;
        int startRow;
        if (white) {
            forward = -1;
            startRow = 6;
        } else {
            forward = 1;
            startRow = 1;
        }

        int oneAhead = row + forward;
        if (oneAhead >= 0 && oneAhead <= 7 && board[oneAhead][col] == null) {
            targets.add(new int[] { oneAhead, col });
            int twoAhead = row + 2 * forward;
            if (row == startRow && board[twoAhead][col] == null) {
                targets.add(new int[] { twoAhead, col });
            }
        }

        for (int side = -1; side <= 1; side += 2) {
            int c = col + side;
            if (canLandOn(board, oneAhead, c) && board[oneAhead][c] != null) {
                targets.add(new int[] { oneAhead, c });
            }
        }
        return targets;
    }
}