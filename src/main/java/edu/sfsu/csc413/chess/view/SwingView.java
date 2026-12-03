package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class SwingView implements BoardView {

    private static final int SIZE = Position.BOARD_SIZE;
    private static final int CELL_SIZE = 64;

    private static final Color BACKGROUND =
            new Color(32, 37, 46);

    private static final Color PANEL =
            new Color(48, 57, 70);

    private static final Color LIGHT =
            new Color(238, 238, 210);

    private static final Color DARK =
            new Color(118, 150, 86);

    private static final Color SELECTED =
            new Color(232, 199, 102);

    private static final Color LEGAL =
            new Color(155, 201, 164);

    private static final Color LAST_MOVE =
            new Color(203, 213, 126);

    private static final Color TEXT =
            new Color(240, 244, 248);

    private final JLabel[][] squares =
            new JLabel[SIZE][SIZE];

    private final Set<Position> legalTargets =
            new HashSet<>();

    private JFrame frame;
    private JLabel statusLabel;
    private JTextArea messageArea;
    private JTextArea historyArea;

    private GameController controller;
    private Game game;

    private Position selected;
    private String message = "";

    @Override
    public void start(GameController controller) {
        this.controller = controller;
        this.game = controller.game();

        frame = new JFrame("CSC 413 Chess");

        frame.setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                confirmQuit();
            }
        });

        JPanel content = new JPanel(
                new BorderLayout(12, 12));

        content.setBackground(BACKGROUND);
        content.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 16, 16, 16));

        content.add(createHeader(), BorderLayout.NORTH);
        content.add(createBoard(), BorderLayout.CENTER);
        content.add(createHistory(), BorderLayout.EAST);
        content.add(createControls(), BorderLayout.SOUTH);

        frame.setContentPane(content);

        render(game);

        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(
                new BorderLayout());

        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("CSC 413 Chess");

        title.setForeground(TEXT);
        title.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        statusLabel = new JLabel();

        statusLabel.setForeground(TEXT);
        statusLabel.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        header.add(title, BorderLayout.WEST);
        header.add(statusLabel, BorderLayout.EAST);

        return header;
    }

    private JPanel createBoard() {
        JPanel board = new JPanel(
                new GridLayout(SIZE + 1, SIZE + 1));

        board.setBackground(BACKGROUND);

        for (int rank = SIZE - 1; rank >= 0; rank--) {

            board.add(createCoordinate(
                    String.valueOf(rank + 1)));

            for (int file = 0; file < SIZE; file++) {

                Position position =
                        new Position(file, rank);

                JLabel square =
                        createSquare(position);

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

        label.setForeground(TEXT);
        label.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        return label;
    }

    private JLabel createSquare(Position position) {
        JLabel square =
                new JLabel("", SwingConstants.CENTER);

        square.setPreferredSize(
                new Dimension(CELL_SIZE, CELL_SIZE));

        square.setOpaque(true);
        square.setBackground(baseColor(position));

        square.setFont(
                new Font("Serif", Font.PLAIN, 48));

        square.setForeground(Color.BLACK);

        square.setToolTipText(position.toString());

        square.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        square.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                handleClick(position);
            }
        });

        return square;
    }

    private JPanel createHistory() {
        JPanel sidebar = new JPanel(
                new BorderLayout(8, 8));

        sidebar.setBackground(PANEL);

        sidebar.setPreferredSize(
                new Dimension(180, CELL_SIZE * SIZE));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 12, 12, 12));

        JLabel heading =
                new JLabel("Move History");

        heading.setForeground(TEXT);

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 16));

        historyArea = new JTextArea();

        historyArea.setEditable(false);
        historyArea.setBackground(PANEL);
        historyArea.setForeground(TEXT);

        historyArea.setFont(
                new Font("Monospaced", Font.PLAIN, 14));

        JScrollPane scroll =
                new JScrollPane(historyArea);

        scroll.setBorder(
                BorderFactory.createEmptyBorder());

        sidebar.add(heading, BorderLayout.NORTH);
        sidebar.add(scroll, BorderLayout.CENTER);

        return sidebar;
    }

    private JPanel createControls() {
        JPanel controls = new JPanel(
                new BorderLayout(8, 8));

        controls.setBackground(BACKGROUND);

        messageArea = new JTextArea(message, 3, 30);

        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBackground(PANEL);
        messageArea.setForeground(TEXT);

        messageArea.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        messageArea.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 8, 8, 8));

        JScrollPane messageScroll =
                new JScrollPane(messageArea);

        messageScroll.setBorder(
                BorderFactory.createEmptyBorder());

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        buttons.setBackground(BACKGROUND);

        JButton undo = new JButton("Undo");
        JButton moves = new JButton("Legal Moves");
        JButton quit = new JButton("Quit");

        undo.addActionListener(event -> {
            clearSelection();
            showMessage("");
            controller.handle(new PlayerAction.Undo());
        });

        moves.addActionListener(event ->
                controller.handle(
                        new PlayerAction.ShowMoves()));

        quit.addActionListener(event -> confirmQuit());

        buttons.add(undo);
        buttons.add(moves);
        buttons.add(quit);

        controls.add(messageScroll, BorderLayout.CENTER);
        controls.add(buttons, BorderLayout.SOUTH);

        return controls;
    }

    private void confirmQuit() {
        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to quit the game?",
                "Confirm Quit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            controller.handle(new PlayerAction.Quit());
        }
    }

    private void handleClick(Position position) {
        if (game.isGameOver()) {
            return;
        }

        if (selected == null) {
            selectPiece(position);
            return;
        }

        if (selected.equals(position)) {
            clearSelection();
            showMessage("Selection cleared.");
            render(game);
            return;
        }

        Piece piece = game.board().pieceAt(position);

        if (piece != null
                && piece.color() == game.sideToMove()) {

            selectPiece(position);
            return;
        }

        submitMove(position);
    }

    private void selectPiece(Position position) {
        Piece piece = game.board().pieceAt(position);

        if (piece == null
                || piece.color() != game.sideToMove()) {

            showMessage("Select one of your pieces.");
            return;
        }

        selected = position;

        legalTargets.clear();

        for (Move move : game.legalMoves()) {

            if (move.from().equals(position)) {
                legalTargets.add(move.to());
            }
        }

        showMessage(
                "Selected " + position
                        + " — choose a destination.");

        render(game);
    }

    private void clearSelection() {
        selected = null;
        legalTargets.clear();
    }

    private void submitMove(Position destination) {
        Position source = selected;

        String notation =
                source.toString() + destination.toString();

        List<PieceType> promotionOptions =
                game.legalMoves().stream()
                        .filter(move ->
                                move.from().equals(source)
                                        && move.to().equals(destination)
                                        && move.isPromotion())
                        .map(Move::promotesTo)
                        .distinct()
                        .toList();

        if (!promotionOptions.isEmpty()) {

            PieceType choice =
                    choosePromotion(promotionOptions);

            if (choice == null) {
                showMessage("Promotion cancelled.");
                return;
            }

            notation += Character.toLowerCase(
                    choice.symbol());
        }

        clearSelection();

        showMessage("");

        controller.handle(
                new PlayerAction.Move(notation));
    }

    private PieceType choosePromotion(
            List<PieceType> options) {

        Object choice = JOptionPane.showInputDialog(
                frame,
                "Choose a promotion piece:",
                "Pawn Promotion",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options.toArray(new PieceType[0]),
                options.contains(PieceType.QUEEN)
                        ? PieceType.QUEEN
                        : options.getFirst());

        return choice instanceof PieceType type
                ? type : null;
    }

    @Override
    public void render(Game game) {
        this.game = game;

        if (frame == null) {
            return;
        }

        List<Move> history = game.history();

        Move lastMove = history.isEmpty()
                ? null : history.getLast();

        for (int rank = 0; rank < SIZE; rank++) {

            for (int file = 0; file < SIZE; file++) {

                Position position =
                        new Position(file, rank);

                renderSquare(position, lastMove);
            }
        }

        statusLabel.setText(
                game.sideToMove()
                        + " | "
                        + game.status());

        updateHistory(history);
    }

    private void renderSquare(
            Position position, Move lastMove) {

        JLabel square =
                squares[position.rank()][position.file()];

        Piece piece = game.board().pieceAt(position);

        Color background = baseColor(position);

        if (lastMove != null
                && (lastMove.from().equals(position)
                || lastMove.to().equals(position))) {

            background = LAST_MOVE;
        }

        if (legalTargets.contains(position)) {
            background = LEGAL;
        }

        if (position.equals(selected)) {
            background = SELECTED;
        }

        square.setBackground(background);

        if (piece == null) {

            square.setText(
                    legalTargets.contains(position)
                            ? "•" : "");

            square.setForeground(
                    new Color(45, 96, 65));

        } else {

            square.setText(pieceGlyph(piece));
            square.setForeground(Color.BLACK);
        }
    }

    private void updateHistory(List<Move> history) {
        StringBuilder text = new StringBuilder();

        if (history.isEmpty()) {
            text.append("No moves yet.");
        }

        for (int index = 0; index < history.size(); index++) {

            if (index % 2 == 0) {

                text.append(index / 2 + 1)
                        .append(". ");
            }

            text.append(history.get(index))
                    .append(" ");

            if (index % 2 == 1) {
                text.append("\n");
            }
        }

        historyArea.setText(text.toString());

        historyArea.setCaretPosition(
                historyArea.getDocument().getLength());
    }

    private Color baseColor(Position position) {
        return (position.rank() + position.file()) % 2 == 0
                ? DARK : LIGHT;
    }

    private String pieceGlyph(Piece piece) {
        boolean white =
                piece.color()
                        == edu.sfsu.csc413.chess.model.Color.WHITE;

        String glyph = switch (piece.type()) {

            case KING -> white ? "♔" : "♚";
            case QUEEN -> white ? "♕" : "♛";
            case ROOK -> white ? "♖" : "♜";
            case BISHOP -> white ? "♗" : "♝";
            case KNIGHT -> white ? "♘" : "♞";
            case PAWN -> white ? "♙" : "♟";
        };

        Font font = new Font("Serif", Font.PLAIN, 48);

        if (font.canDisplayUpTo(glyph) == -1) {
            return glyph;
        }

        return String.valueOf(piece.symbol());
    }

    @Override
    public void showMessage(String message) {
        this.message = message;

        if (messageArea != null) {
            messageArea.setText(message);
            messageArea.setCaretPosition(0);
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