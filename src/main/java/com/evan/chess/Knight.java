package com.evan.chess;

class Knight extends JumpingPiece {
    Knight(boolean white) {
        super(white, 'N', new int[][] {
            {-2, -1}, {-2, 1}, {2, -1}, {2, 1},
            {-1, -2}, {-1, 2}, {1, -2}, {1, 2}
        });
    }
}