# M7 — Views, Generated and Compared

**Student:** Alejandro Valle  
**Course:** CSC 413 – Software Development  
**Date:** December 2, 2026

## 1. Group

I worked alone on this milestone.

## 2. Tools

I used ChatGPT as my coding assistant to generate and compare the different implementations. I used IntelliJ IDEA to review the generated code, run the application, and investigate its behavior with the debugger.

My development environment included:

- ChatGPT (GPT-6.2 during the final review)
- IntelliJ IDEA
- Java 25
- Maven
- Git and GitHub
- macOS

## 3. Other View

For my second view, I chose an ANSI-colored terminal view called `AnsiView`. This view displays the chessboard using different terminal background colors and provides information about the current game.

The command-line argument is `ansi`.

    java -cp target/classes edu.sfsu.csc413.chess.Main ansi

The Swing view can be launched using:

    java -cp target/classes edu.sfsu.csc413.chess.Main swing

I preserved the existing console and emoji views. All four views use the same model and controller.

## 4. Runs

Before generating the views, I committed my instructions file, `AGENTS.md`, in commit `cfbf6ce`.

Each implementation started from the same baseline and was developed on a separate Git branch. The three runs were conducted within the same ChatGPT conversation rather than separate fresh sessions.

The following requests are reconstructed summaries of the generation instructions.

### Run 1

**Branch:** `m7-run-1`  
**Commit:** `07a7541`

**Request:**

Generate a playable Swing view and an ANSI-colored terminal view for my chess engine. Follow AGENTS.md and preserve the existing MVC architecture. Include a clickable chessboard, turn information, illegal move messages, undo functionality, and promotion support. Prioritize simplicity and readability.

**Results:**

The first implementation used buttons to display the chess pieces. Although the game was functional, some piece labels were clipped on my Mac, which made the chessboard difficult to read.

The ANSI terminal view provided a playable alternative with colored squares.

All 83 automated tests passed.

### Run 2

**Branch:** `m7-run-2`  
**Commit:** `3903bf5`

**Request:**

Generate the same Swing and ANSI views while following the existing instructions. Prioritize modularity and maintainability.

**Change:** I changed the main priority from simplicity to modularity and maintainability.

**Results:**

The second implementation used Unicode chess symbols instead of short text labels. This significantly improved the appearance and readability of the board.

It also introduced green and cream board colors and a pawn promotion selection dialog.

However, I discovered that attempting an illegal move could incorrectly display the pawn promotion dialog.

All 83 automated tests passed.

### Run 3

**Branch:** `m7-run-3`  
**Commit:** `9293f23`

**Request:**

Generate the same Swing and ANSI views while following AGENTS.md. Prioritize visual usability and provide clear feedback to the player.

**Change:** I changed the main priority from maintainability to visual usability.

**Results:**

The third implementation introduced a dark interface, Unicode chess pieces, a move history panel, selected-square highlighting, legal destination highlighting, previous-move highlighting, and a Legal Moves button.

The promotion handling was also improved so that an ordinary illegal move would not trigger an unnecessary promotion dialog.

All 83 automated tests passed.

I selected Run 3 and merged it into my main branch.

## 5. AGENTS.md

**Commit:** `cfbf6ce`

One of the most important rules in my instructions file was that the generated views must never directly modify the game.

I instructed the assistant not to call `game.play()` or `game.undoLastMove()` from either view. Instead, the views must send `PlayerAction` objects through `GameController.handle()`.

I included this rule because the model should remain responsible for chess rules and game state, while the controller handles player requests and the view displays information.

I also instructed the assistant not to call `controller.runLoop()` from the Swing view. Swing uses event-driven input, so introducing a blocking game loop could interfere with the graphical interface.

These instructions helped preserve the MVC architecture established in the previous milestones.

## 6. Review

The following line references correspond approximately to the original Run 3 implementation, commit `9293f23`, before the later Quit confirmation modification.

### Review 1: Swing Event Handling

**File:** `SwingView.java`  
**Method:** `start()`  
**Lines:** 66–104

The `start()` method creates the main application window, registers event listeners, initializes the interface, renders the board, and makes the window visible.

I checked that this method does not call `controller.runLoop()`. Instead, the interface responds to mouse clicks and button actions.

I also launched the application and interacted with the chessboard to verify that it was responsive.

**Decision:** Kept.

I kept this implementation because it correctly uses Swing's event-driven architecture without requiring changes to the controller.

### Review 2: Legal Move Selection

**File:** `SwingView.java`  
**Method:** `selectPiece()`  
**Lines:** 342–368

