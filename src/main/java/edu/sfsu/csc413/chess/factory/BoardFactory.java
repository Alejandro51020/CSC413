package edu.sfsu.csc413.chess.factory;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.CastlingRight;
import edu.sfsu.csc413.chess.model.Position;

import java.util.EnumSet;

public final class BoardFactory {

    public static final String START_FEN =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR"
                    + " w KQkq - 0 1";

    private BoardFactory() {
    }

    public static Board standard() {
        return fromFen(START_FEN);
    }

    public static Board empty() {
        return new Board();
    }

    /**
     * Loads piece placement and, when supplied,
     * castling rights and en passant state.
     */
    public static Board fromFen(String fen) {

        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException(
                    "FEN is empty");
        }

        String[] fields = fen.trim().split("\\s+");

        String[] ranks = fields[0].split("/");

        if (ranks.length != Position.BOARD_SIZE) {
            throw new IllegalArgumentException(
                    "FEN needs eight ranks");
        }

        Board board = new Board();

        for (int i = 0; i < ranks.length; i++) {

            int rank = Position.BOARD_SIZE - 1 - i;
            int file = 0;

            for (char symbol : ranks[i].toCharArray()) {

                if (symbol >= '1' && symbol <= '8') {

                    file += symbol - '0';

                } else {

                    if (file >= Position.BOARD_SIZE) {
                        throw new IllegalArgumentException(
                                "Too many squares in FEN rank");
                    }

                    board.place(
                            new Position(file, rank),
                            PieceFactory.fromSymbol(symbol));

                    file++;
                }
            }

            if (file != Position.BOARD_SIZE) {
                throw new IllegalArgumentException(
                        "FEN rank does not fill eight squares");
            }
        }

        EnumSet<CastlingRight> rights =
                EnumSet.noneOf(CastlingRight.class);

        if (fields.length >= 3
                && !fields[2].equals("-")) {

            for (char symbol : fields[2].toCharArray()) {
                rights.add(
                        CastlingRight.fromSymbol(symbol));
            }
        }

        board.setCastlingRights(rights);

        if (fields.length >= 4
                && !fields[3].equals("-")) {

            Position target = Position.parse(fields[3]);

            if (target.rank() != 2
                    && target.rank() != 5) {

                throw new IllegalArgumentException(
                        "Invalid en passant target");
            }

            board.setEnPassantTarget(target);
        }

        return board;
    }
}