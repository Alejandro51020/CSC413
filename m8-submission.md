# M8 Submission – Special Moves, Proved by Perft

**Student:** Alejandro Valle  
**GitHub:** Alejandro51020  
**Course:** CSC 413 – Software Development  
**Date:** December 9, 2026

## 1. Group

Alone.

Repository: https://github.com/Alejandro51020/CSC413

## 2. Tools

- ChatGPT (GPT-6.2)
- IntelliJ IDEA
- Java Development Kit 25
- Maven Wrapper
- JUnit 5
- Git and GitHub
- JShell
- Homebrew
- Stockfish 19

## 3. The Gap

Before starting M8, my chess engine supported ordinary piece movement, captures, promotion, check, checkmate, stalemate, and Undo. All 83 existing tests were passing.

The main issue was that the engine remembered where pieces were currently located but did not remember enough information about what happened earlier in the game.

Castling requires knowing whether the king or the corresponding rook has previously moved. It also requires removing the appropriate castling right when a rook is captured on its original square.

En passant requires knowing whether an opposing pawn has just advanced two squares. That opportunity is only available on the immediately following move.

The original Move record also assumed that only one piece moved and that a captured piece was located on the destination square. Castling and en passant both break these assumptions.

I expected the main changes to involve Board.java, Move.java, MoveGenerator.java, and BoardFactory.java.

The actual implementation involved the following classes:

| Class | Responsibility |
|---|---|
| Board.java | Stores castling rights, the en passant target, and previous board states. |
| Move.java | Represents special moves and calculates the additional squares involved. |
| MoveType.java | Identifies normal moves, castling, and en passant. |
| CastlingRight.java | Represents the four possible castling rights. |
| MoveGenerator.java | Generates legal castling and en passant moves. |
| BoardFactory.java | Loads piece placement, castling rights, and en passant information. |
| Fen.java | Loads a game from FEN and initializes the active player. |
| Perft.java | Counts legal move sequences and provides divide output. |
| PerftTest.java | Verifies all eleven published reference counts. |
| SpecialMovesTest.java | Tests additional special-move rules and state restoration. |

One issue that became especially important during implementation was restoring historical state during Undo. Restoring only the pieces would not be sufficient because legal-move generation temporarily applies and reverses moves.

I addressed this by preserving the previous castling rights and en passant target before applying each move.

The original Game.java, King.java, Pawn.java, and graphical interface did not require changes for the main implementation. The existing architecture allowed the new rules to be handled by the model and engine.

The halfmove clock and fullmove number are not tracked by this implementation because they are outside the required scope of M8.

## 4. Requests

I worked on the milestone incrementally. Instead of implementing all the special moves at once, I established the perft baseline, added the necessary board state, implemented castling, implemented en passant, and then added regression tests.

I provided source code, Git output, test results, and screenshots throughout the process.

The following table summarizes the implementation requests and responses. These are reconstructed descriptions rather than verbatim quotations from the original conversation.

| Request | Response |
|---|---|
| Review the M8 requirements and existing engine. | Identified the missing historical state and required entry points. |
| Establish a perft baseline before changing the rules. | Generated Fen.java, Perft.java, and PerftTest.java. |
| Add the necessary state for special moves. | Extended Board and Move and introduced CastlingRight and MoveType. |
| Implement castling while preserving existing behavior. | Added legal kingside and queenside castling generation. |
| Implement en passant. | Added en passant generation using the stored target square. |
| Verify special moves and Undo. | Added ten regression tests in SpecialMovesTest.java. |
| Investigate the original Kiwipete failure. | Used a temporary Git worktree and JShell to compare the previous and corrected implementations. |
| Verify the results independently. | Installed Stockfish 19 and compared the Kiwipete divide output. |
| Review the repository before submission. | Identified and corrected an incorrectly committed empty regression test file. |

After each major implementation change, I ran the test suite and inspected the Git changes before continuing.

### Exact Second-Run Request

For the alternative design comparison, I submitted the following request in a separate ChatGPT conversation:

> Design an alternative implementation of castling rights and en passant for a Java chess engine. Use four boolean castling rights instead of EnumSet, and store the previous double-pawn advance instead of the en passant target square directly. Explain how FEN loading, legal move generation, apply, and Undo would work. Include Java code and discuss the design's advantages and disadvantages.

The response proposed four boolean castling rights, an immutable DoublePawnAdvance record, and an Undo record returned by the apply() method.

I reviewed the alternative without replacing the working implementation.

## 5. The First Red

Before implementing castling or en passant, I ran the original test suite and confirmed that all 83 tests passed.

I then added the FEN loader, perft implementation, and eleven reference tests.

The initial results were:

