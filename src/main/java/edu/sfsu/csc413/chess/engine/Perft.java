package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Perft {

    private Perft() {
    }

    public static long count(Game game, int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException(
                    "Depth cannot be negative");
        }

        if (depth == 0) {
            return 1;
        }

        List<Move> moves = List.copyOf(game.legalMoves());

        if (depth == 1) {
            return moves.size();
        }

        long total = 0;

        for (Move move : moves) {
            game.play(move);

            try {
                total += count(game, depth - 1);
            } finally {
                game.undoLastMove();
            }
        }

        return total;
    }

    public static Map<String, Long> divide(
            Game game, int depth) {

        if (depth < 1) {
            throw new IllegalArgumentException(
                    "Divide depth must be positive");
        }

        Map<String, Long> results = new LinkedHashMap<>();

        for (Move move : List.copyOf(game.legalMoves())) {
            game.play(move);

            try {
                results.put(
                        move.toString(),
                        count(game, depth - 1));
            } finally {
                game.undoLastMove();
            }
        }

        return results;
    }
}