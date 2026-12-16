package checkers.model;

/**
 * Placeholder for MoveParser.
 */
public final class MoveParser {
  private MoveParser() {
  }

  public static Move parse(String rawMove, Color playerColor) {
    return new Move(new Position(0, 0), new Position(0, 0), playerColor);
  }
}