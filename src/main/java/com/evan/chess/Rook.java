package com.evan.chess;

class Rook extends SlidingPiece {
    Rook(boolean white) {
        super(white, 'R', new int[][] { {-1, 0}, {1, 0}, {0, -1}, {0, 1} });
    }
}