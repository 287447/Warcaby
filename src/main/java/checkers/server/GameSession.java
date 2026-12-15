package checkers.server;

/**
 * Manages a single checkers match between two connected players.
 */
public class GameSession implements Runnable {
  private final ClientHandler whitePlayer;
  private final ClientHandler blackPlayer;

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
      whitePlayer.sendMessage("INFO Both players connected. Starting game...");
      blackPlayer.sendMessage("INFO Both players connected. Starting game...");
    } finally {
      whitePlayer.close();
      blackPlayer.close();
    }
  }
}