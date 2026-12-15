# M8 Design Decisions

**Student:** Alejandro Valle
**Course:** CSC 413 – Software Development
**Milestone:** M8 – Special Moves, Proved by Perft
**Date:** December 9, 2026

## Decision 1: Representing Castling Rights

### Context

Before M8, the chess engine only needed to know where pieces were currently located. Castling introduced a problem because the position of a king or rook does not tell us whether that piece has previously moved.

For example, a rook could move away from its original square and later return. Even though the board might look the same, the player would no longer have that castling right.

### Options

- Use four separate boolean variables for the castling rights of both players.
- Use an EnumSet containing the available castling rights.
- Determine castling rights by examining the entire move history.

### Decision

I decided to use an EnumSet of CastlingRight values inside Board.java. The four enum values represent white kingside, white queenside, black kingside, and black queenside castling.

Each value also contains information about its associated color, FEN symbol, and original rook position. This allows the engine to handle the four rights through shared logic instead of repeating similar conditions for each individual right.

The updateCastlingRights() method in Board.java removes both rights when a king moves. It also removes the appropriate right when a rook moves from its original square or is captured on that square.

I preferred this representation over four boolean variables because it keeps the information organized and makes the code easier to maintain.

### How we'd know it's wrong

Incorrect castling rights would cause the engine to generate illegal castling moves or prevent legal ones.

The initial Kiwipete depth-one perft result was 46 instead of 48. After implementing castling, the result became 48.

I also verified that Stockfish 19 returned the same 48 moves, including e1g1 and e1c1.

The additional regression tests verify castling, rook movement, rook capture, castling through check, and restoration of castling rights after Undo.

## Decision 2: Representing En Passant

### Context

En passant depends on the immediately preceding move. The engine needs to know whether an opposing pawn has just advanced two squares and whether a neighboring pawn can capture it.

The original board representation did not preserve this information.

### Options

- Inspect the previous move in the game's move history.
- Store a record describing the previous double-pawn advance.
- Store the en passant target square directly on the board.

### Decision

I decided to store a Position called enPassantTarget inside Board.java.

When a pawn moves two squares, the engine stores the square that the pawn passed over. Every subsequent move clears the previous target unless that move creates a new en passant opportunity.

This approach works well with FEN because the fourth FEN field already contains the target square.

The alternative implementation that I reviewed stores the origin, destination, and color of the previous double-pawn advance. Although this provides more information about the move, it requires reconstructing that information when loading a FEN position.

I preferred storing the target directly because it requires less information and fits the existing BoardFactory implementation.

MoveGenerator.java uses the target to determine whether a pawn can perform en passant. The captured pawn is identified using the target's file and the capturing pawn's original rank.

### How we'd know it's wrong

Incorrect en passant handling would produce incorrect perft counts or allow captures that should no longer be available.

Before implementing en passant, Position 3 produced 2,810 nodes at depth three and 43,087 nodes at depth four.

After implementing en passant, the engine produced the expected results of 2,812 and 43,238.

Additional tests verify that the en passant opportunity expires after one move, that the correct pawn is removed, that Undo restores the previous target, and that en passant cannot expose the player's king to check.

I also verified en passant during manual gameplay in the console and Swing interfaces.

## Decision 3: Special Move Representation and Undo

### Context

The original Move record represented a move using its starting square, destination square, moving piece, captured piece, and optional promotion type.

This was sufficient for ordinary moves but introduced limitations when implementing special moves.

Castling moves two pieces instead of one. En passant captures a pawn that is not located on the destination square.

Undo also needs to restore castling rights and en passant eligibility, not just the locations of pieces.

### Options

- Identify special moves by examining the moving piece and its movement coordinates.
- Add an explicit MoveType to the existing Move record.
- Create separate classes for each kind of special move.
- Store a complete copy of the board before every move.

### Decision

I decided to extend Move.java with a MoveType enum containing NORMAL, CASTLING, and EN_PASSANT.

The Move record provides methods that identify special moves and determine the additional squares involved.

Board.apply() handles the movement of the rook during castling and the removal of the captured pawn during en passant.

Before applying a move, the board saves its previous castling rights and en passant target in a stack. Board.undo() reverses the piece movements and restores the saved state.

