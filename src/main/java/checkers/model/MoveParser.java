package checkers.model;

import java.util.Locale;
/**
 * Parse text into move.
 */
public final class MoveParser {
  private MoveParser() {
  }

public static Move parse(String rawMove, Color playerColor) {
    if (rawMove == null) {
      throw new IllegalArgumentException("No input");
    }
    String[] parts = rawMove.trim().toUpperCase(Locale.ROOT).split("-");
    if (parts.length != 2 || parts[0].length() != 2 || parts[1].length() != 2) {
      throw new IllegalArgumentException("Invalid format.");
    }
    Position from = parsePosition(parts[0]);
    Position to = parsePosition(parts[1]);
    return new Move(from, to, playerColor);
  }

  private static Position parsePosition(String fieldText) {
    int col = fieldText.charAt(0) - 'A';
    int row = fieldText.charAt(1) - '1';
    return new Position(row, col);
  }
  
}