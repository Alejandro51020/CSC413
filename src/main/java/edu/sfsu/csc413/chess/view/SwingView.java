package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class SwingView implements BoardView {

    private static final int SIZE = Position.BOARD_SIZE;
    private static final int CELL_SIZE = 64;

    private static final Color LIGHT_SQUARE =
            new Color(238, 238, 210);

    private static final Color DARK_SQUARE =
            new Color(118, 150, 86);

    private static final Color SELECTED_SQUARE =
            new Color(246, 246, 105);

    private final JLabel[][] squares =
            new JLabel[SIZE][SIZE];

    private JFrame frame;
    private JLabel statusLabel;
    private JLabel messageLabel;

    private GameController controller;
    private Game game;
    private Position selected;
    private String message = "";

    @Override
    public void start(GameController controller) {
        this.controller = controller;
        this.game = controller.game();

        createWindow();

        frame.add(createBoard(), BorderLayout.CENTER);
        frame.add(createControls(), BorderLayout.SOUTH);

        render(game);

        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void createWindow() {
        frame = new JFrame("CSC 413 Chess");

        frame.setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                controller.handle(new PlayerAction.Quit());
            }
        });
    }

    private JPanel createBoard() {
        JPanel board = new JPanel(
                new GridLayout(SIZE + 1, SIZE + 1));

        for (int row = 0; row < SIZE; row++) {
            int rank = SIZE - 1 - row;

            board.add(createCoordinate(
                    String.valueOf(rank + 1)));

            for (int file = 0; file < SIZE; file++) {
                Position position =
                        new Position(file, rank);

                JLabel square = createSquare(position);

                squares[rank][file] = square;

                board.add(square);
            }
        }

        board.add(createCoordinate(""));

        for (int file = 0; file < SIZE; file++) {
            board.add(createCoordinate(
                    String.valueOf((char) ('a' + file))));
        }

        return board;
    }

    private JLabel createCoordinate(String text) {
        JLabel label =
                new JLabel(text, SwingConstants.CENTER);

        label.setPreferredSize(
                new Dimension(CELL_SIZE, CELL_SIZE));

        label.setFont(
                new Font("SansSerif", Font.BOLD, 16));

        return label;
    }

    private JLabel createSquare(Position position) {
        JLabel square =
                new JLabel("", SwingConstants.CENTER);

        square.setPreferredSize(
                new Dimension(CELL_SIZE, CELL_SIZE));

        square.setFont(
                new Font("Serif", Font.PLAIN, 42));

        square.setForeground(Color.BLACK);
        square.setOpaque(true);
        square.setBackground(squareColor(position));
        square.setToolTipText(position.toString());

        square.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        square.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                handleSquareClick(position);
            }
        });

        return square;
    }

    private JPanel createControls() {
        JPanel controls = new JPanel(
                new GridLayout(3, 1));

        statusLabel =
                new JLabel("", SwingConstants.CENTER);

        messageLabel =
                new JLabel(message, SwingConstants.CENTER);

        JButton undo = new JButton("Undo");
        JButton quit = new JButton("Quit");

        undo.addActionListener(event -> {
            selected = null;
            showMessage("");
            controller.handle(new PlayerAction.Undo());
        });

        quit.addActionListener(event ->
                controller.handle(new PlayerAction.Quit()));

        JPanel buttons = new JPanel();

        buttons.add(undo);
        buttons.add(quit);

        controls.add(statusLabel);
        controls.add(messageLabel);
        controls.add(buttons);

        return controls;
    }

    private void handleSquareClick(Position position) {
        if (game.isGameOver()) {
            return;
        }

        if (selected == null) {
            selectSquare(position);
            return;
        }

        if (selected.equals(position)) {
            selected = null;
            showMessage("Selection cleared.");
            render(game);
            return;
        }

        submitMove(position);
    }

    private void selectSquare(Position position) {
        Piece piece = game.board().pieceAt(position);

        if (piece == null
                || piece.color() != game.sideToMove()) {

            showMessage("Select one of your pieces.");
            return;
        }

        selected = position;

        showMessage("Selected " + position);
        render(game);
    }

    private void submitMove(Position destination) {
        Position source = selected;

        String notation =
                source.toString() + destination.toString();

        boolean promotion = game.legalMoves().stream()
                .anyMatch(move ->
                        move.from().equals(source)
                                && move.to().equals(destination)
                                && move.isPromotion());

        if (promotion) {
            PieceType choice = promotionChoice(game);

            notation +=
                    Character.toLowerCase(choice.symbol());
        }

        selected = null;

        showMessage("");

        controller.handle(new PlayerAction.Move(notation));
    }

    @Override
    public void render(Game game) {
        this.game = game;

        if (frame == null) {
            return;
        }

        for (int rank = 0; rank < SIZE; rank++) {
            for (int file = 0; file < SIZE; file++) {
                Position position =
                        new Position(file, rank);

                renderSquare(position);
            }
        }

        statusLabel.setText(
                game.sideToMove()
                        + " to move | "
                        + game.status());
    }

    private void renderSquare(Position position) {
        JLabel square =
                squares[position.rank()][position.file()];

        Piece piece = game.board().pieceAt(position);

        square.setBackground(
                position.equals(selected)
                        ? SELECTED_SQUARE
                        : squareColor(position));

        square.setText(
                piece == null ? "" : pieceGlyph(piece));
    }

    private Color squareColor(Position position) {
        return (position.file() + position.rank()) % 2 == 0
                ? DARK_SQUARE : LIGHT_SQUARE;
    }

    private String pieceGlyph(Piece piece) {
        boolean white =
                piece.color()
                        == edu.sfsu.csc413.chess.model.Color.WHITE;

        return switch (piece.type()) {
            case KING -> white ? "♔" : "♚";
            case QUEEN -> white ? "♕" : "♛";
            case ROOK -> white ? "♖" : "♜";
            case BISHOP -> white ? "♗" : "♝";
            case KNIGHT -> white ? "♘" : "♞";
            case PAWN -> white ? "♙" : "♟";
        };
    }

    @Override
    public PieceType promotionChoice(Game game) {
        PieceType[] choices = {
                PieceType.QUEEN,
                PieceType.ROOK,
                PieceType.BISHOP,
                PieceType.KNIGHT
        };

        Object choice = JOptionPane.showInputDialog(
                frame,
                "Choose a promotion piece:",
                "Pawn Promotion",
                JOptionPane.QUESTION_MESSAGE,
                null,
                choices,
                PieceType.QUEEN);

        return choice instanceof PieceType type
                ? type : PieceType.QUEEN;
    }

    @Override
    public void showMessage(String message) {
        this.message = message;

        if (messageLabel != null) {
            messageLabel.setText(message);
        }
    }

    @Override
    public void close() {
        if (frame == null) {
            return;
        }

        if (game != null && game.isGameOver()) {
            JOptionPane.showMessageDialog(
                    frame,
                    message,
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        frame.dispose();
    }
}