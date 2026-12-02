package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;

import java.util.Scanner;

public class AnsiView implements BoardView {

    private static final int SIZE = Position.BOARD_SIZE;

    private static final String RESET = "\u001B[0m";
    private static final String LIGHT_SQUARE = "\u001B[47m";
    private static final String DARK_SQUARE = "\u001B[46m";
    private static final String BLACK_TEXT = "\u001B[30m";

    private final Scanner input = new Scanner(System.in);

    @Override
    public void render(Game game) {
        System.out.println();
        System.out.println("  +------------------------+");

        for (int rank = SIZE - 1; rank >= 0; rank--) {
            System.out.print((rank + 1) + " |");

            for (int file = 0; file < SIZE; file++) {
                Position position = new Position(file, rank);

                Piece piece = game.board().pieceAt(position);

                String background =
                        (file + rank) % 2 == 0
                                ? DARK_SQUARE : LIGHT_SQUARE;

                String symbol = piece == null
                        ? " " : String.valueOf(piece.symbol());

                System.out.print(
                        background + BLACK_TEXT
                                + " " + symbol + " " + RESET);
            }

            System.out.println("|");
        }

        System.out.println("  +------------------------+");
        System.out.println("    a  b  c  d  e  f  g  h");

        System.out.println();
        System.out.println(
                game.sideToMove() + " to move | " + game.status());
    }

    @Override
    public void showMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void start(GameController controller) {
        controller.runLoop();
    }

    @Override
    public PlayerAction nextAction(Game game) {
        System.out.print(
                "Your move (e.g. e2e4, undo, moves, quit): ");

        System.out.flush();

        return PlayerAction.parse(
                input.hasNextLine() ? input.nextLine() : "quit");
    }
}