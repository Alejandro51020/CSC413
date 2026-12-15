package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.*;
import edu.sfsu.csc413.chess.model.Color;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ComputerControllerTest {

    private static class TestView implements BoardView {
        public void render(Game game) {}
        public void showMessage(String message) {}
        public void start(GameController controller) {}
    }

    private GameController controller(Game game) {
        return new GameController(
                game,
                new TestView(),
                new RandomStrategy(new Random(413)));
    }

    @Test
    void computerRespondsAutomatically() {
        Game game = new Game();

        controller(game).handle(
                new PlayerAction.Move("e2e4"));

        assertEquals(2, game.history().size());
        assertEquals(Color.WHITE, game.sideToMove());
        assertEquals(Color.BLACK,
                game.history().get(1).moved().color());
    }

    @Test
    void illegalHumanMoveDoesNotTriggerComputer() {
        Game game = new Game();

        controller(game).handle(
                new PlayerAction.Move("e2e5"));

        assertTrue(game.history().isEmpty());
        assertEquals(Color.WHITE, game.sideToMove());
    }

    @Test
    void undoRestoresBothTurns() {
        Game game = new Game();
        String before = game.board().toString();

        GameController controller = controller(game);

        controller.handle(new PlayerAction.Move("e2e4"));
        controller.handle(new PlayerAction.Undo());

        assertEquals(before, game.board().toString());
        assertTrue(game.history().isEmpty());
        assertEquals(Color.WHITE, game.sideToMove());
    }

    @Test
    void humanVersusHumanStillWorks() {
        Game game = new Game();

        GameController controller =
                new GameController(game, new TestView());

        controller.handle(new PlayerAction.Move("e2e4"));

        assertEquals(1, game.history().size());
        assertEquals(Color.BLACK, game.sideToMove());
    }
}
