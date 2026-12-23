package com.evan.chess;

class Bishop extends SlidingPiece {
    Bishop(boolean white) {
        super(white, 'B', new int[][] { {-1, -1}, {-1, 1}, {1, -1}, {1, 1} });
    }
}