package checkers.client;

/**
 * Defines input and output operations for the client user interface.
 */
public interface UserInterface {

  /**
   * Displays the current state of the game board.
   *
   * @param boardState serialized representation of the board
   */
  void showBoard(String boardState);

  /**
   * Displays an informational or error message to the user.
   *
   * @param message text to display
   */
  void showMessage(String message);

  /**
   * Reads a move entered by the user (e.g., A3-B4).
   *
   * @return formatted move string
   */
  String readMove();
}