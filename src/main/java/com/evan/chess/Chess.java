package com.evan.chess;

import java.util.ArrayList;

class Chess {
    String moveLog = "";

    Piece[][] board = new Piece[8][8];
    boolean whiteToMove;

    Chess(String fen) {
        String[] fields = fen.split(" ");
        String[] ranks = fields[0].split("/");
        if (fields.length < 2 || ranks.length != 8) {
            throw new IllegalArgumentException("invalid FEN: " + fen);
        }

        for (int row = 0; row < 8; row++) {
            int col = 0;
            for (int i = 0; i < ranks[row].length(); i++) {
                char ch = ranks[row].charAt(i);
                if (ch >= '1' && ch <= '8') {
                    col += ch - '0';
                } else if (col < 8) {
                    board[row][col] = pieceFor(ch);
                    col++;
                } else {
                    throw new IllegalArgumentException("invalid FEN: rank " + (8 - row) + " is too long");
                }
            }
            if (col != 8) {
                throw new IllegalArgumentException("invalid FEN: rank " + (8 - row) + " doesn't have 8 squares");
            }
        }

        if (fields[1].equals("w")) {
            whiteToMove = true;
        } else if (fields[1].equals("b")) {
            whiteToMove = false;
        } else {
            throw new IllegalArgumentException("invalid FEN: the side to move must be w or b");
        }
    }

    static Piece pieceFor(char ch) {
        boolean white = Character.isUpperCase(ch);
        char upper = Character.toUpperCase(ch);
        if (upper == 'R') {
            return new Rook(white);
        } else if (upper == 'B') {
            return new Bishop(white);
        } else if (upper == 'Q') {
            return new Queen(white);
        } else if (upper == 'N') {
            return new Knight(white);
        } else if (upper == 'K') {
            return new King(white);
        } else if (upper == 'P') {
            return new Pawn(white);
        } else if (upper == 'S') {
            return new Skip(white);
        } else {
            throw new IllegalArgumentException("invalid FEN: unknown piece '" + ch + "'");
        }
    }

