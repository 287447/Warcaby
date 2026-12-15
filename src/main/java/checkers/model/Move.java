package checkers.model;

/**
 * Represents a single move of piece to another position
 */
public class Move {
  private final Position from;
  private final Position to;
  private final Color playerColor;

  public Move(Position from, Position to, Color playerColor) {
    this.from = from;
    this.to = to;
    this.playerColor = playerColor;
  }

  public Position getFrom() {
    return from;
  }

  public Position getTo() {
    return to;
  }

  public Color getPlayerColor() {
    return playerColor;
  }
}