package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;

public final class Fen {

    private Fen() {
    }

    public static Game load(String fen) {
        String[] fields = fen.trim().split("\\s+");

        if (fields.length != 6) {
            throw new IllegalArgumentException(
                    "FEN must contain six fields");
        }

        Board board = BoardFactory.fromFen(fields[0]);

        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException(
                    "Invalid side to move: " + fields[1]);
        };

        return new Game(board, sideToMove);
    }
}