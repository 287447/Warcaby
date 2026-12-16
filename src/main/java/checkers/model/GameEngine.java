package checkers.model;

/**
 * Game engine that controls game state.
 */
public class GameEngine {
  private final Board board;
  private final MoveValidator validator;
  private Color turn;

  public GameEngine() {
    this.board = new Board();
    this.board.setupInitial();
    this.validator = new MoveValidator();
    this.turn = Color.WHITE;
  }

  public MoveResult validateAndApply(Move move) {
    if (move == null) {
      return new MoveResult(false, null, "Invalid move.");
    }
    if (move.getPlayerColor() != turn) {
      return new MoveResult(false, null, "It is not your turn.");
    }

    MoveResult result = validator.validate(board, move);
    if (!result.isValid()) {
      return result;
    }

    board.movePiece(move.getFrom(), move.getTo());
    if (result.getCapturedPosition() != null) {
      board.removePiece(result.getCapturedPosition());
    }
    turn = turn == Color.WHITE ? Color.BLACK : Color.WHITE;
    return result;
  }

  public Board getBoard() {
    return board;
  }

  public Color getTurn() {
    return turn;
  }

  public boolean isGameOver() {
    return false;
  }

  public Color getWinner() {
    return null;
  }
}