package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

public class AnsiView implements BoardView {

    private static final int SIZE = Position.BOARD_SIZE;

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";

    private static final String LIGHT = "\u001B[107m";
    private static final String DARK = "\u001B[44m";
    private static final String HIGHLIGHT = "\u001B[103m";

    private static final String BLACK_TEXT = "\u001B[30m";
    private static final String WHITE_TEXT = "\u001B[97m";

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

        out.println(
                BOLD + "CSC 413 Chess — ANSI View" + RESET);

        out.println();

        List<Move> history = game.history();

        Move lastMove = history.isEmpty()
                ? null : history.getLast();

        out.println("   +------------------------+");

        for (int rank = SIZE - 1; rank >= 0; rank--) {

            out.print(" " + (rank + 1) + " |");

            for (int file = 0; file < SIZE; file++) {

                Position position =
                        new Position(file, rank);

                out.print(
                        renderSquare(game, position, lastMove));
            }

            out.println("|");
        }

        out.println("   +------------------------+");
        out.println("     a  b  c  d  e  f  g  h");

        out.println();

        out.println(
                BOLD + game.sideToMove()
                        + " to move | "
                        + game.status() + RESET);

        out.println(
                "Moves played: " + history.size());

        if (lastMove != null) {
            out.println("Last move: " + lastMove);
        }

        out.println();
    }

    private String renderSquare(
            Game game,
            Position position,
            Move lastMove) {

        Piece piece = game.board().pieceAt(position);

        boolean dark =
                (position.file() + position.rank()) % 2 == 0;

        boolean highlighted = lastMove != null
                && (lastMove.from().equals(position)
                || lastMove.to().equals(position));

        String background = dark ? DARK : LIGHT;
        String foreground = dark ? WHITE_TEXT : BLACK_TEXT;

        if (highlighted) {
            background = HIGHLIGHT;
            foreground = BLACK_TEXT;
        }

        String symbol = piece == null
                ? " " : String.valueOf(piece.symbol());

        return background
                + foreground
                + BOLD
                + " " + symbol + " "
                + RESET;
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
        out.print(
                "Enter move, undo, moves, or quit: ");

        out.flush();

        return PlayerAction.parse(
                input.hasNextLine()
                        ? input.nextLine()
                        : "quit");
    }
}