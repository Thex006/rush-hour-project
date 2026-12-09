# Two-player Rush Hour

**Author:** Thierry Onuoha  
**Neptun code:** FBZQDC

A Java console program for the two-player Rush Hour game. It has:

- a **board editor** (create a board, add and remove vehicles, load level files),
- **game play**: you (hero car **A**) against a machine (hero car **B**) that picks a random move,
- **saving boards** in a local relational database (H2, through plain JDBC),
- a **game log** (SLF4J + Logback, file `logs/rushhour.log`),
- **106 JUnit 5 tests** for the game logic, file loading, database and commands,
- **JavaDoc** on every class and method (`mvn javadoc:javadoc`).

## Requirements

- Java 17 or newer
- Maven 3.6 or newer

Nothing else needs to be installed. The database is an embedded H2 file that is
created automatically (`rushhour.mv.db`) the first time you run the program.

## Build, test, run

```bash
mvn test                 # run all tests
mvn package              # compile, test, and build the runnable jar
java -jar target/RushHour-1.0-jar-with-dependencies.jar                     # default level
java -jar target/RushHour-1.0-jar-with-dependencies.jar levels/small.txt    # level from a file
mvn exec:java            # or run straight from Maven
mvn javadoc:javadoc      # developer documentation in target/reports/apidocs/index.html
```

If the level file is missing or invalid, a warning is shown and the hardcoded default
level is used instead.

## How to play

The board is drawn with column letters and row numbers. `>` marks the exit of hero A
(right edge), `<` marks the exit of hero B (left edge).

```
     a b c d e f g h i j k l
   1 . . . . C . . . . . . K
   2 . . . . C . . D D D . K
   3 . A A . C . . . . E . K >
<  4 J . F F F . G . . E B B
   5 J . . . . . G . H . . .
   6 . . I I . . . . H . . .
```

Rules:

- The human (A) moves first, then the machine (B), and so on.
- On your turn you may move **any** vehicle: your hero, the opponent's hero, or an obstacle.
- A vehicle only slides along its own direction (horizontal: left/right, vertical: up/down),
  by one or more cells, and only through empty cells. No jumping, no overlapping, no rotating.
- Only you can drive A out (through the right edge), and only the machine can drive B out
  (through the left edge). Whoever drives their own hero out wins.
- The machine lists every board it can reach in one move and picks one at random,
  each with the same probability.

### Commands

| Command | What it does |
|---|---|
| `help` | List all commands |
| `show` | Show the board |
| `new <rows> <cols>` | Start a new empty board, e.g. `new 6 12` |
| `add <id> <h\|v> <length> <cell>` | Add a vehicle; the cell is its top-left square, e.g. `add C v 3 e1` |
| `remove <id>` | Remove a vehicle |
| `load [file]` | Load a level file, or the default level without a file |
| `export <file>` | Write the board to a level file |
| `save <name>` | Save the board in the database |
| `list` | List saved boards |
| `open <id>` | Load a saved board |
| `ai <random\|greedy>` | Choose the machine strategy (default `random`) |
| `play` | Start a game on the current board |
| `move <id> <left\|right\|up\|down> <cells>` | Your move, e.g. `move C down 2`. The machine answers at once |
| `moves` | List all your legal moves |
| `resign` | Give up and go back to the editor |
| `exit` | Quit |

### Level file format

A text picture of the board. `.` is empty, each letter or digit is one vehicle,
`A` is the human's hero and `B` the machine's. Lines starting with `#` are comments.

```
# small demo level
...C....
AA.C....
.....BB.
........
```

## Architecture

```
rushhour
├── model                   the data: what is on the board
│   ├── Board               N x M grid + vehicles; keeps itself consistent (no overlap, inside grid)
│   ├── Vehicle             immutable: id, orientation, length, top-left position
│   ├── Cell                immutable (row, column); converts "c4" <-> (3, 2)
│   ├── Move                immutable: vehicle id + direction + number of cells
│   ├── Orientation         HORIZONTAL / VERTICAL
│   ├── Direction           LEFT / RIGHT / UP / DOWN with axis and sign
│   └── PlayerSide          HUMAN (hero A, exits right) / MACHINE (hero B, exits left)
├── engine                  the rules and the game flow
│   ├── GameRules           is a move legal? is it a winning move? list all legal moves
│   ├── Game                turn order, applying moves, winner
│   └── IllegalMoveException
├── ai                      how the machine chooses (Strategy pattern)
│   ├── MoveStrategy        interface
│   ├── RandomMoveStrategy  uniform random choice (the required opponent)
│   └── GreedyMoveStrategy  wins at once if it can, otherwise random (optional)
├── loader                  level files
│   ├── LevelParser         text picture <-> Board
│   ├── BoardFactory        default board, board from file, fallback to default (Factory)
│   └── LevelFormatException
├── database                saved boards (DAO pattern)
│   ├── BoardDao            interface: save, findById, findAll, delete
│   ├── JdbcBoardDao        SQL with JDBC, tables boards + vehicles
│   ├── SavedBoard          one row of the "list" output
│   └── DataAccessException
├── logging
│   └── GameLogger          writes the game log
├── editor                  the board editor commands: new, add, remove, load, export, save, list, open
└── ui                      the command interface (Command pattern)
    ├── RushHourApplication main method: builds the objects and starts the console
    ├── ConsoleApp          reads a line, finds the command, runs it, prints errors
    ├── Command             interface
    ├── Session             shared state: editor board, running game, services
    ├── BoardPrinter        draws the board with coordinates and exits
    ├── Args                checks the words typed after a command
    └── *Command            the other commands: help, show, ai, play, move, moves, resign, exit
```

