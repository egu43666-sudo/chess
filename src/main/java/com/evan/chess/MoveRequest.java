package com.evan.chess;

// A move sent by the browser, like {"from": "e2", "to": "e4"}.
record MoveRequest(String from, String to) {
}
