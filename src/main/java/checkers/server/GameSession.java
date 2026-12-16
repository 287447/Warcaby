package checkers.server;

import checkers.model.Color;
import checkers.model.GameEngine;
import checkers.model.Move;
import checkers.model.MoveParser;
import checkers.model.MoveResult;
import java.io.IOException;

/**
 * Manages a single checkers match between two connected players.
 */
public class GameSession implements Runnable {
  private static final String MOVE_PREFIX = "MOVE ";

  private final ClientHandler whitePlayer;
  private final ClientHandler blackPlayer;
  private final GameEngine engine = new GameEngine();

  /**
   * Initializes a new game session for two players.
   *
   * @param whitePlayer handler for the white player
   * @param blackPlayer handler for the black player
   */
  public GameSession(ClientHandler whitePlayer, ClientHandler blackPlayer) {
    this.whitePlayer = whitePlayer;
    this.blackPlayer = blackPlayer;
  }

  @Override
  public void run() {
    try {
      broadcast("INFO Both players connected. Starting game...");
      broadcast("BOARD " + engine.getBoard().serialize());
      boolean running = true;
      while (running) {
        boolean whiteMoves = engine.getTurn() == Color.WHITE;
        ClientHandler current = whiteMoves ? whitePlayer : blackPlayer;
        ClientHandler other = whiteMoves ? blackPlayer : whitePlayer;
        current.sendMessage("YOUR_TURN");
        other.sendMessage("OPPONENT_TURN");
        running = playTurn(current, other);
      }
    } finally {
      whitePlayer.close();
      blackPlayer.close();
    }
  }

  /**
   * Reads messages from the current player until a valid move is made.
   *
   * @param current handler for the active player
   * @param other handler for the waiting player
   * @return true if the game continues, false if it ended
   */
  private boolean playTurn(ClientHandler current, ClientHandler other) {
    boolean gameContinues = true;
    boolean turnFinished = false;
    while (!turnFinished) {
      String line = readClientLine(current);
      if (line == null || "QUIT".equals(line.trim())) {
        current.sendMessage("GAME_OVER You left the game.");
        other.sendMessage("GAME_OVER Opponent left the game. You win!");
        gameContinues = false;
        turnFinished = true;
      } else if (!line.startsWith(MOVE_PREFIX)) {
        current.sendMessage("ERROR Unknown command");
      } else {
        turnFinished = processMoveCommand(line.substring(MOVE_PREFIX.length()), current);
        if (turnFinished && engine.isGameOver()) {
          broadcast("GAME_OVER Winner: " + engine.getWinner());
          gameContinues = false;
        }
      }
    }
    return gameContinues;
  }

  private String readClientLine(ClientHandler player) {
    try {
      return player.readMessage();
    } catch (IOException e) {
      return null;
    }
  }

  private boolean processMoveCommand(String rawMove, ClientHandler current) {
    Move move;
    try {
      move = MoveParser.parse(rawMove, current.getColor());
    } catch (IllegalArgumentException e) {
      current.sendMessage("ERROR " + e.getMessage());
      return false;
    }
    MoveResult result = engine.validateAndApply(move);
    if (!result.isValid()) {
      current.sendMessage("ERROR " + result.getMessage());
      return false;
    }
    broadcast("BOARD " + engine.getBoard().serialize());
    return true;
  }

  private void broadcast(String message) {
    whitePlayer.sendMessage(message);
    blackPlayer.sendMessage(message);
  }
}