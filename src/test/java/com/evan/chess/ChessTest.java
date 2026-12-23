package com.evan.chess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests the chess rules on their own, without Spring or the database.
class ChessTest {
    static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    @Test
    void foolsMateIsCheckmate() {
        Chess game = new Chess(START);
        game.move("f2", "f3");
        game.move("e7", "e5");
        game.move("g2", "g4");
        assertFalse(game.isCheckmate());
        game.move("d8", "h4");
        assertTrue(game.inCheck());
        assertTrue(game.isCheckmate());
    }

    @Test
    void moveThatLeavesTheKingInCheckIsRejected() {
        Chess game = new Chess("4r2k/8/8/8/8/8/4R3/4K3 w - - 0 1");
        assertThrows(IllegalArgumentException.class, () -> game.move("e2", "d2"));
        game.move("e2", "e8");
        assertEquals("4R2k/8/8/8/8/8/8/4K3 b", game.toFEN());
    }

    @Test
    void pawnBecomesAQueen() {
        Chess game = new Chess("7k/P7/8/8/8/8/8/K7 w - - 0 1");
        game.move("a7", "a8");
        assertEquals("Q6k/8/8/8/8/8/8/K7 b", game.toFEN());
    }

    @Test
    void invalidFenIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Chess("8/8/8 w"));
    }

    @Test
    void skipJumpsTwoSquares() {
        Chess game = new Chess("4k3/8/2p5/8/2S1p3/8/8/4K3 w - - 0 1");
        game.move("c4", "c6");
        assertEquals("4k3/8/2S5/8/4p3/8/8/4K3 b", game.toFEN());
    }

    @Test
    void eachGameHasItsOwnMoveLog() {
        Chess first = new Chess(START);
        Chess second = new Chess(START);
        first.move("e2", "e4");
        assertEquals("e2 e4\n", first.moveLog);
        assertEquals("", second.moveLog);
    }
}