This method stores the selected piece's position and retrieves its legal destinations from `game.legalMoves()`.

The view filters the moves by their starting position and stores the destinations in the `legalTargets` set.

I reviewed the method to ensure that the view was not independently implementing chess movement rules.

**Decision:** Kept.

I kept this method because it allows the interface to provide helpful visual feedback while keeping the game engine responsible for determining move legality.

### Review 3: Promotion Handling

**File:** `SwingView.java`  
**Method:** `submitMove()`  
**Lines:** 375–411

The method constructs move notation from the source and destination squares.

It then checks the legal moves returned by the game to determine whether the selected move involves pawn promotion.

The promotion dialog is only displayed when legal promotion options are available.

I checked this behavior by attempting the illegal move `e2e5`. Unlike Run 2, Run 3 rejected the move without displaying an unnecessary promotion dialog.

Actual pawn promotion was not separately confirmed during the recorded manual tests.

**Decision:** Kept.

I kept this implementation because it improves the behavior of the graphical interface without modifying the existing controller.

### Review 4: Move History

**File:** `SwingView.java`  
**Method:** `updateHistory()`  
**Lines:** 506–533

This method retrieves the existing move history and formats the moves into numbered entries displayed in the sidebar.

I tested the graphical interface by making moves and observing the displayed move history.

**Decision:** Kept.

I kept this feature because it helps the player follow the game without allowing the view to modify the underlying history.

## 7. Comparison

### Selected-Square State

In Run 1, the Swing view used buttons to represent board squares and stored the player's selection within the view.

In Run 2, the implementation used labels containing Unicode chess symbols while keeping the selected-square state within the graphical interface.

In Run 3, the selected square is stored in a `Position` field named `selected`. The implementation also maintains a `legalTargets` set containing the available destination squares.

**Run 3 reference:** `SwingView.java`, lines 49–64 and 313–373.

All three implementations maintain the temporary selection state within the view rather than adding graphical state to the model.

Exact line references for the rejected implementations can be obtained from their preserved Git branches.

### Legal Move Handling

The three implementations communicate with the existing controller and game engine rather than creating separate chess rules.

Run 3 improves the visual feedback by retrieving legal moves directly from `game.legalMoves()` and highlighting available destinations.

**Run 3 reference:** `SwingView.java`, lines 356–361.

This approach maintains the separation between presentation and business logic.

### Pawn Promotion

Run 1 relied on automatic queen promotion.

Run 2 introduced a promotion selection dialog. However, because of the existing controller's promotion fallback, some illegal moves could incorrectly cause the dialog to appear.

Run 3 checks whether the requested move is a legal promotion before displaying a selection dialog.

**Run 3 reference:** `SwingView.java`, lines 381–429.

Run 3 therefore provides better feedback and avoids confusing the player when an illegal move is attempted.

### Maintainability

Run 1 had the advantage of simplicity, but its piece labels were difficult to read.

Run 2 improved the presentation and modularity, but the incorrect promotion dialog reduced its usability.

Run 3 contains more functionality, but its methods have clearly separated responsibilities. For example, `createBoard()`, `handleClick()`, `selectPiece()`, `submitMove()`, `renderSquare()`, and `updateHistory()` each handle a specific part of the interface.

This organization makes individual features easier to locate and modify.

I selected Run 3 because it offered the best overall combination of usability, functionality, and maintainability.

## 8. Applied

**Source:** Run 2, branch `m7-run-2`  
**File:** `SwingView.java`  
**Lines:** Approximately 30–35  
**Commit:** `bdf1388`

I incorporated the green and cream chessboard color scheme from Run 2 into Run 3.

The updated color values are:

- Light squares: RGB `(238, 238, 210)`
- Dark squares: RGB `(118, 150, 86)`

I kept Run 3's dark interface, move history, and highlighting features.

The green board provides a traditional chessboard appearance while maintaining the additional functionality of Run 3.

I launched the updated interface and visually verified that the colors appeared correctly and the chess pieces remained readable.

All 83 automated tests continued to pass.

The color selection was AI-assisted.

## 9. Debugger Evidence

**Tool:** IntelliJ IDEA Debugger

### Symptom

During testing of Run 2, attempting to move a pawn from `e2` to `e5` could cause the promotion selection dialog to appear even though the move was illegal and did not involve pawn promotion.

### Investigation

I created a debugging configuration for the Swing application and placed a breakpoint inside the `play()` method of `GameController.java` at line 88.

I launched the application using the debugger and attempted the move `e2e5` in Run 3 to investigate the existing controller's behavior.

