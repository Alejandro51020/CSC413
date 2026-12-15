package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.*;
import org.junit.jupiter.api.Test;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ComputerStrategyTest {

    @Test
    void randomAlwaysChoosesLegalMoves() {
        ComputerStrategy strategy =
                new RandomStrategy(new Random(413));

        for (int round = 0; round < 5; round++) {
            Game game = new Game();

            for (int turn = 0;
                 turn < 60 && !game.isGameOver();
                 turn++) {

                Move move = strategy.chooseMove(game)
                        .orElseThrow();

                assertTrue(game.legalMoves().contains(move));
                game.play(move);
            }
        }
    }

    @Test
    void randomDoesNotChangeGame() {
        Game game = new Game();
        String before = game.board().toString();

        new RandomStrategy().chooseMove(game);

        assertEquals(before, game.board().toString());
        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }

    @Test
    void strategiesHandleNoLegalMoves() {
        Game game = Fen.load(
                "7k/6Q1/6K1/8/8/8/8/8 b - - 0 1");

        assertTrue(game.isGameOver());
        assertTrue(new RandomStrategy().chooseMove(game).isEmpty());
        assertTrue(new GreedyStrategy().chooseMove(game).isEmpty());
    }

    @Test
    void greedyPrefersMoreValuableCapture() {
        Game game = Fen.load(
                "4k3/8/8/3q1R2/3P4/8/8/4K3 b - - 0 1");

        Move move = new GreedyStrategy()
                .chooseMove(game).orElseThrow();

        assertTrue(move.isCapture());
        assertEquals(PieceType.ROOK, move.captured().type());
        assertEquals("d5f5", move.toString());
    }

    @Test
    void greedyFindsMateInOne() {
        Game game = Fen.load(
                "8/8/8/8/8/5kq1/8/7K b - - 0 1");

        Move move = new GreedyStrategy()
                .chooseMove(game).orElseThrow();

        game.play(move);

        assertEquals(GameStatus.CHECKMATE, game.status());
    }

    @Test
    void greedyRestoresCompleteState() {
        Game game = Fen.load(
                "r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 1");

        String before = game.board().toString();
        var rights = game.board().castlingRights();
        var target = game.board().enPassantTarget();
        var history = game.history();
        var side = game.sideToMove();

        Move move = new GreedyStrategy()
                .chooseMove(game).orElseThrow();

        assertEquals(before, game.board().toString());
        assertEquals(rights, game.board().castlingRights());
        assertEquals(target, game.board().enPassantTarget());
        assertEquals(history, game.history());
        assertEquals(side, game.sideToMove());
        assertTrue(game.legalMoves().contains(move));
    }
}
