package checkers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for network protocol handling in the Client class.
 */
public class ClientTest {
  private static final String SAMPLE_BOARD =
      ".w.w.w.w/w.w.w.w./.w.w.w.w/......../......../b.b.b.b./.b.b.b.b/b.b.b.b.";

  /**
   * Verifies that the client displays received board states and sends formatted moves.
   *
   * @throws Exception if socket communication or thread join fails
   */
  @Test
  public void testClientHandlesBoardAndSendsMove() throws Exception {
    FakeUserInterface fakeUi = new FakeUserInterface();
    fakeUi.enqueueMove("A3-B4");
    List<String> receivedFromClient = new ArrayList<>();

    try (ServerSocket serverSocket = new ServerSocket(0)) {
      Thread serverThread = new Thread(() -> runMockMatch(serverSocket, receivedFromClient));
      serverThread.start();

      Client client = new Client(fakeUi);
      String host = InetAddress.getLoopbackAddress().getHostAddress();
      client.connect(host, serverSocket.getLocalPort());
      client.start();
      serverThread.join(2000);
    }

    assertEquals(1, receivedFromClient.size());
    assertEquals("MOVE A3-B4", receivedFromClient.get(0));
    assertEquals(SAMPLE_BOARD, fakeUi.lastBoard);
  }

  /**
   * Verifies that entering QUIT sends a raw QUIT command instead of MOVE QUIT.
   *
   * @throws Exception if socket communication or thread join fails
   */
  @Test
  public void testClientSendsQuitCommand() throws Exception {
    FakeUserInterface fakeUi = new FakeUserInterface();
    fakeUi.enqueueMove("QUIT");
    List<String> receivedFromClient = new ArrayList<>();

    try (ServerSocket serverSocket = new ServerSocket(0)) {
      Thread serverThread = new Thread(() -> runMockMatch(serverSocket, receivedFromClient));
      serverThread.start();

      Client client = new Client(fakeUi);
      String host = InetAddress.getLoopbackAddress().getHostAddress();
      client.connect(host, serverSocket.getLocalPort());
      client.start();
      serverThread.join(2000);
    }

    assertEquals("QUIT", receivedFromClient.get(0));
    assertTrue(fakeUi.messages.stream().anyMatch(msg -> msg.contains("Game over!")));
  }

  private void runMockMatch(ServerSocket serverSocket, List<String> received) {
    try (Socket socket = serverSocket.accept();
        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
      out.println("WELCOME WHITE");
      out.println("BOARD " + SAMPLE_BOARD);
      out.println("YOUR_TURN");
      String reply = in.readLine();
      if (reply != null) {
        received.add(reply);
      }
      out.println("GAME_OVER Winner: WHITE");
    } catch (IOException e) {
      throw new IllegalStateException("Mock server failed", e);
    }
  }

  /**
   * Test double for UserInterface recording messages and returning scripted moves.
   */
  private static final class FakeUserInterface implements UserInterface {
    private final List<String> messages = new ArrayList<>();
    private final Queue<String> scriptedMoves = new ArrayDeque<>();
    private String lastBoard;

    private void enqueueMove(String move) {
      scriptedMoves.add(move);
    }

    @Override
    public void showBoard(String boardState) {
      this.lastBoard = boardState;
    }

    @Override
    public void showMessage(String message) {
      messages.add(message);
    }

    @Override
    public String readMove() {
      return scriptedMoves.isEmpty() ? "QUIT" : scriptedMoves.remove();
    }
  }
}