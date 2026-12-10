
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.CastlingRight;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates moves and determines the status
 * of a chess position.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Returns every legal move for the given color.
     */
    public static List<Move> legalMoves(
            Board board,
            Color color) {

        List<Move> legalMoves = new ArrayList<>();

        for (Move move : pseudoLegalMoves(board, color)) {

            board.apply(move);

            boolean kingIsSafe;

            try {
                kingIsSafe = !isInCheck(board, color);
            } finally {
                board.undo(move);
            }

            if (kingIsSafe) {
                legalMoves.add(move);
            }
        }

        return legalMoves;
    }

    /**
     * Generates ordinary moves, castling,
     * and en passant candidates.
     */
    static List<Move> pseudoLegalMoves(
            Board board,
            Color color) {

        List<Move> moves = new ArrayList<>();

        for (Position position : board.positionsOf(color)) {

            Piece piece = board.pieceAt(position);

            moves.addAll(
                    piece.pseudoLegalMoves(board, position));

            if (piece.type() == PieceType.KING) {

                addCastlingMoves(
                        board, color, position, piece, moves);

            } else if (piece.type() == PieceType.PAWN) {

                addEnPassantMoves(
                        board, color, position, piece, moves);
            }
        }

        return moves;
    }

    /**
     * Adds castling moves when the rights, path,
     * rook placement and king safety permit them.
     */
    private static void addCastlingMoves(
            Board board,
            Color color,
            Position kingPosition,
            Piece king,
            List<Move> moves) {

        Position kingHome = Position.parse(
                color == Color.WHITE ? "e1" : "e8");

        if (!kingPosition.equals(kingHome)) {
            return;
        }

        if (isInCheck(board, color)) {
            return;
        }

        for (CastlingRight right : CastlingRight.values()) {

            if (right.color() != color
                    || !board.hasCastlingRight(right)) {
                continue;
            }

            Position rookHome = right.rookHome();

            Piece rook = board.pieceAt(rookHome);

            if (rook == null
                    || rook.type() != PieceType.ROOK
                    || rook.color() != color) {
                continue;
            }

            int direction = Integer.compare(
                    rookHome.file(),
                    kingHome.file());

            boolean pathClear = true;

            for (int file = kingHome.file() + direction;
                 file != rookHome.file();
                 file += direction) {

                Position between = new Position(
                        file, kingHome.rank());

                if (!board.isEmpty(between)) {
                    pathClear = false;
                    break;
                }
            }

            if (!pathClear) {
                continue;
            }

            Position crossed = kingHome.offsetOrNull(
                    direction, 0);

            Position destination = kingHome.offsetOrNull(
                    2 * direction, 0);

            if (crossed == null || destination == null) {
                continue;
            }

            Move crossing = Move.quiet(
                    kingHome, crossed, king);

            board.apply(crossing);

            boolean crossingSafe;

            try {
                crossingSafe = !isInCheck(board, color);
            } finally {
                board.undo(crossing);
            }

            if (!crossingSafe) {
                continue;
            }

            // The legal-move filter checks the final
            // position after both pieces have moved.
            moves.add(
                    Move.castle(
                            kingHome, destination, king));
        }
    }

    /**
     * Adds an en passant capture when the opponent's
     * previous double pawn advance permits it.
     */
    private static void addEnPassantMoves(
            Board board,
            Color color,
            Position from,
            Piece pawn,
            List<Move> moves) {

        Position target = board.enPassantTarget();

        if (target == null || !board.isEmpty(target)) {
            return;
        }

        int direction = color.pawnDirection();

        // The capturing pawn must be on its fifth rank.
        int requiredRank = color.pawnStartRank()
                + 3 * direction;

        if (from.rank() != requiredRank) {
            return;
        }

        // The target must be one square diagonally ahead.
        if (target.rank() != from.rank() + direction
                || Math.abs(target.file() - from.file()) != 1) {
            return;
        }

        // The captured pawn is beside the moving pawn,
        // rather than on the destination square.
        Position capturedPosition = new Position(
                target.file(), from.rank());

        Piece captured = board.pieceAt(capturedPosition);

        if (captured == null
                || captured.type() != PieceType.PAWN
                || captured.color() != color.opposite()) {
            return;
        }

        moves.add(
                Move.enPassant(
                        from,
                        target,
                        pawn,
                        captured));
    }

    /**
     * Returns whether a square is attacked by the
     * specified color.
     */
    public static boolean isAttacked(
            Board board,
            Position target,
            Color attacker) {

        for (Position position : board.positionsOf(attacker)) {

            Piece piece = board.pieceAt(position);

            if (piece.attacks(board, position, target)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns whether the given color is in check.
     */
    public static boolean isInCheck(
            Board board,
            Color color) {

        Position kingPosition = board.kingPosition(color);

        if (kingPosition == null) {
            return false;
        }

        return isAttacked(
                board,
                kingPosition,
                color.opposite());
    }

    /**
     * Determines the current game status.
     */
    public static GameStatus status(
            Board board,
            Color sideToMove) {

        boolean inCheck = isInCheck(board, sideToMove);

        boolean hasLegalMove =
                !legalMoves(board, sideToMove).isEmpty();

        if (inCheck && !hasLegalMove) {
            return GameStatus.CHECKMATE;
        }

        if (!inCheck && !hasLegalMove) {
            return GameStatus.STALEMATE;
        }

        if (inCheck) {
            return GameStatus.CHECK;
        }

        return GameStatus.IN_PROGRESS;
    }
}