| Position | Depth | Expected | Actual | Result |
|---|---:|---:|---:|---|
| Starting position | 1 | 20 | 20 | Pass |
| Starting position | 2 | 400 | 400 | Pass |
| Starting position | 3 | 8,902 | 8,902 | Pass |
| Starting position | 4 | 197,281 | 197,281 | Pass |
| Kiwipete | 1 | 48 | 46 | Fail |
| Kiwipete | 2 | 2,039 | 1,865 | Fail |
| Kiwipete | 3 | 97,862 | 86,585 | Fail |
| Position 3 | 1 | 14 | 14 | Pass |
| Position 3 | 2 | 191 | 191 | Pass |
| Position 3 | 3 | 2,812 | 2,810 | Fail |
| Position 3 | 4 | 43,238 | 43,087 | Fail |

The first run produced:

- Tests run: 94
- Failures: 5
- Errors: 0
- Skipped: 0

The starting position already matched all four reference counts. This provided evidence that ordinary move generation was working correctly at the tested depths before introducing the new rules.

Kiwipete and Position 3 exposed the missing special moves.

I committed the failing characterization tests before changing the rules.

**Commit:** ef25c5d

**Commit message:** M8: Add perft characterization tests before special moves

## 6. A Bug Perft Found

### Missing Castling Moves

The first Kiwipete depth-one result was 46, while the published reference value was 48.

After completing the implementation, I reproduced this failure using a temporary Git worktree containing commit 99038a4, which included the historical board state but not the castling move-generation implementation.

This allowed me to investigate the earlier behavior without modifying the completed main branch.

The FEN position was:

```text
r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1
```

I created the temporary worktree using:

```bash
git worktree add --detach /tmp/csc413-m8-before 99038a4
```

I compiled the earlier implementation and used JShell to execute Perft.count() and Perft.divide() at depth one.

```java
import edu.sfsu.csc413.chess.engine.*;

var game = Fen.load("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1");

System.out.println(Perft.count(game, 1));
System.out.println(Perft.divide(game, 1));
```

The earlier implementation produced 46 moves. Neither e1g1 nor e1c1 appeared in the divide output.

I then ran the same commands against the corrected implementation. It produced 48 moves, including both castling moves.

### Independent Stockfish Verification

I installed Stockfish 19 through Homebrew and executed:

```bash
stockfish <<'EOF'
position fen r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1
go perft 1
quit
EOF
```

Stockfish included the following results:

```text
e1g1: 1
e1c1: 1

Nodes searched: 48
```

The comparison was:

| Move or count | Before | Corrected engine | Stockfish 19 |
|---|---:|---:|---:|
| e1g1 | Missing | 1 | 1 |
| e1c1 | Missing | 1 | 1 |
| Other legal moves | 46 | 46 | 46 |
| Total | 46 | 48 | 48 |

All 48 root moves in the corrected implementation matched the Stockfish output.

Because the discrepancy occurred at depth one, it was not necessary to descend further into the move tree. The original Kiwipete position was sufficient to identify the missing moves.

The cause was that MoveGenerator did not generate castling candidates, even though the board already supported castling rights.

The fix was to add castling generation to MoveGenerator.java. The method checks the castling right, king and rook positions, empty squares, and king safety.

The castling implementation was committed as 5db7513.

### Remaining En Passant Differences

After implementing castling, Kiwipete depth one matched the reference count. However, deeper counts were still incorrect.

Kiwipete depth two returned 2,038 instead of 2,039, and Position 3 still returned incorrect counts at depths three and four.

After implementing en passant, these remaining differences disappeared.

### Complete Perft Progression

| Position | Depth | Initial | After Castling | Final | Reference |
|---|---:|---:|---:|---:|---:|
| Start | 1 | 20 | 20 | 20 | 20 |
| Start | 2 | 400 | 400 | 400 | 400 |
| Start | 3 | 8,902 | 8,902 | 8,902 | 8,902 |
| Start | 4 | 197,281 | 197,281 | 197,281 | 197,281 |
| Kiwipete | 1 | 46 | 48 | 48 | 48 |
| Kiwipete | 2 | 1,865 | 2,038 | 2,039 | 2,039 |
| Kiwipete | 3 | 86,585 | 97,766 | 97,862 | 97,862 |
| Position 3 | 1 | 14 | 14 | 14 | 14 |
| Position 3 | 2 | 191 | 191 | 191 | 191 |
| Position 3 | 3 | 2,810 | 2,810 | 2,812 | 2,812 |
| Position 3 | 4 | 43,087 | 43,087 | 43,238 | 43,238 |

All eleven final results matched their published reference values.

## 7. Review

### Review 1: Applying and Undoing Moves

**File:** src/main/java/edu/sfsu/csc413/chess/model/Board.java

