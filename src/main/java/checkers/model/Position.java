package checkers.model;

/**
 * Position of field on board.
 */
public class Position {
  private final int row;
  private final int col;

  public Position(int row, int col) {
    this.row = row;
    this.col = col;
  }

  public boolean isDark() {
    return (row + col) % 2 == 0;
  }

  public int getRow() {
    return row;
  }

  public int getCol() {
    return col;
  }
}