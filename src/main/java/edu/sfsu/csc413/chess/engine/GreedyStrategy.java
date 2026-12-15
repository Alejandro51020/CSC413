package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.List;
import java.util.Optional;

public final class GreedyStrategy implements ComputerStrategy {

    @Override
    public Optional<Move> chooseMove(Game game) {
        List<Move> legalMoves = game.legalMoves();

        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        for (Move move : legalMoves) {
            game.play(move);

            boolean checkmate;
            try {
                checkmate = game.status() == GameStatus.CHECKMATE;
            } finally {
                game.undoLastMove();
            }

            if (checkmate) {
                return Optional.of(move);
            }

            int score = captureScore(move);

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return Optional.ofNullable(bestMove);
    }

    private int captureScore(Move move) {
        int score = move.isCapture()
                ? pieceValue(move.captured().type())
                : 0;

        if (move.isPromotion()) {
            score += pieceValue(move.promotesTo())
                    - pieceValue(PieceType.PAWN);
        }

        return score;
    }

    private int pieceValue(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            case KING -> 0;
        };
    }
}
