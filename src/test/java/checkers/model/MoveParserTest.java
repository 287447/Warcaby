package checkers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Tests for MoveParser.
 */
class MoveParserTest {

  @Test
  void shouldParseUppercase() {
    Move move = MoveParser.parse("A3-B4", Color.WHITE);

    assertEquals(2, move.getFrom().getRow());
    assertEquals(0, move.getFrom().getCol());
    assertEquals(3, move.getTo().getRow());
    assertEquals(1, move.getTo().getCol());
    assertEquals(Color.WHITE, move.getPlayerColor());
  }

  @Test
  void shouldParseLowercase() {
    Move move = MoveParser.parse("  h6-g5 ", Color.BLACK);

    assertEquals(5, move.getFrom().getRow());
    assertEquals(7, move.getFrom().getCol());
    assertEquals(4, move.getTo().getRow());
    assertEquals(6, move.getTo().getCol());
    assertEquals(Color.BLACK, move.getPlayerColor());
  }

  @Test
  void shouldThrowException() {
    assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(null, Color.WHITE));
    assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("", Color.WHITE));
    assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("A3B4", Color.WHITE));
    assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("A3-B", Color.WHITE));
    assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("A3-B4-C5", Color.WHITE));
  }
}