package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;

import java.io.PrintStream;
import java.util.Scanner;

public class AnsiView implements BoardView {

    private static final int SIZE = Position.BOARD_SIZE;

    private static final String RESET = "\u001B[0m";
    private static final String LIGHT = "\u001B[47m";
    private static final String DARK = "\u001B[44m";
    private static final String TEXT = "\u001B[30m";
    private static final String BRIGHT_TEXT = "\u001B[97m";

    private final PrintStream out;
    private final Scanner input;

    public AnsiView() {
        this(System.out, new Scanner(System.in));
    }

    public AnsiView(PrintStream out, Scanner input) {
        this.out = out;
        this.input = input;
    }

    @Override
    public void render(Game game) {
        out.println();
        out.println(renderBoard(game));
        out.println(renderStatus(game));
    }

    private String renderBoard(Game game) {
        StringBuilder board = new StringBuilder();

        board.append("  +------------------------+\n");

        for (int rank = SIZE - 1; rank >= 0; rank--) {
            board.append(rank + 1).append(" |");

            for (int file = 0; file < SIZE; file++) {
                Position position = new Position(file, rank);

                board.append(renderSquare(game, position));
            }

            board.append("|\n");
        }

        board.append("  +------------------------+\n");
        board.append("    a  b  c  d  e  f  g  h\n");

        return board.toString();
    }

    private String renderSquare(Game game, Position position) {
        Piece piece = game.board().pieceAt(position);

        boolean dark =
                (position.file() + position.rank()) % 2 == 0;

        String background = dark ? DARK : LIGHT;
        String foreground = dark ? BRIGHT_TEXT : TEXT;

        String symbol = piece == null
                ? " " : String.valueOf(piece.symbol());

        return background
                + foreground
                + " " + symbol + " "
                + RESET;
    }

    private String renderStatus(Game game) {
        return game.sideToMove()
                + " to move | "
                + game.status();
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    @Override
    public void start(GameController controller) {
        controller.runLoop();
    }

    @Override
    public PlayerAction nextAction(Game game) {
        out.print("Your move (e.g. e2e4, undo, moves, quit): ");
        out.flush();

        return PlayerAction.parse(
                input.hasNextLine() ? input.nextLine() : "quit");
    }
}