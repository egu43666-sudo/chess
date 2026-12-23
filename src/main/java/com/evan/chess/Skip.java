package com.evan.chess;

class Skip extends JumpingPiece {
    Skip(boolean white) {
        super(white, 'S', new int[][] { {-2, 0}, {2, 0}, {0, -2}, {0, 2} });
    }
}