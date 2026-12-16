package checkers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for MoveValidator
 */
class MoveValidatorTest {
  private Board board;
  private MoveValidator validator;

  @BeforeEach
  void setUp() {
    board = new Board();
    validator = new MoveValidator();
  }

  @Test
  void shouldAllowForward() {
    board.getField(new Position(2, 0)).setPiece(new Piece(Color.WHITE));
    board.getField(new Position(5, 7)).setPiece(new Piece(Color.BLACK));

    MoveResult whiteMove = validator.validate(board, MoveParser.parse("A3-B4", Color.WHITE));
    MoveResult blackMove = validator.validate(board, MoveParser.parse("H6-G5", Color.BLACK));

    assertTrue(whiteMove.isValid());
    assertNull(whiteMove.getCapturedPosition());
    assertTrue(blackMove.isValid());
    assertNull(blackMove.getCapturedPosition());
  }

  @Test
  void shouldRejectBackward() {
    board.getField(new Position(3, 1)).setPiece(new Piece(Color.WHITE));
    board.getField(new Position(4, 6)).setPiece(new Piece(Color.BLACK));

    MoveResult whiteBack = validator.validate(board, MoveParser.parse("B4-A3", Color.WHITE));
    MoveResult blackBack = validator.validate(board, MoveParser.parse("G5-H6", Color.BLACK));

    assertFalse(whiteBack.isValid());
    assertFalse(blackBack.isValid());
  }

  @Test
  void shouldAllowCapture() {
    board.getField(new Position(3, 3)).setPiece(new Piece(Color.WHITE));
    board.getField(new Position(4, 4)).setPiece(new Piece(Color.BLACK));

    MoveResult result = validator.validate(board, MoveParser.parse("D4-F6", Color.WHITE));

    assertTrue(result.isValid());
    assertNotNull(result.getCapturedPosition());
    assertEquals(4, result.getCapturedPosition().getRow());
    assertEquals(4, result.getCapturedPosition().getCol());
  }

  @Test
  void shouldAllowBackwardCapture() {
    board.getField(new Position(4, 4)).setPiece(new Piece(Color.WHITE));
    board.getField(new Position(3, 5)).setPiece(new Piece(Color.BLACK));

    MoveResult result = validator.validate(board, MoveParser.parse("E5-G3", Color.WHITE));

    assertTrue(result.isValid());
    assertNotNull(result.getCapturedPosition());
    assertEquals(3, result.getCapturedPosition().getRow());
    assertEquals(5, result.getCapturedPosition().getCol());
  }

  @Test
  void shouldRejectCaptureOfOwn() {
    board.getField(new Position(2, 2)).setPiece(new Piece(Color.WHITE));
    board.getField(new Position(3, 3)).setPiece(new Piece(Color.WHITE));

    MoveResult ownCapture = validator.validate(board, MoveParser.parse("C3-E5", Color.WHITE));
    MoveResult emptyJump = validator.validate(board, MoveParser.parse("C3-A5", Color.WHITE));

    assertFalse(ownCapture.isValid());
    assertFalse(emptyJump.isValid());
  }

  @Test
  void shouldRejectOccupied() {
    board.getField(new Position(2, 2)).setPiece(new Piece(Color.WHITE));
    board.getField(new Position(3, 3)).setPiece(new Piece(Color.BLACK));

    MoveResult occupied = validator.validate(board, MoveParser.parse("C3-D4", Color.WHITE));
    MoveResult lightField = validator.validate(board, MoveParser.parse("C3-C4", Color.WHITE));

    assertFalse(occupied.isValid());
    assertFalse(lightField.isValid());
  }

  @Test
  void shouldRejectInvalid() {
    board.getField(new Position(2, 2)).setPiece(new Piece(Color.BLACK));

    assertFalse(validator.validate(board, null).isValid());
    assertFalse(validator.validate(board, MoveParser.parse("A3-B4", Color.WHITE)).isValid());
    assertFalse(validator.validate(board, MoveParser.parse("C3-D4", Color.WHITE)).isValid());

    Move outside = new Move(new Position(0, 0), new Position(-1, -1), Color.WHITE);
    assertFalse(validator.validate(board, outside).isValid());
  }
}