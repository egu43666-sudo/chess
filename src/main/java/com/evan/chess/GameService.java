package com.evan.chess;

import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

// Keeps track of every game by saving it in the database.
@Service
class GameService {
    static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private final GameRepository games;

    // Spring passes in the GameRepository it created.
    GameService(GameRepository games) {
        this.games = games;
    }

    // Starts a game and returns its id.
    int create() {
        GameRow row = games.save(new GameRow(null, new Chess(START)));
        return row.id;
    }

    // Loads the game with this id.
    Chess find(int id) {
        GameRow row = games.findById(id)
                .orElseThrow(() -> new NoSuchElementException("there is no game " + id));
        return row.toGame();
    }

    // Plays a move in a game and saves the result. "synchronized" means one
    // move at a time, so two requests can't change a game at the same moment.
    synchronized void move(int id, String from, String to) {
        Chess game = find(id);
        game.move(from, to);
        games.save(new GameRow(id, game));
    }
}
