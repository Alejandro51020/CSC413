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

## 7. Requests

I used the M9 pitch and the existing M8 implementation as the starting point.


Implementation commit:

090a887 – M9: Add Easy and Medium computer opponents with regression tests

The commit added seven changed or new Java files, with 352 insertions and one deletion.

## 8. Review

### Review 1: Greedy Move Evaluation

**File:** src/main/java/edu/sfsu/csc413/chess/engine/GreedyStrategy.java

**Lines:** 12, 43, and 56

The chooseMove() method examines the available legal moves and temporarily applies each candidate to determine whether it produces checkmate.

After evaluating a candidate, the method reverses the move inside a finally block.

If there is an immediate checkmate, that move is returned. Otherwise, the captureScore() method evaluates the move according to the value of the captured piece and any promotion gain.

The most important concern was whether temporarily applying moves could permanently change the board or the historical state introduced in M8.

I checked this using greedyRestoresCompleteState, which compares the board, turn, history, castling rights, and en passant target before and after selecting a move.

I also checked greedyFindsMateInOne and greedyPrefersMoreValuableCapture.

All three tests passed.

**Decision:** Keep the greedy implementation and its apply-and-undo approach. It satisfies the stretch goal while preserving the existing engine architecture.

### Review 2: Computer Turn Coordination

**File:** src/main/java/edu/sfsu/csc413/chess/view/GameController.java

**Lines:** 117 and 124

After a successful human move, the controller calls playComputerTurn().

This method checks whether the computer is enabled, whether the game has ended, and whether it is Black's turn.

The strategy is responsible for selecting a move, while the controller remains responsible for applying that move through Game.play().

I checked this through computerRespondsAutomatically and illegalHumanMoveDoesNotTriggerComputer.

The first test confirms that the history contains both the human move and the computer response. The second confirms that an illegal human move does not trigger the computer.

**Decision:** Keep automatic turn coordination inside GameController instead of placing it inside SwingView.

### Review 3: Undo and Backward Compatibility

**File:** src/main/java/edu/sfsu/csc413/chess/view/GameController.java

**Line:** 136

Computer mode requires Undo to reverse both the player's move and the computer's response.

The method determines whether the computer has already moved and reverses the appropriate number of moves.

I checked undoRestoresBothTurns to verify that the starting board, empty history, and White's turn were restored.

I also checked humanVersusHumanStillWorks to ensure that introducing the computer did not change the original two-player mode.

All existing controller tests and the four new computer controller tests passed.

**Decision:** Keep the extended Undo behavior while preserving the original controller constructor and human-versus-human functionality.

## Conclusion

M9 extended the existing chess engine with a computer opponent and two difficulty levels without changing the underlying chess rules.

The Strategy design pattern allowed the two move-selection algorithms to share an interface while remaining separate from the controller.

The original 104 tests continued to pass, and ten additional tests verified the new functionality.

The final result was 114 passing tests with zero failures.

The implementation achieved the proposed base goal and implemented the stretch goal of selectable Easy and Medium difficulty.