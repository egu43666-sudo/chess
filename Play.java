package com.evan.chess;
import java.util.ArrayList;
import java.util.Scanner;

// Plays a game from the starting position, one move per line like "e2 e4",
// saving a picture of the board to play.png after each move.
class Play {
    public static void main(String[] args) {
        Chess game = new Chess("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        Scanner input = new Scanner(System.in);

        while (input.hasNextLine()) {
            String[] squares = input.nextLine().trim().split(" +");
            if (squares.length != 2) {
                System.out.println("type a move like: e2 e4");
                continue;
            }

            try {
                game.move(squares[0], squares[1]);
            } catch (IllegalArgumentException e) {
                System.out.println("not allowed: " + e.getMessage());
                continue;
            }

            ImageIO_.save(game.draw(new ArrayList<>()), "play.png");
            System.out.println(game.toFEN());
            if (game.isCheckmate()) {
                System.out.println("checkmate");
            } else if (game.inCheck()) {
                System.out.println("check");
            }
        }
    }
}