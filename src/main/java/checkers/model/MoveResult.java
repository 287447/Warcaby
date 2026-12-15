package checkers.model;

/**
 * Outcome of validation of the move on the server.
 */
public class MoveResult {
  private final boolean valid;
  private final Position capturedPosition;
  private final String message;

  public MoveResult(boolean valid, Position capturedPosition, String message) {
    this.valid = valid;
    this.capturedPosition = capturedPosition;
    this.message = message;
  }

  public boolean isValid() {
    return valid;
  }

  public Position getCapturedPosition() {
    return capturedPosition;
  }

  public String getMessage() {
    return message;
  }
}