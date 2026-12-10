package edu.sfsu.csc413.chess.model;

/**
 * A chess move, including captures, promotions,
 * castling and en passant.
 */
public record Move(
        Position from,
        Position to,
        Piece moved,
        Piece captured,
        PieceType promotesTo,
        MoveType type) {

    /**
     * Preserves compatibility with existing moves
     * and tests from earlier milestones.
     */
    public Move(
            Position from,
            Position to,
            Piece moved,
            Piece captured,
            PieceType promotesTo) {

        this(from, to, moved, captured,
                promotesTo, MoveType.NORMAL);
    }

    public static Move quiet(
            Position from,
            Position to,
            Piece moved) {

        return new Move(from, to, moved,
                null, null);
    }

    public static Move capture(
            Position from,
            Position to,
            Piece moved,
            Piece captured) {

        return new Move(from, to, moved,
                captured, null);
    }

    public static Move promotion(
            Position from,
            Position to,
            Piece moved,
            Piece captured,
            PieceType promotesTo) {

        return new Move(from, to, moved,
                captured, promotesTo);
    }

    public static Move castle(
            Position from,
            Position to,
            Piece king) {

        return new Move(
                from,
                to,
                king,
                null,
                null,
                MoveType.CASTLING);
    }

    public static Move enPassant(
            Position from,
            Position to,
            Piece pawn,
            Piece captured) {

        return new Move(
                from,
                to,
                pawn,
                captured,
                null,
                MoveType.EN_PASSANT);
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return promotesTo != null;
    }

    public boolean isCastling() {
        return type == MoveType.CASTLING;
    }

    public boolean isEnPassant() {
        return type == MoveType.EN_PASSANT;
    }

    public Position capturedPosition() {
        if (isEnPassant()) {
            return new Position(to.file(), from.rank());
        }

        return to;
    }

    public Position rookFrom() {
        if (!isCastling()) {
            throw new IllegalStateException(
                    "Not a castling move");
        }

        int file = to.file() > from.file()
                ? Position.BOARD_SIZE - 1
                : 0;

        return new Position(file, from.rank());
    }

    public Position rookTo() {
        if (!isCastling()) {
            throw new IllegalStateException(
                    "Not a castling move");
        }

        int direction = Integer.compare(
                to.file(), from.file());

        return new Position(
                from.file() + direction,
                from.rank());
    }

    @Override
    public String toString() {
        String result = from.toString()
                + to.toString();

        if (isPromotion()) {
            result += Character.toLowerCase(
                    promotesTo.symbol());
        }

        return result;
    }
}