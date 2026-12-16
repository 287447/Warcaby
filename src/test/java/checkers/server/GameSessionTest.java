package checkers.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import checkers.model.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * Integration tests for GameSession and ClientHandler communication.
 */
public class GameSessionTest {
  private static final String QUIT_COMMAND = "QUIT";
  private static final String START_INFO = "INFO Both players connected. Starting game...";
  private static final String BOARD_PREFIX = "BOARD ";

  /**
   * Verifies initial broadcast messages, turn notifications, and QUIT handling.
   *
   * @throws Exception if socket setup or thread synchronization fails
   */
  @Test
  public void testSessionNotifiesPlayersAndHandlesQuit() throws Exception {
    String host = InetAddress.getLoopbackAddress().getHostAddress();
    try (ServerSocket serverSocket = new ServerSocket(0);
        Socket whiteClient = new Socket(host, serverSocket.getLocalPort());
        Socket blackClient = new Socket(host, serverSocket.getLocalPort());
        BufferedReader whiteIn = createReader(whiteClient);
        PrintWriter whiteOut = createWriter(whiteClient);
        BufferedReader blackIn = createReader(blackClient)) {

      ClientHandler whiteHandler = new ClientHandler(serverSocket.accept(), Color.WHITE);
      ClientHandler blackHandler = new ClientHandler(serverSocket.accept(), Color.BLACK);
      Thread sessionThread = new Thread(new GameSession(whiteHandler, blackHandler));
      sessionThread.start();

      assertEquals(START_INFO, whiteIn.readLine());
      assertTrue(whiteIn.readLine().startsWith(BOARD_PREFIX));
      assertEquals("YOUR_TURN", whiteIn.readLine());

      assertEquals(START_INFO, blackIn.readLine());
      assertTrue(blackIn.readLine().startsWith(BOARD_PREFIX));
      assertEquals("OPPONENT_TURN", blackIn.readLine());

      whiteOut.println(QUIT_COMMAND);
      assertEquals("GAME_OVER You left the game.", whiteIn.readLine());
      assertEquals("GAME_OVER Opponent left the game. You win!", blackIn.readLine());

      sessionThread.join(2000);
    }
  }

  /**
   * Verifies that sending an unrecognized command returns an ERROR message.
   *
   * @throws Exception if socket setup or thread synchronization fails
   */
  @Test
  public void testSessionRejectsUnknownCommand() throws Exception {
    String host = InetAddress.getLoopbackAddress().getHostAddress();
    try (ServerSocket serverSocket = new ServerSocket(0);
        Socket whiteClient = new Socket(host, serverSocket.getLocalPort());
        Socket blackClient = new Socket(host, serverSocket.getLocalPort());
        BufferedReader whiteIn = createReader(whiteClient);
        PrintWriter whiteOut = createWriter(whiteClient);
        BufferedReader blackIn = createReader(blackClient)) {

      ClientHandler whiteHandler = new ClientHandler(serverSocket.accept(), Color.WHITE);
      ClientHandler blackHandler = new ClientHandler(serverSocket.accept(), Color.BLACK);
      Thread sessionThread = new Thread(new GameSession(whiteHandler, blackHandler));
      sessionThread.start();

      assertEquals(START_INFO, blackIn.readLine());
      whiteIn.readLine();
      whiteIn.readLine();
      whiteIn.readLine();

      whiteOut.println("INVALID_CMD");
      assertEquals("ERROR Unknown command", whiteIn.readLine());

      whiteOut.println(QUIT_COMMAND);
      sessionThread.join(2000);
    }
  }

  private BufferedReader createReader(Socket socket) throws IOException {
    return new BufferedReader(
        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
  }

  private PrintWriter createWriter(Socket socket) throws IOException {
    return new PrintWriter(
        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
  }
}