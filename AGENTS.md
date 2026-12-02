# Instructions for coding agents

This is the CSC 413 chess engine using MVC and Java 25.
The existing model and controller must remain unchanged.
Your task is to generate views only.

## Do

- Create new view classes under
  src/main/java/edu/sfsu/csc413/chess/view/.
- Implement the BoardView interface.
- Read BoardView, ConsoleView, EmojiView, PlayerAction,
  and GameController before generating code.
- Read the game through Game.board(), Game.sideToMove(),
  Game.legalMoves(), Game.status(), and Game.history().
- Send player actions through GameController.handle()
  using PlayerAction.
- Update the existing main() method in Main.java to
  allow the new views to be selected from the command line.
- Preserve the existing console and emoji options.
- Use named constants and enums instead of unnecessary
  magic numbers and strings.
- Use only libraries provided by the JDK.

## Don't

- Do not modify model/, engine/, or factory/.
- Do not modify GameController, BoardView, PlayerAction,
  ConsoleView, or EmojiView.
- Do not call game.play(), game.undoLastMove(), or
  any method that directly changes the model.
- Do not implement chess rules inside a view.
- Obtain legal moves and game status from Game.
- A Swing window must not call controller.runLoop().
  Its start() method must build the window and return.
- A modal dialog asking one question, such as which
  piece to promote to, is allowed.
- Do not modify pom.xml.
- Do not modify or delete existing tests.

## Check your work

- Run ./mvnw test and verify that all 83 existing
  tests still pass.
- Check that changes are limited to new view files,
  Main.java, and any permitted new view tests.
- Verify that the view never directly modifies the game.
- Make sure chess pieces are clearly visible on both
  light and dark squares.
- Report any checks that could not be performed.
- Do not claim that a graphical interface was manually
  tested unless it was actually opened and tested.

## Stop and ask

If a protected file appears to require changes, stop
and explain the reason instead of modifying it.