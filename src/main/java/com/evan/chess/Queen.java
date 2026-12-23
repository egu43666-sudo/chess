package com.evan.chess;

class Queen extends SlidingPiece {
    Queen(boolean white) {
        super(white, 'Q', new int[][] {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
        });
    }
}