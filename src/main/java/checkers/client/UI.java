package checkers.client;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Console-based implementation of the user interface.
 */
public class UI implements UserInterface {
  private static final Pattern MOVE_PATTERN = Pattern.compile("^[A-H][1-8]-[A-H][1-8]$");
  private final Scanner scanner;

  /**
   * Initializes the console user interface.
   */
  public UI() {
    this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
  }

  @Override
  public void showBoard(String boardState) {
    String[] rows = boardState.split("/");
    System.out.println("\n    A B C D E F G H");
    System.out.println("  +-----------------+");
    for (int row = rows.length - 1; row >= 0; row--) {
      System.out.print((row + 1) + " | ");
      String rowData = rows[row];
      for (int col = 0; col < rowData.length(); col++) {
        System.out.print(rowData.charAt(col) + " ");
      }
      System.out.println("| " + (row + 1));
    }
    System.out.println("  +-----------------+");
    System.out.println("    A B C D E F G H\n");
  }

  @Override
  public void showMessage(String message) {
    System.out.println(message);
  }

  @Override
  public String readMove() {
    while (true) {
      System.out.print("Enter your move (e.g., A3-B4) or QUIT: ");
      String input = scanner.nextLine().trim().toUpperCase(Locale.ROOT);
      if ("QUIT".equals(input) || MOVE_PATTERN.matcher(input).matches()) {
        return input;
      }
      System.out.println("Invalid format. Use coordinates like A3-B4.");
    }
  }
}