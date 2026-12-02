package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class SwingView implements BoardView {

    private static final int SIZE = Position.BOARD_SIZE;
    private static final int SQUARE_SIZE = 70;

    private static final Color LIGHT = new Color(240, 217, 181);
    private static final Color DARK = new Color(181, 136, 99);
    private static final Color SELECTED = new Color(246, 246, 105);

    private final JButton[][] squares = new JButton[SIZE][SIZE];

    private JFrame frame;
    private JLabel statusLabel;
    private JLabel messageLabel;

    private GameController controller;
    private Game currentGame;
    private Position selected;

    private String message = "";

    @Override
    public void start(GameController controller) {
        this.controller = controller;

        frame = new JFrame("CSC 413 Chess");
        frame.setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                controller.handle(new PlayerAction.Quit());
            }
        });

        JPanel boardPanel = new JPanel(
                new GridLayout(SIZE, SIZE));

        for (int row = 0; row < SIZE; row++) {
            for (int file = 0; file < SIZE; file++) {
                Position position =
                        new Position(file, SIZE - 1 - row);

                JButton square = new JButton();

                square.setPreferredSize(
                        new Dimension(SQUARE_SIZE, SQUARE_SIZE));

                square.setFont(
                        new Font("SansSerif", Font.BOLD, 32));

                square.setMargin(new Insets(0, 0, 0, 0));
                square.setFocusPainted(false);
                square.setOpaque(true);
                square.setBorderPainted(false);
                square.setContentAreaFilled(true);

                square.setToolTipText(position.toString());

                square.addActionListener(
                        event -> squareClicked(position));

                squares[row][file] = square;
                boardPanel.add(square);
            }
        }

        statusLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel = new JLabel(message, SwingConstants.CENTER);

        JButton undoButton = new JButton("Undo");

        undoButton.addActionListener(event -> {
            selected = null;
            controller.handle(new PlayerAction.Undo());
        });

        JButton quitButton = new JButton("Quit");

        quitButton.addActionListener(event ->
                controller.handle(new PlayerAction.Quit()));

        JPanel buttons = new JPanel();
        buttons.add(undoButton);
        buttons.add(quitButton);

        JPanel information = new JPanel(
                new GridLayout(3, 1));

        information.add(statusLabel);
        information.add(messageLabel);
        information.add(buttons);

        frame.add(boardPanel, BorderLayout.CENTER);
        frame.add(information, BorderLayout.SOUTH);

        render(controller.game());

        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void squareClicked(Position position) {
        if (currentGame.isGameOver()) {
            return;
        }

        if (selected == null) {
            Piece piece = currentGame.board().pieceAt(position);

            if (piece == null
                    || piece.color() != currentGame.sideToMove()) {

                showMessage("Select one of your pieces.");
                return;
            }

            selected = position;
            showMessage("Selected " + position);
            render(currentGame);
            return;
        }

        if (selected.equals(position)) {
            selected = null;
            showMessage("Selection cleared.");
            render(currentGame);
            return;
        }

        String notation =
                selected.toString() + position.toString();

        selected = null;

        showMessage("");

        controller.handle(new PlayerAction.Move(notation));
    }

    @Override
    public void render(Game game) {
        currentGame = game;

        if (frame == null) {
            return;
        }

        for (int row = 0; row < SIZE; row++) {
            for (int file = 0; file < SIZE; file++) {
                Position position =
                        new Position(file, SIZE - 1 - row);

                JButton square = squares[row][file];

                Piece piece = game.board().pieceAt(position);

                square.setBackground(
                        (row + file) % 2 == 0 ? LIGHT : DARK);

                if (position.equals(selected)) {
                    square.setBackground(SELECTED);
                }

                if (piece == null) {
                    square.setText("");
                } else {
                    square.setText(pieceLabel(piece));
                    square.setForeground(Color.BLACK);
                }
            }
        }

        statusLabel.setText(
                game.sideToMove() + " to move | " + game.status());
    }

    private String pieceLabel(Piece piece) {
        String prefix =
                piece.color()
                        == edu.sfsu.csc413.chess.model.Color.WHITE
                        ? "W" : "B";

        return prefix + piece.type().symbol();
    }

    @Override
    public void showMessage(String message) {
        this.message = message;

        if (messageLabel != null) {
            messageLabel.setText(message);
        }
    }

    @Override
    public PieceType promotionChoice(Game game) {
        return PieceType.QUEEN;
    }

    @Override
    public void close() {
        if (frame != null) {
            if (currentGame != null && currentGame.isGameOver()) {
                JOptionPane.showMessageDialog(
                        frame,
                        message,
                        "Game Over",
                        JOptionPane.INFORMATION_MESSAGE);
            }

            frame.dispose();
        }
    }
}