`ui` and `editor` use the other packages; `engine` uses `model`, `ai` and `logging`;
`model` uses nothing else. So the game logic can be
tested without the console or the database.

### Database schema

```sql
boards   (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100), num_rows INT, num_cols INT, created_at TIMESTAMP)
vehicles (board_id INT REFERENCES boards(id) ON DELETE CASCADE, vehicle_id CHAR(1),
          start_row INT, start_col INT, veh_length INT, orientation VARCHAR(10),
          PRIMARY KEY (board_id, vehicle_id))
```

One board has many vehicles (one-to-many). Saving a board inserts one `boards` row and
one `vehicles` row per vehicle in a single transaction.

## Design patterns

| Pattern | Where | Why |
|---|---|---|
| **Command** | `ui/Command.java`, the `*Command` classes in `ui` and `editor`, `ui/ConsoleApp.java` | Each console command is an object with `execute()`. `ConsoleApp` keeps them in a `Map` by name, so there is no long `if/else`. A new command = a new class + one `register` line. |
| **Strategy** | `ai/MoveStrategy.java`, `RandomMoveStrategy`, `GreedyMoveStrategy` | `Game` only knows the interface. The machine's behaviour can be swapped (`ai greedy`) without changing `Game`. Tests plug in fixed strategies to get repeatable games. |
| **DAO** (Data Access Object) | `database/BoardDao.java`, `database/JdbcBoardDao.java` | All SQL is in one class behind an interface. The rest of the program never sees JDBC. |
| **Factory** (bonus) | `loader/BoardFactory.java` | One place decides how to create a starting board (default, from file, fallback). |

## Logging

Logback writes to `logs/rushhour.log`: game start (board size, strategy), every move
with its number and player, illegal move attempts (debug), the winner, level loads,
and database saves/loads. Only warnings and errors are also shown on the console.
The configuration is in `src/main/resources/logback.xml`.

Example:

```
2026-11-21 10:15:02 INFO  GameLogger - New game started on a 4x8 board with 3 vehicles, strategy=random
2026-11-21 10:15:09 INFO  GameLogger - Move 1 by HUMAN: C down 2
2026-11-21 10:15:09 INFO  GameLogger - Move 2 by MACHINE: B left 1
2026-11-21 10:15:14 INFO  GameLogger - Move 3 by HUMAN: A right 9
2026-11-21 10:15:14 INFO  GameLogger - Game over, winner: HUMAN after 3 moves
```

## Tests

`mvn test` runs 106 tests in `src/test/java`:

| Test class | What it checks |
|---|---|
| `CellTest`, `EnumsTest`, `VehicleTest` | Coordinates, directions, vehicle cells, immutability, invalid input |
| `BoardTest` | Adding/removing/moving vehicles, overlap, out of bounds, duplicate ids, copies |
| `GameRulesTest` | Short and long slides, blocking, wrong axis, exits (own hero only, correct edge), exact list of legal moves, every move gives a different board |
| `GameTest` | Human first, turns alternate, illegal moves change nothing, both win conditions, game over, 50 random full games stay consistent |
| `StrategyTest` | Random choice is always legal, uniform (60,000 draws), repeatable with a seed; greedy wins when it can |
| `LevelParserTest`, `BoardFactoryTest` | Valid/invalid level files, round trip, fallback to the default |
| `JdbcBoardDaoTest` | Save/load round trip, list, delete with cascade (in-memory H2) |
| `EditorCommandsTest` | Editor commands typed as text: building, saving and opening boards |
| `GameLoggerTest` | The log messages for moves and the winner |
| `ConsoleAppTest` | The other commands typed as text: playing, errors |

## Interpretation choices

The assignment leaves a few things open; these are the choices made here:

- Hero A must be horizontal and exits through the right edge; hero B must be horizontal
  and exits through the left edge. They may be on different rows.
- A player may slide the opponent's hero inside the board, but only the owner can drive
  a hero out. Otherwise the random machine could hand the human a win.
- For the machine, all exit moves of B lead to the same result (B is gone), so only one
  exit move is listed. This keeps "one move = one reachable board", so choosing a move
  uniformly is the same as choosing a board uniformly.
- The machine always has a legal move after the human moves, because the human's
  vehicle can always slide back into the cells it just left.
