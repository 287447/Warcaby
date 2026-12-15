package checkers.server;

import checkers.model.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Handles network communication with a single connected player on the server.
 */
public class ClientHandler {
  private final Socket socket;
  private final Color color;
  private final BufferedReader in;
  private final PrintWriter out;

  /**
   * Creates a client handler for a connected socket.
   *
   * @param socket client TCP socket
   * @param color assigned player color
   * @throws IOException if stream initialization fails
   */
  public ClientHandler(Socket socket, Color color) throws IOException {
    this.socket = socket;
    this.color = color;
    this.in = new BufferedReader(
        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    this.out = new PrintWriter(
        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
  }

  /**
   * Sends a line of text to the client.
   *
   * @param message protocol message to send
   */
  public void sendMessage(String message) {
    out.println(message);
  }

  /**
   * Reads a single line of text from the client.
   *
   * @return received message or null if disconnected
   * @throws IOException if reading fails
   */
  public String readMessage() throws IOException {
    return in.readLine();
  }

  /**
   * Returns the color assigned to this player.
   *
   * @return player color
   */
  public Color getColor() {
    return color;
  }

  /**
   * Closes the underlying client socket.
   */
  public void close() {
    try {
      socket.close();
    } catch (IOException e) {
      System.err.println("Error closing client socket: " + e.getMessage());
    }
  }
}