**Lines:** 66 and 98

**Methods:** apply() and undo()

These methods handle the actual changes to the board and reverse them when a move is undone.

For castling, both the king and rook must move. For en passant, the captured pawn must be removed from a square other than the destination.

The implementation also saves the castling rights and en passant target before applying a move. Undo restores those values after reversing the piece movement.

I checked this behavior through the additional regression tests for castling Undo, en passant Undo, and repeated perft calculations.

I also manually verified that Undo restored both the king and rook after castling.

**Decision:** Kept the previous-state stack and explicit handling of special moves.

### Review 2: Updating Castling Rights

**File:** src/main/java/edu/sfsu/csc413/chess/model/Board.java

**Line:** 123

**Method:** updateCastlingRights()

This method removes castling rights when a king moves, a rook moves from its original square, or a rook is captured on its original square.

An important detail is that castling rights must not return simply because a king or rook returns to its starting square.

The additional tests verify that rook movement and rook capture remove the appropriate rights and that Undo restores the previous rights.

**Decision:** Kept the EnumSet implementation because it avoids duplicating separate logic for all four castling rights.

### Review 3: En Passant State

**File:** src/main/java/edu/sfsu/csc413/chess/model/Board.java

**Line:** 152

**Method:** updateEnPassantTarget()

This method clears the previous en passant target and sets a new target when a pawn advances two squares.

The target must expire after one move. Otherwise, the engine could allow an en passant capture several turns after the original pawn movement.

I checked the doublePawnAdvanceSetsTarget and enPassantExpiresAfterOneMove regression tests.

The final Position 3 perft counts also matched their reference values.

**Decision:** Kept the target-square representation because it integrates directly with FEN loading.

### Review 4: Castling Move Generation

**File:** src/main/java/edu/sfsu/csc413/chess/engine/MoveGenerator.java

**Line:** 89

**Method:** addCastlingMoves()

This method verifies the castling right, confirms the rook's location and color, and checks whether the path is empty.

It also checks whether the king is currently in check or would cross an attacked square.

The regular legal-move filter verifies the final position after both pieces move.

I checked the behavior using the Kiwipete perft results, the Stockfish comparison, and the regression test that rejects castling through check.

Manual console and Swing testing also confirmed that the king and rook moved to the correct squares.

**Decision:** Kept castling inside MoveGenerator instead of adding special rule logic to the graphical interface.

### Review 5: En Passant Move Generation

**File:** src/main/java/edu/sfsu/csc413/chess/engine/MoveGenerator.java

**Line:** 186

**Method:** addEnPassantMoves()

This method checks the en passant target, the capturing pawn's position, the destination square, and the location and color of the captured pawn.

A potential issue is allowing an en passant capture that exposes the capturing player's king to an enemy rook.

The existing legal-move filter at line 27 temporarily applies the move and checks king safety before accepting it.

I verified the behavior using the enPassantCannotExposeKing regression test and the Position 3 reference counts.

**Decision:** Kept the en passant generation logic and reused the existing legal-move filter.

### Review 6: Regression Test File

During the final Git review, I discovered that the committed SpecialMoveTest.java file contained an empty class instead of the completed regression tests.

The completed tests were present locally, but the correct contents had not been committed.

I renamed the file to SpecialMovesTest.java and ran a clean build to ensure that the results were not coming from previously compiled classes.

The clean build passed all 104 tests.

I committed the complete 237-line test file and removed the old empty class.

**Corrective commit:** 3886d62

**Decision:** Replaced the incorrectly committed file and verified that the complete test file was tracked by Git.

### Manual Console Testing

I launched the console interface using:

```bash
java -cp target/classes edu.sfsu.csc413.chess.Main
```

I played the following sequence:

```text
e2e4
a7a6
e4e5
d7d5
e5d6
c7d6
g1f3
g8f6
f1e2
e7e6
e1g1
undo
quit
```

The en passant capture moved the white pawn to d6 and removed the black pawn from d5.

Castling moved the white king to g1 and the rook to f1.

Undo returned the king to e1 and the rook to h1.

### Manual Swing Testing

I launched the Swing interface using:

```bash
java -cp target/classes edu.sfsu.csc413.chess.Main swing
```

I repeated the special-move sequence using the graphical board.

The interface accepted en passant and castling without requiring modifications to the view.

After castling, the white king occupied g1, the white rook occupied f1, and the move appeared in the move history.

I then clicked Undo.

The white king returned to e1, the rook returned to h1, White's turn was restored, and e1g1 disappeared from the move history.

I captured screenshots of the board after castling and after Undo to verify the results.

