package com.evan.chess;

import java.util.List;

// What the browser gets back about a game. Spring turns it into JSON.
record GameView(int id, String fen, boolean inCheck, boolean checkmate, List<String> moves) {
}
