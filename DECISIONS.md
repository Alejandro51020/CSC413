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