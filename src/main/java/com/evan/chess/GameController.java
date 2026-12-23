package com.evan.chess;

import java.util.ArrayList;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Receives requests about games and asks the GameService to do the work.
@RestController
class GameController {
    private final GameService service;

    // Spring passes in the GameService it created.
    GameController(GameService service) {
        this.service = service;
    }

    // POST /games starts a new game.
    @PostMapping("/games")
    GameView create() {
        return view(service.create());
    }

    // GET /games/1 looks up game 1.
    @GetMapping("/games/{id}")
    GameView get(@PathVariable int id) {
        return view(id);
    }

    // POST /games/1/moves plays a move in game 1.
    @PostMapping("/games/{id}/moves")
    GameView move(@PathVariable int id, @RequestBody MoveRequest move) {
        if (move.from() == null || move.to() == null) {
            throw new IllegalArgumentException("a move needs a from and a to");
        }
        service.move(id, move.from(), move.to());
        return view(id);
    }

    // GET /games/1/board.png draws game 1. Adding ?square=e2 marks the moves
    // of the piece on e2.
    @GetMapping(value = "/games/{id}/board.png", produces = MediaType.IMAGE_PNG_VALUE)
    byte[] board(@PathVariable int id, @RequestParam(required = false) String square) {
        Chess game = service.find(id);
        if (square == null) {
            return BoardImage.png(game.draw(new ArrayList<>()));
        }
        return BoardImage.png(game.showMoves(square));
    }

    private GameView view(int id) {
        Chess game = service.find(id);
        return new GameView(id, game.toFEN(), game.inCheck(), game.isCheckmate(),
                game.moveLog.lines().toList());
    }
}