    String toFEN() {
        String fen = "";
        for (int row = 0; row < 8; row++) {
            int empty = 0;
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece == null) {
                    empty++;
                } else {
                    if (empty > 0) {
                        fen += empty;
                        empty = 0;
                    }
                    if (piece.white) {
                        fen += piece.letter;
                    } else {
                        fen += Character.toLowerCase(piece.letter);
                    }
                }
            }
            if (empty > 0) {
                fen += empty;
            }
            if (row < 7) {
                fen += "/";
            }
        }

        if (whiteToMove) {
            return fen + " w";
        } else {
            return fen + " b";
        }
    }

    static int[] parse(String square) {
        if (square.length() != 2) {
            throw new IllegalArgumentException("\"" + square + "\" is not a square");
        }
        int col = square.charAt(0) - 'a';
        int row = 8 - (square.charAt(1) - '0');
        if (row < 0 || row > 7 || col < 0 || col > 7) {
            throw new IllegalArgumentException("\"" + square + "\" is not on the board");
        }
        return new int[] { row, col };
    }

    void move(String from, String to) {
        int[] f = parse(from);
        int[] t = parse(to);
        Piece piece = board[f[0]][f[1]];

        if (piece == null) {
            throw new IllegalArgumentException("there is no piece on " + from);
        }
        if (piece.white != whiteToMove) {
            throw new IllegalArgumentException("the piece on " + from + " isn't the side to move's");
        }
        if (!contains(piece.targets(board, f[0], f[1]), t)) {
            throw new IllegalArgumentException("the piece on " + from + " can't move to " + to);
        }
        if (leavesKingInCheck(f, t)) {
            throw new IllegalArgumentException(from + " " + to + " would leave your king in check");
        }

        play(board, f, t);
        whiteToMove = !whiteToMove;
        moveLog += from + " " + to + "\n";
    }

    static void play(Piece[][] board, int[] from, int[] to) {
        Piece piece = board[from[0]][from[1]];
        board[from[0]][from[1]] = null;
        if (piece instanceof Pawn && (to[0] == 0 || to[0] == 7)) {
            piece = new Queen(piece.white);
        }
        board[to[0]][to[1]] = piece;
    }

    static boolean contains(ArrayList<int[]> squares, int[] square) {
        for (int[] s : squares) {
            if (s[0] == square[0] && s[1] == square[1]) {
                return true;
            }
        }
        return false;
    }

    boolean leavesKingInCheck(int[] from, int[] to) {
        boolean white = board[from[0]][from[1]].white;
        Piece[][] copy = new Piece[8][];
        for (int row = 0; row < 8; row++) {
            copy[row] = board[row].clone();
        }
        play(copy, from, to);
        return kingAttacked(copy, white);
    }

    static boolean kingAttacked(Piece[][] board, boolean white) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece != null && piece.white != white) {
                    for (int[] t : piece.targets(board, row, col)) {
                        Piece target = board[t[0]][t[1]];
                        if (target instanceof King) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    ArrayList<int[]> legalMoves(int row, int col) {
        ArrayList<int[]> moves = new ArrayList<>();
        for (int[] t : board[row][col].targets(board, row, col)) {
            if (!leavesKingInCheck(new int[] { row, col }, t)) {
                moves.add(t);
            }
        }
        return moves;
    }

    boolean inCheck() {
        return kingAttacked(board, whiteToMove);
    }

    boolean isCheckmate() {
        if (!inCheck()) {
            return false;
        }
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece != null && piece.white == whiteToMove && !legalMoves(row, col).isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    Pict showMoves(String square) {
        int[] s = parse(square);
        ArrayList<int[]> moves = new ArrayList<>();
        if (board[s[0]][s[1]] != null) {
            moves = legalMoves(s[0], s[1]);
        }
        return draw(moves);
    }

    Pict draw(ArrayList<int[]> moves) {
        Pict picture = new Rect(0, 0, "white");
        for (int row = 0; row < 8; row++) {
            Pict line = new Rect(0, 0, "white");
            for (int col = 0; col < 8; col++) {
                line = line.beside(drawSquare(row, col, contains(moves, new int[] { row, col })));
            }
            picture = picture.above(line);
        }
        return picture;
    }

    Pict drawSquare(int row, int col, boolean marked) {
        String color;
        if ((row + col) % 2 == 0) {
            color = "lightgray";
        } else {
            color = "gray";
        }
        Pict square = new Rect(60, 60, color);

        Piece piece = board[row][col];
        if (piece != null) {
            square = drawPiece(piece).overlay(square);
        }

        if (marked && piece != null) {
            square = captureMarker().overlay(square);
        } else if (marked) {
            square = new Circle(9, "green").overlay(square);
        }
        return square;
    }

    Pict drawPiece(Piece piece) {
        String fill;
        String ink;
        if (piece.white) {
            fill = "white";
            ink = "black";
        } else {
            fill = "black";
            ink = "white";
        }
        Pict disc = new CircleOutline(22, "black").overlay(new Circle(22, fill));
        return new Text("" + piece.letter, 26, ink).overlay(disc);
    }

    Pict captureMarker() {
        Pict frame = new RectOutline(60, 60, "red");
        for (int inset = 2; inset <= 6; inset += 2) {
            frame = new RectOutline(60 - inset, 60 - inset, "red").overlay(frame);
        }
        return frame;
    }

    public static void main(String[] args) {
        String start = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

        System.out.println("Checkmate:");
        Chess game = new Chess(start);
        game.move("f2", "f3");
        game.move("e7", "e5");
        game.move("g2", "g4");
        game.move("d8", "h4");
        System.out.println(game.toFEN());
        System.out.println("in check: " + game.inCheck() + ", checkmate: " + game.isCheckmate());
        System.out.print("moves:\n" + game.moveLog);

        System.out.println("\nA move rejected because it leaves the king in check:");
        game = new Chess("4r2k/8/8/8/8/8/4R3/4K3 w - - 0 1");
        try {
            game.move("e2", "d2");
        } catch (IllegalArgumentException e) {
            System.out.println("e2 d2: " + e.getMessage());
        }
        game.move("e2", "e8");
        System.out.println("e2 e8 is allowed: " + game.toFEN());

        System.out.println("\nPromotion:");
        game = new Chess("7k/P7/8/8/8/8/8/K7 w - - 0 1");
        game.move("a7", "a8");
        System.out.println(game.toFEN());
        System.out.println("in check: " + game.inCheck() + ", checkmate: " + game.isCheckmate());

        System.out.println("\nAn invalid FEN:");
        try {
            new Chess("8/8/8 w");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\nThe Skip's moves, saved in board.png:");
        game = new Chess("4k3/8/2p5/8/2S1p3/8/8/4K3 w - - 0 1");
        System.out.println(game.toFEN());
        ImageIO_.save(game.showMoves("c4"), "board.png");
    }
}