package com.evan.chess;

class King extends JumpingPiece {
    King(boolean white) {
        super(white, 'K', new int[][] {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
        });
    }
}