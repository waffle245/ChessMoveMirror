# ChessMoveMirror

A separate Android chessboard for **offline practice and post-game move replay**.

## Current scope
- Interactive visual chessboard with white/black orientation
- Tap a piece, then tap its destination to mirror a move
- Flip board, reset position, and resize the board
- No changes to ChessOverlay or its Stockfish module

This project intentionally does not read or automate live Chess.com games and does not provide move recommendations during online games. A later replay feature can accept a PGN after a game has finished.

## Build
Open the project in Android Studio, or run:

```bash
gradle assembleDebug
```

The GitHub Actions workflow builds a debug APK on pushes and pull requests.
