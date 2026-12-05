# M9 — Intelligent Computer Opponent

## 1. Group

**Alejandro Valle — GitHub: Alejandro51020**

## 2. The Idea

I will extend my existing chess engine by adding a computer opponent that allows a human player to play against the computer through the Swing interface.

## 3. Why It's Interesting

I want to learn how computer opponents make decisions in video games and how different algorithms affect their behavior. This project will allow me to apply the Strategy design pattern while building on the MVC architecture developed in previous milestones.

## 4. Base Goal

My base goal is to create a playable human-versus-computer mode in which the human controls white and the computer controls black.

The computer will randomly select a legal move from the moves provided by the existing game engine. It will automatically respond after each successful human move until the game ends.

The original human-versus-human mode will remain available.

## 5. Stretch Goal

My stretch goal is to implement two selectable difficulty levels:

- **Easy:** Random legal move selection.
- **Medium:** A greedy strategy that prioritizes valuable captures and immediate checkmate opportunities.

Both strategies will implement a common `ComputerStrategy` interface, allowing the computer's behavior to change without rewriting the controller or chess engine.

## 6. How I'll Know It Works

I will write automated tests to verify that the computer always selects legal moves, correctly handles positions with no legal moves, and does not permanently modify the game when evaluating moves.

For the stretch goal, I will test positions where the computer can capture pieces of different values and positions containing an immediate checkmate opportunity.

I will also manually play against the computer through the Swing interface and verify that all existing M8 tests and perft results remain correct.

## 7. What It Breaks

The current application assumes that both players provide human input. Adding a computer opponent changes this assumption.

I expect to modify `GameController`, `Main`, and `SwingView` to support automatic computer turns and game-mode selection.

I plan to introduce `ComputerStrategy`, `RandomStrategy`, and `GreedyStrategy` classes while preserving the existing chess rules and move-generation logic.

## 8. Risk

The main risk is keeping the Swing interface responsive while the computer evaluates moves. Another risk is correctly handling turn changes and Undo when playing against the computer.

I will minimize these risks by implementing and testing the random strategy first before introducing the more advanced strategy. If the stretch goal becomes too complicated, I will still have a functional computer opponent that can be demonstrated independently.