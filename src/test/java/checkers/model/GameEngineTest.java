package checkers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for GameEngine
 */
class GameEngineTest {
  private GameEngine engine;

  @BeforeEach
  void setUp() {
    engine = new GameEngine();
  }

  @Test
  void shouldStartWithWhite() {
    assertEquals(Color.WHITE, engine.getTurn());
    assertFalse(engine.isGameOver());
    assertNull(engine.getWinner());
  }

  @Test
  void shouldValidMoveAndSwitchTurn() {
    MoveResult result = engine.validateAndApply(MoveParser.parse("A3-B4", Color.WHITE));

    assertTrue(result.isValid());
    assertNull(engine.getBoard().getPiece(new Position(2, 0)));
    assertNotNull(engine.getBoard().getPiece(new Position(3, 1)));
    assertEquals(Color.BLACK, engine.getTurn());
  }

  @Test
  void shouldRejectMoveOutOfTurn() {
    MoveResult wrongTurn = engine.validateAndApply(MoveParser.parse("B6-A5", Color.BLACK));
    MoveResult nullMove = engine.validateAndApply(null);

    assertFalse(wrongTurn.isValid());
    assertFalse(nullMove.isValid());
    assertEquals(Color.WHITE, engine.getTurn());
  }

  @Test
  void shouldRemoveCapturedPiece() {
    engine.validateAndApply(MoveParser.parse("C3-D4", Color.WHITE));
    engine.validateAndApply(MoveParser.parse("F6-E5", Color.BLACK));

    MoveResult capture = engine.validateAndApply(MoveParser.parse("D4-F6", Color.WHITE));

    assertTrue(capture.isValid());
    assertNull(engine.getBoard().getPiece(new Position(3, 3)));
    assertNull(engine.getBoard().getPiece(new Position(4, 4)));
    assertEquals(Color.WHITE, engine.getBoard().getPiece(new Position(5, 5)).getColor());
    assertEquals(Color.BLACK, engine.getTurn());
  }

  @Test
  void shouldRemoveCapturedPieceBackward() {
    engine.validateAndApply(MoveParser.parse("G3-F4", Color.WHITE));
    engine.validateAndApply(MoveParser.parse("H6-G5", Color.BLACK));
    engine.validateAndApply(MoveParser.parse("F4-E5", Color.WHITE));
    engine.validateAndApply(MoveParser.parse("G5-F4", Color.BLACK));

    MoveResult backwardCapture = engine.validateAndApply(MoveParser.parse("E5-G3", Color.WHITE));

    assertTrue(backwardCapture.isValid());
    assertNull(engine.getBoard().getPiece(new Position(4, 4)));
    assertNull(engine.getBoard().getPiece(new Position(3, 5)));
    assertEquals(Color.WHITE, engine.getBoard().getPiece(new Position(2, 6)).getColor());
    assertEquals(Color.BLACK, engine.getTurn());
  }

}