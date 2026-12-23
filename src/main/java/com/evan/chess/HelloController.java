package com.evan.chess;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Answers web requests. Spring creates this object when the app starts.
@RestController
class HelloController {

    // Runs when someone visits /hello. The returned text is sent to the browser.
    @GetMapping("/hello")
    String hello() {
        Chess game = new Chess("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        return "Chess server is running. A new game starts at: " + game.toFEN();
    }
}