I preferred this approach over copying the entire board because the existing engine already uses apply and undo to examine possible moves.

Keeping that architecture allowed the new special moves to work without requiring major changes to Game.java or the existing interfaces.

The alternative design returns an immutable Undo record containing the previous game state. That is also a reasonable approach, but it would require changing how the existing apply and undo methods interact.

### How we'd know it's wrong

If the implementation were incorrect, temporary moves during legal-move generation or perft could permanently change the board.

Undo might restore the pieces but fail to restore castling rights or en passant eligibility.

The additional regression tests verify castling Undo, en passant Undo, and repeated perft calculations on a position containing both castling rights and an en passant target.

I also manually verified Undo in the console and Swing interfaces. After kingside castling, Undo returned the king to e1 and the rook to h1, restored White's turn, and removed the move from the displayed history.

The final clean build passed all 104 tests with zero failures, errors, or skipped tests.
# M9 Submission – Computer Chess Opponent

**Student:** Alejandro Valle
**GitHub:** Alejandro51020
**Course:** CSC 413 – Software Development
**Date:** December 14, 2026

## 1. Group

Alejandro Valle – Alejandro51020

I worked alone and was responsible for the computer opponent, difficulty strategies, controller integration, testing, and documentation.

Repository: https://github.com/Alejandro51020/CSC413

## 2. What You Built

### Base Goal

For my final milestone, I extended the chess engine to allow a human player to compete against a computer opponent.

The human controls White, and the computer controls Black. After the human makes a legal move, the computer automatically selects and plays a legal response.

The computer uses the existing legal-move generator, allowing it to follow the same chess rules as a human player, including castling, promotion, en passant, and king safety.

The original human-versus-human mode remains available.

### Stretch Goal

I implemented two selectable difficulty levels.

**Easy:** The computer randomly selects one of the available legal moves.

**Medium:** The computer searches for an immediate checkmate. If none is available, it prioritizes captures and promotion gains based on piece values.

Both difficulty levels implement the ComputerStrategy interface.

The application also provides a difficulty selection window when starting computer mode.

### How to Run

Compile the project and run the tests:

```bash
./mvnw clean test
```

Launch the difficulty selection window:

```bash
java -cp target/classes edu.sfsu.csc413.chess.Main swing computer
```

Launch Easy directly:

```bash
java -cp target/classes edu.sfsu.csc413.chess.Main swing easy
```

Launch Medium directly:

```bash
java -cp target/classes edu.sfsu.csc413.chess.Main swing medium
```

Launch the original human-versus-human mode:

```bash
java -cp target/classes edu.sfsu.csc413.chess.Main swing
```

The Undo button reverses the human's previous move and the computer's response in computer mode. Human-versus-human mode continues to undo one move at a time.

## 3. The Check

Before implementing M9, I ran the existing test suite and confirmed that all 104 tests passed.

I added ten new automated tests across two test classes.

### ComputerStrategyTest.java

Location:

src/test/java/edu/sfsu/csc413/chess/engine/ComputerStrategyTest.java

| Test | What It Verifies | Result |
|---|---|---|
| randomAlwaysChoosesLegalMoves | Randomly selected moves are legal across five simulated games of up to 60 turns each. | Pass |
| randomDoesNotChangeGame | Selecting a random move does not permanently modify the game. | Pass |
| strategiesHandleNoLegalMoves | Both strategies return an empty result when no legal moves exist. | Pass |
| greedyPrefersMoreValuableCapture | Medium prefers capturing a rook over a less valuable pawn. | Pass |
| greedyFindsMateInOne | Medium identifies an immediate checkmate. | Pass |
| greedyRestoresCompleteState | Move evaluation restores the board, history, turn, castling rights, and en passant target. | Pass |

### ComputerControllerTest.java

Location:

src/test/java/edu/sfsu/csc413/chess/view/ComputerControllerTest.java

| Test | What It Verifies | Result |
|---|---|---|
| computerRespondsAutomatically | Black responds after a legal human move. | Pass |
| illegalHumanMoveDoesNotTriggerComputer | An illegal human move does not trigger a computer response. | Pass |
| undoRestoresBothTurns | Undo restores the position before both players moved. | Pass |
| humanVersusHumanStillWorks | The original two-player behavior remains unchanged. | Pass |

