
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.CastlingRight;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SpecialMovesTest {

    private static final String CASTLING =
            "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1";

    private void play(Game game, String notation) {
        game.play(game.findLegalMove(notation)
                .orElseThrow());
    }

    @Test
    void kingsideCastlingAndUndo() {

        Game game = Fen.load(CASTLING);

        String before = game.board().toString();
        var rights = game.board().castlingRights();

        play(game, "e1g1");

        assertEquals(PieceType.KING,
                game.board().pieceAt(
                        Position.parse("g1")).type());

        assertEquals(PieceType.ROOK,
                game.board().pieceAt(
                        Position.parse("f1")).type());

        assertTrue(game.board().isEmpty(
                Position.parse("e1")));

        assertTrue(game.board().isEmpty(
                Position.parse("h1")));

        assertFalse(game.board().hasCastlingRight(
                CastlingRight.WHITE_KINGSIDE));

        assertFalse(game.board().hasCastlingRight(
                CastlingRight.WHITE_QUEENSIDE));

        game.undoLastMove();

        assertEquals(before, game.board().toString());
        assertEquals(rights, game.board().castlingRights());
        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }

    @Test
    void queensideCastlingAndUndo() {

        Game game = Fen.load(CASTLING);

        String before = game.board().toString();

        play(game, "e1c1");

        assertEquals(PieceType.KING,
                game.board().pieceAt(
                        Position.parse("c1")).type());

        assertEquals(PieceType.ROOK,
                game.board().pieceAt(
                        Position.parse("d1")).type());

        game.undoLastMove();

        assertEquals(before, game.board().toString());
    }

    @Test
    void cannotCastleThroughCheck() {

        Game game = Fen.load(
                "4kr2/8/8/8/8/8/8/4K2R w K - 0 1");

        assertTrue(
                game.findLegalMove("e1g1").isEmpty());
    }

    @Test
    void rookMovementRemovesCastlingRight() {

        Game game = Fen.load(CASTLING);

        play(game, "h1h2");

        assertFalse(game.board().hasCastlingRight(
                CastlingRight.WHITE_KINGSIDE));

        assertTrue(game.board().hasCastlingRight(
                CastlingRight.WHITE_QUEENSIDE));

        game.undoLastMove();

        assertTrue(game.board().hasCastlingRight(
                CastlingRight.WHITE_KINGSIDE));
    }

    @Test
    void capturingRookRemovesCastlingRight() {

        Game game = Fen.load(CASTLING);

        play(game, "a1a8");

        assertFalse(game.board().hasCastlingRight(
                CastlingRight.WHITE_QUEENSIDE));

        assertFalse(game.board().hasCastlingRight(
                CastlingRight.BLACK_QUEENSIDE));

        game.undoLastMove();

        assertEquals(
                Set.of(CastlingRight.values()),
                game.board().castlingRights());
    }

    @Test
    void enPassantCaptureAndUndo() {

        Game game = Fen.load(
                "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");

        String before = game.board().toString();

        Move move = game.findLegalMove("e5d6")
                .orElseThrow();

        assertTrue(move.isEnPassant());

        game.play(move);

        assertTrue(game.board().isEmpty(
                Position.parse("d5")));

        assertTrue(game.board().isEmpty(
                Position.parse("e5")));

        assertEquals(Color.WHITE,
                game.board().pieceAt(
                        Position.parse("d6")).color());

        assertNull(game.board().enPassantTarget());

        game.undoLastMove();

        assertEquals(before, game.board().toString());

        assertEquals(Position.parse("d6"),
                game.board().enPassantTarget());

        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }

    @Test
    void enPassantExpiresAfterOneMove() {

        Game game = Fen.load(
                "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");

        play(game, "e1f1");

        assertNull(game.board().enPassantTarget());

        game.undoLastMove();

        assertEquals(Position.parse("d6"),
                game.board().enPassantTarget());
    }

    @Test
    void enPassantCannotExposeKing() {

        Game game = Fen.load(
                "4k3/8/8/r4pPK/8/8/8/8 w - f6 0 1");

        assertTrue(
                game.findLegalMove("g5f6").isEmpty());
    }

    @Test
    void doublePawnAdvanceSetsTarget() {

        Game game = new Game();

        play(game, "e2e4");

        assertEquals(Position.parse("e3"),
                game.board().enPassantTarget());

        game.undoLastMove();

        assertNull(game.board().enPassantTarget());
    }

    @Test
    void perftRestoresSpecialMoveState() {

        Game game = Fen.load(
                "r3k2r/8/8/3pP3/8/8/8/R3K2R"
                        + " w KQkq d6 0 1");

        String before = game.board().toString();
        var rights = game.board().castlingRights();
        var target = game.board().enPassantTarget();
        var side = game.sideToMove();
        var history = game.history();

        long first = Perft.count(game, 3);
        long second = Perft.count(game, 3);

        assertEquals(first, second);
        assertEquals(before, game.board().toString());
        assertEquals(rights, game.board().castlingRights());
        assertEquals(target, game.board().enPassantTarget());
        assertEquals(side, game.sideToMove());
        assertEquals(history, game.history());
    }
}
