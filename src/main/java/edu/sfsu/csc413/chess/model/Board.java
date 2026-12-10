package edu.sfsu.csc413.chess.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class Board {

    private final Piece[][] squares =
            new Piece[Position.BOARD_SIZE][Position.BOARD_SIZE];

    private final EnumSet<CastlingRight> castlingRights =
            EnumSet.noneOf(CastlingRight.class);

    private Position enPassantTarget;

    private final Deque<PreviousState> previousStates =
            new ArrayDeque<>();

    private record PreviousState(
            EnumSet<CastlingRight> castlingRights,
            Position enPassantTarget) {
    }

    public Board() {
    }

    public Piece pieceAt(Position position) {
        return squares[position.file()][position.rank()];
    }

    public boolean isEmpty(Position position) {
        return pieceAt(position) == null;
    }

    public void place(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    public Set<CastlingRight> castlingRights() {
        return Set.copyOf(castlingRights);
    }

    public boolean hasCastlingRight(CastlingRight right) {
        return castlingRights.contains(right);
    }

    public void setCastlingRights(
            Set<CastlingRight> rights) {

        castlingRights.clear();
        castlingRights.addAll(rights);
    }

    public Position enPassantTarget() {
        return enPassantTarget;
    }

    public void setEnPassantTarget(Position target) {
        enPassantTarget = target;
    }

    public void apply(Move move) {

        previousStates.push(
                new PreviousState(
                        castlingRights.clone(),
                        enPassantTarget));

        place(move.from(), null);

        if (move.isEnPassant()) {
            place(move.capturedPosition(), null);
        }

        Piece pieceToPlace = move.isPromotion()
                ? createPromoted(
                move.promotesTo(),
                move.moved().color())
                : move.moved();

        place(move.to(), pieceToPlace);

        if (move.isCastling()) {
            Piece rook = pieceAt(move.rookFrom());

            place(move.rookFrom(), null);
            place(move.rookTo(), rook);
        }

        updateCastlingRights(move);
        updateEnPassantTarget(move);
    }

    public void undo(Move move) {

        PreviousState previous = previousStates.pop();

        if (move.isCastling()) {
            Piece rook = pieceAt(move.rookTo());

            place(move.rookTo(), null);
            place(move.rookFrom(), rook);
        }

        place(move.from(), move.moved());

        if (move.isEnPassant()) {
            place(move.to(), null);
            place(move.capturedPosition(), move.captured());
        } else {
            place(move.to(), move.captured());
        }

        setCastlingRights(previous.castlingRights());

        enPassantTarget = previous.enPassantTarget();
    }

    private void updateCastlingRights(Move move) {

        if (move.moved().type() == PieceType.KING) {

            castlingRights.removeIf(
                    right -> right.color()
                            == move.moved().color());
        }

        if (move.moved().type() == PieceType.ROOK) {

            castlingRights.removeIf(
                    right -> right.color()
                            == move.moved().color()
                            && right.rookHome()
                            .equals(move.from()));
        }

        if (move.isCapture()
                && move.captured().type() == PieceType.ROOK) {

            castlingRights.removeIf(
                    right -> right.color()
                            == move.captured().color()
                            && right.rookHome()
                            .equals(move.capturedPosition()));
        }
    }

    private void updateEnPassantTarget(Move move) {

        enPassantTarget = null;

        if (move.moved().type() == PieceType.PAWN
                && Math.abs(
                move.to().rank()
                        - move.from().rank()) == 2) {

            int middleRank =
                    (move.from().rank()
                            + move.to().rank()) / 2;

            enPassantTarget =
                    new Position(
                            move.from().file(),
                            middleRank);
        }
    }

    private Piece createPromoted(
            PieceType type,
            Color color) {

        return switch (type) {
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);

            default -> throw new IllegalArgumentException(
                    "Invalid promotion piece: " + type);
        };
    }

    public List<Position> positionsOf(Color color) {

        List<Position> positions = new ArrayList<>();

        for (int file = 0;
             file < Position.BOARD_SIZE;
             file++) {

            for (int rank = 0;
                 rank < Position.BOARD_SIZE;
                 rank++) {

                Piece piece = squares[file][rank];

                if (piece != null
                        && piece.color() == color) {

                    positions.add(
                            new Position(file, rank));
                }
            }
        }

        return positions;
    }

    public Position kingPosition(Color color) {

        for (Position position : positionsOf(color)) {

            Piece piece = pieceAt(position);

            if (piece != null
                    && piece.type() == PieceType.KING) {

                return position;
            }
        }

        return null;
    }

    @Override
    public String toString() {

        StringBuilder result = new StringBuilder();

        for (int rank = Position.BOARD_SIZE - 1;
             rank >= 0;
             rank--) {

            int emptyCount = 0;

            for (int file = 0;
                 file < Position.BOARD_SIZE;
                 file++) {

                Piece piece = squares[file][rank];

                if (piece == null) {

                    emptyCount++;

                } else {

                    if (emptyCount > 0) {
                        result.append(emptyCount);
                        emptyCount = 0;
                    }

                    result.append(piece.symbol());
                }
            }

            if (emptyCount > 0) {
                result.append(emptyCount);
            }

            if (rank > 0) {
                result.append('/');
            }
        }

        return result.toString();
    }
}