The controller tests use a fake BoardView rather than requiring a graphical window. This makes it possible to verify the controller independently of Swing.

### M8 Regression Tests

I preserved all 104 previous tests without changing or deleting them.

All eleven perft counts continued to match their published reference values.

| Position | Depth | Expected | Actual |
|---|---:|---:|---:|
| Start | 1 | 20 | 20 |
| Start | 2 | 400 | 400 |
| Start | 3 | 8,902 | 8,902 |
| Start | 4 | 197,281 | 197,281 |
| Kiwipete | 1 | 48 | 48 |
| Kiwipete | 2 | 2,039 | 2,039 |
| Kiwipete | 3 | 97,862 | 97,862 |
| Position 3 | 1 | 14 | 14 |
| Position 3 | 2 | 191 | 191 |
| Position 3 | 3 | 2,812 | 2,812 |
| Position 3 | 4 | 43,238 | 43,238 |

### Final Test Results

```text
Tests run: 114, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

| Category | Passed |
|---|---:|
| Original tests | 83/83 |
| M8 perft tests | 11/11 |
| M8 special-move regression tests | 10/10 |
| M9 strategy tests | 6/6 |
| M9 controller tests | 4/4 |
| Total | 114/114 |

The clean build completed in 2.784 seconds on December 14, 2026, at 11:26 PM.

The Swing computer mode was also launched twice for manual verification. The automated tests provide the recorded evidence for computer responses and Undo.

## 4. What Doesn't Work

The base goal and both difficulty strategies were implemented and passed their automated checks.

However, Medium difficulty does not use minimax or evaluate several moves into the future. It prioritizes immediate material gains and checkmate rather than long-term strategy.

This means that the computer may capture a valuable piece even when doing so allows the opponent to make a stronger move afterward.

The computer only controls Black. The player cannot currently choose to play as Black against a computer controlling White.

Difficulty is selected when launching the game rather than changed during an active game.

Computer move selection also runs synchronously. This is sufficient for the current simple strategies, but a more advanced search algorithm could require background processing to prevent the graphical interface from becoming unresponsive.

These limitations do not prevent the proposed base goal or stretch goal from functioning, but they provide opportunities for future improvements.

A live classroom demo and defense are not established by the automated test results.

---

# Individual Contribution – Alejandro Valle

## 5. Tools

- ChatGPT (GPT-6.2)
- IntelliJ IDEA
- Java Development Kit 25
- Maven Wrapper
- JUnit 5
- Git
- GitHub
- Python 3 for applying the source-code changes

The Java application uses the existing JDK and JUnit dependencies. No additional Java libraries were introduced.

## 6. What It Broke

The main assumption challenged by this milestone was that both players would manually provide their moves.

Before M9, GameController waited for a PlayerAction before applying a move. The controller did not have a way to automatically generate an opponent's response.

I addressed this by introducing a ComputerStrategy interface and extending GameController to coordinate the computer's turn after a successful human move.

The implementation changed or introduced the following files.

### ComputerStrategy.java – Line 10

Defines the chooseMove(Game game) method.

This interface separates the move-selection algorithm from the controller.

### RandomStrategy.java – Line 21

Implements chooseMove() by obtaining the existing legal moves and randomly selecting one.

If there are no legal moves, the method returns an empty Optional.

### GreedyStrategy.java – Lines 12, 43, and 56

Implements Medium difficulty.

The chooseMove() method checks for immediate checkmate and otherwise selects a move based on its capture and promotion score.

The captureScore() and pieceValue() methods determine the material value of each candidate.

### GameController.java – Lines 31 and 38

Introduces the ComputerStrategy field and an additional constructor that accepts a strategy.

The original constructor remains available so existing views and tests continue to work.

### GameController.java – Lines 117 and 124

Triggers the computer's response after a successful human move.

The playComputerTurn() method verifies that computer mode is enabled, the game has not ended, and it is Black's turn.

### GameController.java – Line 136

Extends Undo to reverse the computer's response and the player's preceding move when appropriate.

### Main.java – Lines 39 and 53

Adds the difficulty selection dialog and creates the appropriate strategy based on the selected mode.

The original human-versus-human mode remains the default.

The Board, Move, MoveGenerator, Fen, Perft, and SwingView classes did not require changes.

This was important because the computer should use the same rules as a human player rather than implementing a separate version of the chess rules.

---

# M9 Design Decisions – Computer Opponent

**Author:** Alejandro Valle
**Date:** December 14, 2026

## Decision 1: Computer Strategy Interface

### Context

Before M9, the chess engine assumed that both players would manually enter their moves. Adding a computer opponent required the engine to select moves automatically without changing the existing chess rules.

### Options

- Implement the computer's move selection directly inside GameController.
- Create separate computer player classes without a shared interface.
- Create a ComputerStrategy interface with different implementations for each difficulty.

### Decision

I decided to create a ComputerStrategy interface with RandomStrategy and GreedyStrategy as its implementations.

The interface defines the chooseMove() method at line 10 of ComputerStrategy.java.

RandomStrategy selects a random move from the existing list of legal moves. GreedyStrategy prioritizes checkmate, valuable captures, and promotion.

This follows the Strategy design pattern because both implementations perform the same responsibility using different algorithms.

It also follows the open/closed principle because additional difficulty levels can be introduced without rewriting the existing strategies or chess rules.

### How we'd know it's wrong

The design would be incorrect if the computer selected illegal moves, permanently modified the game while choosing a move, or failed to handle a position with no legal moves.

ComputerStrategyTest.java contains six tests covering these situations, including capture selection, mate in one, and state restoration.

All six tests passed.

## Decision 2: Automatic Computer Turns and Undo

### Context

The original GameController assumed that every move came from a player action. A computer opponent needs to respond automatically after a valid human move.

Undo also becomes more complicated because a player should be able to take back their move and the computer's response.

### Options

- Make SwingView responsible for triggering computer moves.
- Modify Game.java to automatically control Black.
- Extend GameController to manage the computer's turn.

### Decision

I decided to extend GameController while preserving its original constructor for human-versus-human games.

The new constructor accepts a ComputerStrategy, allowing the controller to use either difficulty without depending directly on its implementation.

The playComputerTurn() method at line 124 checks whether the computer is enabled, whether the game is over, and whether it is Black's turn.

The computer selects a move using its strategy, and the controller applies that move through Game.play().

The takeBack() method at line 136 reverses both the computer's move and the human's previous move when appropriate. The original single-move Undo behavior remains available in human-versus-human mode.

This keeps the responsibility for coordinating player actions inside the controller rather than introducing game logic into the graphical interface.

### How we'd know it's wrong

The computer should not respond to an illegal human move. It should also not play another move after the game has ended.

ComputerControllerTest.java verifies automatic computer responses, illegal human moves, two-move Undo, and preservation of human-versus-human gameplay.

All four tests passed.

## Decision 3: Medium Difficulty Move Selection

### Context

Random move selection satisfies the base goal, but it does not consider whether a move captures an important piece or immediately wins the game.

The stretch goal required a more capable computer opponent.

### Options

- Continue using random move selection.
- Use a greedy algorithm that prioritizes immediate material gains and checkmate.
- Implement minimax to evaluate several moves ahead.

### Decision

I decided to implement a greedy algorithm for Medium difficulty.

The chooseMove() method at line 12 of GreedyStrategy.java examines legal moves and temporarily applies each candidate to determine whether it results in checkmate.

The previous game state is restored using Undo inside a finally block.

If an immediate checkmate is available, the strategy returns that move. Otherwise, the captureScore() method at line 43 evaluates the move using the value of the captured piece and any promotion gain.

The pieceValue() method at line 56 assigns a value of one to pawns, three to knights and bishops, five to rooks, and nine to queens.

I chose this approach instead of minimax because it achieves the proposed stretch goal without introducing a complicated search algorithm or changing the existing engine.

### How we'd know it's wrong

Medium difficulty should find an available checkmate in one and prefer a more valuable capture when checkmate is unavailable.

The greedy strategy should also restore the board, turn, move history, castling rights, and en passant target after evaluating moves.

The corresponding tests in ComputerStrategyTest.java passed.

The final implementation passed all 114 tests, including the 104 existing tests from M8.