package checkers.model;

/**
 * Placeholder for GameEngine.
 */
public class GameEngine {
  private final Board board;

  public GameEngine() {
    this.board = new Board();
    this.board.setupInitial();
  }

  public Board getBoard() {
    return board;
  }

  public Color getTurn() {
    return Color.WHITE;
  }

  public MoveResult validateAndApply(Move move) {
    return new MoveResult(true, null, "temp");
  }

  public boolean isGameOver() {
    return false;
  }

  public Color getWinner() {
    return null;
  }
}