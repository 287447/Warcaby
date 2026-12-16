package checkers.server;

import checkers.model.Color;
import java.io.IOException;
import java.net.ServerSocket;

/**
 * Main server class accepting incoming player connections.
 */
public class Server {
  private final int port;

  /**
   * Creates a server listening on the specified port.
   *
   * @param port TCP port number
   */
  public Server(int port) {
    this.port = port;
  }

  /**
   * Starts accepting pairs of players and launching game sessions.
   */
  public void start() {
    System.out.println("Checkers server started on port " + port);
    try (ServerSocket serverSocket = new ServerSocket(port)) {
      while (!serverSocket.isClosed()) {
        ClientHandler white = new ClientHandler(serverSocket.accept(), Color.WHITE);
        white.sendMessage("WELCOME WHITE");
        white.sendMessage("INFO Waiting for opponent...");

        ClientHandler black = new ClientHandler(serverSocket.accept(), Color.BLACK);
        black.sendMessage("WELCOME BLACK");

        GameSession session = new GameSession(white, black);
        new Thread(session).start();
      }
    } catch (IOException e) {
      System.err.println("Server error: " + e.getMessage());
    }
  }

  /**
   * Application entry point for the server.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    Server server = new Server(12345);
    server.start();
  }
}