package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import java.util.Optional;

/**
 * Chooses a legal move without permanently changing the game.
 */
public interface ComputerStrategy {
    Optional<Move> chooseMove(Game game);
}
