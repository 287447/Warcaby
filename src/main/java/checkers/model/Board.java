package checkers.model;

/**
 * Board for checkers.
 */
public class Board {
  public static final int SIZE = 8;
  private static final int WHITE_ROWS_END = 3;
  private static final int BLACK_ROWS_START = 5;

  private final Field[][] fields;

  public Board() {
    this.fields = new Field[SIZE][SIZE];
    for (int row = 0; row < SIZE; row++) {
      for (int col = 0; col < SIZE; col++) {
        fields[row][col] = new Field(new Position(row, col));
      }
    }
  }


  public void setupInitial() {
    for (int row = 0; row < SIZE; row++) {
      for (int col = 0; col < SIZE; col++) {
        Position pos = new Position(row, col);
        if (!pos.isDark()) {
          fields[row][col].setPiece(null);
          continue;
        }
        if (row < WHITE_ROWS_END) {
          fields[row][col].setPiece(new Piece(Color.WHITE));
        } else if (row >= BLACK_ROWS_START) {
          fields[row][col].setPiece(new Piece(Color.BLACK));
        } else {
          fields[row][col].setPiece(null);
        }
      }
    }
  }

  public Field getField(Position pos) {
    return fields[pos.getRow()][pos.getCol()];
  }

  public Piece getPiece(Position pos) {
    return getField(pos).getPiece();
  }

  public void movePiece(Position from, Position to) {
    Piece moving = getPiece(from);
    getField(from).setPiece(null);
    getField(to).setPiece(moving);
  }

  public void removePiece(Position pos) {
    getField(pos).setPiece(null);
  }

  public String serialize() {
    StringBuilder sb = new StringBuilder();
    for (int row = 0; row < SIZE; row++) {
      if (row > 0) {
        sb.append('/');
      }
      for (int col = 0; col < SIZE; col++) {
        Piece piece = fields[row][col].getPiece();
        if (piece == null) {
          sb.append('.');
        } else {
          sb.append(piece.getColor() == Color.WHITE ? 'w' : 'b');
        }
      }
    }
    return sb.toString();
  }

}