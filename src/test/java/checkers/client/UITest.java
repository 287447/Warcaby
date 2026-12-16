package checkers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the console UserInterface implementation.
 */
public class UITest {
  private InputStream originalIn;
  private PrintStream originalOut;
  private ByteArrayOutputStream outputBuffer;

  /**
   * Saves original standard streams and redirects output before each test.
   */
  @BeforeEach
  public void setUp() {
    originalIn = System.in;
    originalOut = System.out;
    outputBuffer = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outputBuffer, true, StandardCharsets.UTF_8));
  }

  /**
   * Restores original standard input and output streams after each test.
   */
  @AfterEach
  public void tearDown() {
    System.setIn(originalIn);
    System.setOut(originalOut);
  }

  /**
   * Verifies that valid coordinates are trimmed and converted to uppercase.
   */
  @Test
  public void testReadMoveNormalizesValidInput() {
    provideInput("  a3-b4  \n");
    UI ui = new UI();

    String move = ui.readMove();

    assertEquals("A3-B4", move);
  }

  /**
   * Verifies that invalid inputs are rejected until a valid move is entered.
   */
  @Test
  public void testReadMoveRetriesAfterInvalidInput() {
    provideInput("invalid\nZ9-A1\nC3-D4\n");
    UI ui = new UI();

    String move = ui.readMove();

    assertEquals("C3-D4", move);
  }

  /**
   * Verifies that the QUIT command is accepted in any letter case.
   */
  @Test
  public void testReadMoveAcceptsQuit() {
    provideInput("quit\n");
    UI ui = new UI();

    String move = ui.readMove();

    assertEquals("QUIT", move);
  }

  /**
   * Verifies that showBoard renders column headers and row numbers properly.
   */
  @Test
  public void testShowBoardPrintsCoordinatesAndPieces() {
    UI ui = new UI();
    String serialized =
        ".w.w.w.w/w.w.w.w./.w.w.w.w/......../......../b.b.b.b./.b.b.b.b/b.b.b.b.";

    ui.showBoard(serialized);
    String printed = outputBuffer.toString(StandardCharsets.UTF_8);

    assertTrue(printed.contains("A B C D E F G H"));
    assertTrue(printed.contains("8 | b . b . b . b . | 8"));
    assertTrue(printed.contains("1 | . w . w . w . w | 1"));
  }

  private void provideInput(String data) {
    System.setIn(new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)));
  }
}