The observed call stack was:

1. `GameController.play()`
2. `GameController.handle()`
3. `SwingView.submitMove()`
4. `SwingView.handleClick()`
5. `SwingView.mouseClicked()`

The debugger displayed the following values:

- `action = Move[notation=e2e5]`
- `notation = "e2e5"`
- `move = Optional.empty`

The empty optional confirmed that the requested move was not legal.

When I stepped through the code, the condition at line 92 evaluated to true because the move was not found and the notation contained four characters.

The controller then called `view.promotionChoice(game)`.

I stepped into this method and reached the default implementation in `BoardView.java`, which returned `PieceType.QUEEN`.

### Cause

The controller attempts a promotion fallback when a four-character move cannot be found.

If the Swing view overrides the default promotion method to display a dialog, the fallback can display that dialog even when the attempted move is unrelated to promotion.

### Solution

Run 3 handles pawn promotion inside `SwingView.submitMove()`.

It retrieves legal moves from the game and checks whether the selected source and destination correspond to a legal promotion move before displaying a dialog.

For ordinary illegal moves, the inherited default promotion method returns a queen without opening a dialog, allowing the controller to reject the move normally.

I verified that Run 3 rejected `e2e5` without displaying the unnecessary promotion dialog.

No changes to `GameController` or `BoardView` were necessary.

### Evidence

I captured screenshots of the IntelliJ debugger showing the breakpoint, call stack, move notation, empty optional, and default promotion method.

The investigation demonstrated how a mouse click travels from the view to the controller and how the controller communicates with the game engine.

## 10. By Hand

### Additional Behavioral Modification

**File:** `SwingView.java`  
**Method:** `confirmQuit()`  
**Commit:** `1534296`

After selecting Run 3, I added a confirmation dialog to prevent the player from accidentally closing an active chess game.

I reviewed the Quit button's action listener inside `createControls()`, the window-closing listener inside `start()`, and the controller's handling of `PlayerAction.Quit()`.

The updated implementation introduces a shared `confirmQuit()` method.

Both the Quit button and the window-closing listener call this method.

The method uses `JOptionPane.showConfirmDialog()` to ask the player whether they want to quit.

When the player selects Yes, the view sends a `PlayerAction.Quit()` object to the controller. Selecting No or dismissing the dialog leaves the game open.

I launched the updated Swing interface and verified that the confirmation dialog appeared correctly.

The modification preserves MVC because the view does not directly change the game. It continues to communicate through the controller.

This modification was AI-assisted rather than an independent handwritten implementation. I am not claiming it satisfies the separate no-agent requirement.

## 11. Final Verification

I ran the Maven test suite throughout the milestone.

Final recorded results:

| Test result | Count |
|---|---:|
| Tests run | 83 |
| Passed | 83 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

The build completed successfully.

### Manual Testing

The recorded testing included:

- Launching the Swing interface.
- Launching the ANSI terminal interface.
- Playing ordinary legal moves.
- Rejecting an illegal move.
- Displaying available legal moves.
- Using Undo in the terminal interface.
- Completing Fool's Mate.
- Displaying the checkmate result.
- Displaying move history.
- Verifying the updated chessboard colors.
- Displaying the Quit confirmation dialog.

The remaining manual verification items are actual pawn promotion, explicit Swing Undo verification, and both responses to the Quit confirmation dialog.

### Architecture

The generated views use the existing `BoardView` interface and communicate with the controller through `PlayerAction` objects.

The game model remains responsible for move legality, game status, and chess rules.

The intended source changes are limited to `Main.java`, the two new view classes, and milestone documentation.

### Repository

The three implementation branches are:

- `m7-run-1`
- `m7-run-2`
- `m7-run-3`

The selected implementation is Run 3, merged into `main`.

The final submission tag will be `submit-m7` after the final repository checks.

## 12. Reflection

This milestone demonstrates the benefits of separating the model, view, and controller.

The three implementations produced different graphical interfaces while using the same underlying chess engine.

The most important lesson from comparing the implementations is that passing automated tests does not necessarily guarantee a good user experience. All three runs passed the same 83 tests, but manual testing revealed differences in readability, promotion handling, and visual feedback.

The debugger investigation also demonstrates how a small interaction between the controller and view can cause unexpected behavior even when the engine correctly rejects an illegal move.

The selected implementation combines the functionality of Run 3 with the traditional board colors of Run 2 and an additional Quit confirmation feature.

The final result demonstrates that new user interfaces can be introduced without rewriting the chess rules or restructuring the existing controller.