| Manual Verification | Result |
|---|---|
| Console en passant | Pass |
| Console castling | Pass |
| Console Undo | Pass |
| Swing en passant | Pass |
| Swing castling | Pass |
| Swing Undo | Pass |
| Move history updates | Pass |
| Turn restoration | Pass |

### Final Automated Test Results

I ran the final clean build using:

```bash
./mvnw clean test
```

The result was:

```text
Tests run: 104, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

| Test Category | Passed |
|---|---:|
| Original tests | 83/83 |
| Reference perft tests | 11/11 |
| Additional special-move regression tests | 10/10 |
| Total | 104/104 |

The clean build completed in 2.599 seconds on December 9, 2026, at approximately 7:36 PM.

The entire PerftTest suite completed in approximately 0.761 seconds, including the depth-four tests.

### Git History

| Commit | Description |
|---|---|
| ef25c5d | Added failing perft characterization tests before changing the rules. |
| 99038a4 | Added historical board state and full FEN loading. |
| 5db7513 | Implemented legal kingside and queenside castling. |
| f8ddf5a | Implemented en passant and passed all reference perft tests. |
| e9b8638 | Initial regression test commit. |
| 3886d62 | Corrected the test filename and committed the complete regression tests. |

## 8. Comparison

Since I completed M8 alone, I used a separate ChatGPT conversation to generate an alternative implementation for comparison.

The second implementation proposed replacing EnumSet with four boolean fields:

```java
private boolean whiteKingSideCastle;
private boolean whiteQueenSideCastle;
private boolean blackKingSideCastle;
private boolean blackQueenSideCastle;
```

Instead of storing the en passant target square directly, it proposed storing an immutable record describing the previous double-pawn advance:

```java
public record DoublePawnAdvance(
    Square from,
    Square to,
    Color color
) {}
```

The target square would be calculated using the midpoint between the pawn's original position and destination.

For Undo, the alternative implementation proposed returning an immutable Undo record from apply(). The record would contain the previous castling rights, previous double-pawn advance, moved and captured pieces, turn, and move counters.

### Design Comparison

| Feature | My Implementation | Second Implementation |
|---|---|---|
| Castling rights | EnumSet of CastlingRight | Four boolean variables |
| En passant | Target Position | DoublePawnAdvance record |
| FEN loading | Loads the target directly | Reconstructs the preceding double-pawn advance |
| Undo | Internal previous-state stack | Immutable Undo record |
| Captured pawn location | Calculated from move coordinates | Available from the previous advance |
| Move counters | Not tracked for M8 | Stored and restored |
| State access | Constant time | Constant time |
| Verification | 104 passing tests | Not compiled or tested |

### Castling Rights

The boolean approach makes individual castling rights straightforward to access and restore. It also avoids accidentally sharing a mutable EnumSet between the current board and a saved state.

However, the boolean implementation requires more repeated conditional logic when checking or removing the four rights.

I prefer the EnumSet approach because CastlingRight already associates each right with a color, a FEN symbol, and a rook position. This allows the engine to use shared logic instead of maintaining several separate conditions.

### En Passant

The DoublePawnAdvance record provides more information about the previous pawn movement. It also provides direct access to the captured pawn's position.

However, FEN stores the target square rather than the entire preceding move. The alternative therefore requires reconstructing the original and destination squares when loading a position.

My implementation stores the same target square that FEN provides. This makes FEN loading simpler and avoids storing information that is not necessary for generating an en passant capture.

### Undo

The alternative Undo record is an interesting approach because it explicitly stores all the information necessary to reverse a move.

However, my engine already had an apply(Move) and undo(Move) architecture. Using an internal previous-state stack allowed me to preserve those method signatures and avoid unnecessary changes to the existing engine.

Both approaches require careful restoration of historical state.

### Final Preference

I would rather maintain my current implementation because it fits the existing project architecture, reduces duplicated conditions, and handles FEN loading directly.

The second implementation is useful as a design alternative, but its Java code uses illustrative class names and method signatures that do not exactly match my repository.

I did not integrate or compile the alternative implementation, so I cannot claim that it passes the same tests or performs better than my current implementation.

My decision is based on compatibility and maintainability rather than an assumed performance advantage.

## Conclusion

M8 extended my chess engine to support legal castling, en passant, and FEN loading with historical game state.

I preserved the original 83 tests and added eleven reference perft tests before implementing the new rules. The initial failures provided a baseline for measuring the changes.

The final implementation passed all eleven reference perft counts and ten additional regression tests, resulting in 104 passing tests.

I also verified the special moves through console and Swing gameplay, checked Undo, and independently compared the Kiwipete divide results against Stockfish 19.

The milestone demonstrated why an engine must preserve more than the current piece locations and why automated characterization tests are useful when extending existing software.

The implementation satisfies the tested requirements without requiring major changes to the existing game controller or graphical interface.