package edu.sfsu.csc413.chess.model;

public enum CastlingRight {

    WHITE_KINGSIDE('K', Color.WHITE, "h1"),
    WHITE_QUEENSIDE('Q', Color.WHITE, "a1"),
    BLACK_KINGSIDE('k', Color.BLACK, "h8"),
    BLACK_QUEENSIDE('q', Color.BLACK, "a8");

    private final char symbol;
    private final Color color;
    private final Position rookHome;

    CastlingRight(
            char symbol,
            Color color,
            String rookHome) {

        this.symbol = symbol;
        this.color = color;
        this.rookHome = Position.parse(rookHome);
    }

    public char symbol() {
        return symbol;
    }

    public Color color() {
        return color;
    }

    public Position rookHome() {
        return rookHome;
    }

    public static CastlingRight fromSymbol(char symbol) {
        for (CastlingRight right : values()) {
            if (right.symbol == symbol) {
                return right;
            }
        }

        throw new IllegalArgumentException(
                "Invalid castling right: " + symbol);
    }
}