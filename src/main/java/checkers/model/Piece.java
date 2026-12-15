package checkers.model;

/**
 * Represents a single piece.
 */
public class Piece {
  private final Color color;

  public Piece(Color color) {
    this.color = color;
  }

  public Color getColor() {
    return color;
  }
}