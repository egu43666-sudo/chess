package com.evan.chess;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// One row of the games table. Each field is a column.
@Entity
@Table(name = "games")
class GameRow {
    // Postgres picks the id when a new row is saved.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    String fen;

    // "text" has no length limit, so a long game still fits.
    @Column(columnDefinition = "text")
    String moveLog;

    // JPA uses this one when it loads a row.
    protected GameRow() {
    }

    GameRow(Integer id, Chess game) {
        this.id = id;
        this.fen = game.toFEN();
        this.moveLog = game.moveLog;
    }

    // Rebuilds the game this row describes.
    Chess toGame() {
        Chess game = new Chess(fen);
        game.moveLog = moveLog;
        return game;
    }
}
