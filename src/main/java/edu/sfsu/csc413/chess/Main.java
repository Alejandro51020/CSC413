package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.ComputerStrategy;
import edu.sfsu.csc413.chess.engine.RandomStrategy;
import edu.sfsu.csc413.chess.engine.GreedyStrategy;
import javax.swing.JOptionPane;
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

                String mode = args.length > 1
                        ? args[1].toLowerCase(Locale.ROOT)
                        : "human";

                if ("computer".equals(mode)) {
                    String[] choices = {"Easy", "Medium"};
                    int selection = JOptionPane.showOptionDialog(
                            null, "Select computer difficulty",
                            "CSC 413 Chess",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null, choices, choices[0]);

                    if (selection == JOptionPane.CLOSED_OPTION) {
                        return;
                    }

                    mode = selection == 0 ? "easy" : "medium";
                }

                ComputerStrategy strategy = switch (mode) {
                    case "easy" -> new RandomStrategy();
                    case "medium" -> new GreedyStrategy();
                    default -> null;
                };

                GameController controller =
                        new GameController(
                                new Game(),
                                new SwingView(),
                                strategy);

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