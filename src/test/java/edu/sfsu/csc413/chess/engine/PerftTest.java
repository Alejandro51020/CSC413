package edu.sfsu.csc413.chess.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerftTest {

    private static final String START =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR"
                    + " w KQkq - 0 1";

    private static final String KIWIPETE =
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R"
                    + " w KQkq - 0 1";

    private static final String POSITION_3 =
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8"
                    + " w - - 0 1";

    private void verify(
            String fen,
            int depth,
            long expected) {

        Game game = Fen.load(fen);

        String originalBoard = game.board().toString();
        var originalSide = game.sideToMove();
        var originalHistory = game.history();

        long actual = Perft.count(game, depth);

        System.out.printf(
                "Depth %d: expected=%d, actual=%d%n",
                depth, expected, actual);

        assertEquals(
                originalBoard,
                game.board().toString(),
                "Perft must restore the board");

        assertEquals(
                originalSide,
                game.sideToMove(),
                "Perft must restore the side to move");

        assertEquals(
                originalHistory,
                game.history(),
                "Perft must restore move history");

        assertEquals(expected, actual);
    }

    @Test
    void startDepth1() {
        verify(START, 1, 20);
    }

    @Test
    void startDepth2() {
        verify(START, 2, 400);
    }

    @Test
    void startDepth3() {
        verify(START, 3, 8902);
    }

    @Test
    void startDepth4() {
        verify(START, 4, 197281);
    }

    @Test
    void kiwipeteDepth1() {
        verify(KIWIPETE, 1, 48);
    }

    @Test
    void kiwipeteDepth2() {
        verify(KIWIPETE, 2, 2039);
    }

    @Test
    void kiwipeteDepth3() {
        verify(KIWIPETE, 3, 97862);
    }

    @Test
    void position3Depth1() {
        verify(POSITION_3, 1, 14);
    }

    @Test
    void position3Depth2() {
        verify(POSITION_3, 2, 191);
    }

    @Test
    void position3Depth3() {
        verify(POSITION_3, 3, 2812);
    }

    @Test
    void position3Depth4() {
        verify(POSITION_3, 4, 43238);
    }
}