package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.view.AnsiView;
import edu.sfsu.csc413.chess.view.BoardView;
import edu.sfsu.csc413.chess.view.ConsoleView;
import edu.sfsu.csc413.chess.view.EmojiView;
import edu.sfsu.csc413.chess.view.GameController;
import edu.sfsu.csc413.chess.view.SwingView;

import javax.swing.SwingUtilities;
import java.util.Locale;

/**
 * Entry point for the chess application.
 */
public final class Main {

    public static void main(String[] args) {

        String option = args.length > 0
                ? args[0].toLowerCase(Locale.ROOT)
                : "console";

        if ("swing".equals(option)) {

            SwingUtilities.invokeLater(() -> {

                GameController controller =
                        new GameController(
                                new Game(),
                                new SwingView());

                controller.start();
            });

        } else {

            BoardView view = switch (option) {

                case "ansi" -> new AnsiView();
                case "emoji" -> new EmojiView();
                default -> new ConsoleView();
            };

            GameController controller =
                    new GameController(new Game(), view);

            controller.start();
        }
    }

    private Main() {
    }
}