# Chess

A chess server written in Java with Spring Boot. You start a game, send moves
over HTTP, and get back the position as JSON or as a picture of the board. The
server checks every move against the rules and saves each game in Postgres.

<img src="docs/board.png" width="360" alt="A chess board after e2 e4 and d7 d5. The pawn on e4 can move to e5, marked with a green dot, or capture on d5, marked with a red frame.">

The board above shows the moves for the pawn on e4: a green dot is an empty
square it can move to, and a red frame is a piece it can capture.

## How it works

```mermaid
flowchart TD
    client["Browser or curl"]
    controller["GameController<br/>receives web requests"]
    service["GameService<br/>loads, plays and saves games"]
    chess["Chess and Piece classes<br/>the rules"]
    repo["GameRepository and GameRow<br/>one row per game"]
    db[("Postgres<br/>games table")]
    image["BoardImage and Pict<br/>draw the board"]

    client -->|HTTP| controller
    controller --> service
    service -->|"checks and plays the move"| chess
    service --> repo
    repo --> db
    controller -->|"for board.png"| image
```

- **`GameController`** turns web requests into method calls and sends back JSON
  (`GameView`) or a PNG.
- **`GameService`** creates, finds and updates games. It plays one move at a
  time, so two requests can't change a game at the same moment.
- **`Chess`** holds the board and decides whether a move is legal. It doesn't
  know about the web or the database, so it can be tested on its own.
- **`GameRow`** is what gets saved: the position, written in
  [FEN](https://en.wikipedia.org/wiki/Forsyth%E2%80%93Edwards_Notation), and
  the list of moves. Loading a game rebuilds a `Chess` object from that row.
- **`ErrorHandler`** turns an illegal move into a 400 answer and a missing game
  into a 404, each with a message saying what went wrong.

### What happens when you make a move

```mermaid
sequenceDiagram
    actor You
    participant C as GameController
    participant S as GameService
    participant G as Chess
    participant D as Postgres

    You->>C: POST /games/1/moves (e2 to e4)
    C->>S: move(1, e2, e4)
    S->>D: load game 1
    D-->>S: position and move list
    S->>G: move(e2, e4)
    alt the move is legal
        G-->>S: board updated
        S->>D: save game 1
        C->>S: find(1)
        S->>D: load game 1
        D-->>S: position and move list
        S-->>C: the updated game
        C-->>You: 200 and the new position
    else the move is illegal
        G-->>S: IllegalArgumentException
        Note over C,S: ErrorHandler builds the answer
        C-->>You: 400 and the reason
    end
```

A move is legal when there is a piece on the starting square, it belongs to the
side to move, that kind of piece can reach the target square, and the move
doesn't leave its own king in check. The last rule is tested by playing the move
on a copy of the board.

### The pieces

Each piece lists the squares it can reach. Most of them share one of two
patterns:

| Pattern | Pieces | How they move |
| --- | --- | --- |
| `SlidingPiece` | Rook, Bishop, Queen | Along a line until something is in the way |
| `JumpingPiece` | King, Knight, Skip | Straight to a fixed set of squares |
| `Pawn` | Pawn | Forward, two squares from its starting row, captures diagonally |

The **Skip** (`S`) is an extra piece that isn't in normal chess. It jumps exactly
two squares up, down, left or right. It isn't in the starting position, so it
only appears in positions built from a FEN, like the one in the tests.

## Run it

You need Java 21 or newer and Postgres running on port 5432. The app signs in to
Postgres with your computer's user name and no password, which is how
[Postgres.app](https://postgresapp.com) is set up. To change that, edit
`src/main/resources/application.properties`.

Create the database once. The app makes the `games` table itself.

```bash
createdb chess
```

Start the server:

```bash
./mvnw spring-boot:run
```

## Use it

| Request | What it does |
| --- | --- |
| `POST /games` | Starts a new game |
| `GET /games/{id}` | Shows a game |
| `POST /games/{id}/moves` | Plays a move |
| `GET /games/{id}/board.png` | Draws the board |
| `GET /games/{id}/board.png?square=e2` | Draws the board and marks the moves of the piece on e2 |
| `GET /hello` | Checks that the server is running |

Start a game, and note the `id` in the answer:

```bash
curl -X POST http://localhost:8080/games
```

Play a move in game 1:

```bash
curl -X POST http://localhost:8080/games/1/moves -H "Content-Type: application/json" -d '{"from": "e2", "to": "e4"}'
```

The answer is the new position:

```json
{
  "id": 1,
  "fen": "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b",
  "inCheck": false,
  "checkmate": false,
  "moves": ["e2 e4"]
}
```

To see the board, open <http://localhost:8080/games/1/board.png> in a browser.

### Play in the terminal

`Play.java` runs a game without the server or the database. Type moves like
`e2 e4`; the board is saved to `play.png` after each one.

```bash
./mvnw compile
javac -cp target/classes -d target/classes Play.java
java -cp target/classes com.evan.chess.Play
```

## Test it

The rules tests don't need a database:

```bash
./mvnw test -Dtest=ChessTest
```

The full set also tests the web requests, so Postgres has to be running:

```bash
./mvnw test
```

## Not supported yet

- Castling and en passant
- Choosing the promotion piece: a pawn always becomes a queen
- Draws, including stalemate

## License

The code is under the [MIT License](LICENSE), except for the third-party files
listed in [NOTICE](NOTICE). The drawing library, `Pict.java`, was written by Joe
Politz and Claude Code for the CSE 11 book.
