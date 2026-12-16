package checkers.model;

/**
 * Checks and validates move
 */
public class MoveValidator {

  public MoveResult validate(Board board, Move move) {
    if (move == null) {
      return new MoveResult(false, null, "Invalid move.");
    }
    Position from = move.getFrom();
    Position to = move.getTo();

    if (!isInsideBoard(from) || !isInsideBoard(to)) {
      return new MoveResult(false, null, "Position outside the board.");
    }
    if (!to.isDark()) {
      return new MoveResult(false, null, "Piece can be only on black fields.");
    }

    Piece piece = board.getPiece(from);
    if (piece == null) {
      return new MoveResult(false, null, "No piece on field.");
    }
    if (piece.getColor() != move.getPlayerColor()) {
      return new MoveResult(false, null, "Wrong piece.");
    }
    if (board.getPiece(to) != null) {
      return new MoveResult(false, null, "Field is occupied.");
    }

    int rowDiff = to.getRow() - from.getRow();
    int colDiff = to.getCol() - from.getCol();
    int forward = move.getPlayerColor() == Color.WHITE ? 1 : -1;

    if (Math.abs(colDiff) == 1 && rowDiff == forward) {
      return new MoveResult(true, null, "OK");
    }
    if (Math.abs(colDiff) == 2 && Math.abs(rowDiff) == 2) {
      return validateCapture(board, from, rowDiff, colDiff, move.getPlayerColor());
    }
    return new MoveResult(false, null, "Illegal move.");
  }

  private MoveResult validateCapture(
      Board board, Position from, int rowDiff, int colDiff, Color playerColor) {
    Position middle = new Position(from.getRow() + rowDiff / 2, from.getCol() + colDiff / 2);
    Piece jumped = board.getPiece(middle);
    if (jumped == null) {
      return new MoveResult(false, null, "Need to capture a piece to jump more fields.");
    }
    if (jumped.getColor() == playerColor) {
      return new MoveResult(false, null, "Cannot capture same color.");
    }
    return new MoveResult(true, middle, "Capture");
  }

  private boolean isInsideBoard(Position pos) {
    return pos.getRow() >= 0
        && pos.getRow() < Board.SIZE
        && pos.getCol() >= 0
        && pos.getCol() < Board.SIZE;
  }
}