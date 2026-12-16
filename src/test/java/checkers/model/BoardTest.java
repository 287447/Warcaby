package checkers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests for Board and Position
 */
class BoardTest {

  @Test
  void shouldCorrectlyIdentifyFields() {
    assertTrue(new Position(0, 0).isDark());
    assertTrue(new Position(2, 0).isDark());
    assertFalse(new Position(0, 1).isDark());
    assertFalse(new Position(3, 0).isDark());
  }

  @Test
  void shouldSetupTwelvePerPlayer() {
    Board board = new Board();
    board.setupInitial();
    int whiteCount = 0;
    int blackCount = 0;

    for (int row = 0; row < Board.SIZE; row++) {
      for (int col = 0; col < Board.SIZE; col++) {
        Position pos = new Position(row, col);
        Piece piece = board.getPiece(pos);
        if (!pos.isDark()) {
          assertNull(piece);
        } else if (row < 3) {
          assertNotNull(piece);
          assertEquals(Color.WHITE, piece.getColor());
          whiteCount++;
        } else if (row >= 5) {
          assertNotNull(piece);
          assertEquals(Color.BLACK, piece.getColor());
          blackCount++;
        } else {
          assertNull(piece);
        }
      }
    }

    assertEquals(12, whiteCount);
    assertEquals(12, blackCount);
  }

  @Test
  void shouldMoveAndRemove() {
    Board board = new Board();
    Position from = new Position(2, 0);
    Position to = new Position(3, 1);
    board.getField(from).setPiece(new Piece(Color.WHITE));

    board.movePiece(from, to);

    assertTrue(board.getField(from).isEmpty());
    assertNotNull(board.getPiece(to));
    assertEquals(Color.WHITE, board.getPiece(to).getColor());

    board.removePiece(to);
    assertNull(board.getPiece(to));
  }

}