package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public final class RandomStrategy implements ComputerStrategy {

    private final Random random;

    public RandomStrategy() {
        this(new Random());
    }

    public RandomStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Optional<Move> chooseMove(Game game) {
        List<Move> moves = game.legalMoves();

        if (moves.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
                moves.get(random.nextInt(moves.size())));
    }
}
