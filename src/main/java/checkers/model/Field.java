package checkers.model;

/**
 * Single field of board.
 */
public class Field {
  private final Position position;
  private Piece piece;

  public Field(Position position) {
    this.position = position;
  }

  public boolean isEmpty() {
    return piece == null;
  }

  public Position getPosition() {
    return position;
  }

  public Piece getPiece() {
    return piece;
  }

  public void setPiece(Piece piece) {
    this.piece = piece;
  }
}