package checkers.client;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

/**
 * Console-based implementation of the user interface.
 */
public class UI implements UserInterface {
  private final Scanner scanner;

  /**
   * Initializes the console user interface.
   */
  public UI() {
    this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
  }

  @Override
  public void showBoard(String boardState) {
    System.out.println("Board: " + boardState);
  }

  @Override
  public void showMessage(String message) {
    System.out.println(message);
  }

  @Override
  public String readMove() {
    System.out.print("Enter your move (e.g., A3-B4): ");
    return scanner.nextLine().trim().toUpperCase(Locale.ROOT);
  }
}