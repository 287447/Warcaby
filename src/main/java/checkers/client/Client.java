package checkers.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Network client responsible for communicating with the checkers server.
 */
public class Client {
  private final UserInterface ui;
  private Socket socket;
  private BufferedReader in;
  private PrintWriter out;

  /**
   * Creates a new client with the specified user interface.
   *
   * @param ui user interface implementation
   */
  public Client(UserInterface ui) {
    this.ui = ui;
  }

  /**
   * Connects to the game server at the given host and port.
   *
   * @param host server hostname or IP address
   * @param port server TCP port
   * @throws IOException if connection fails
   */
  public void connect(String host, int port) throws IOException {
    this.socket = new Socket(host, port);
    this.in = new BufferedReader(
        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    this.out = new PrintWriter(
        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
  }

  /**
   * Starts the main communication loop with the server.
   */
  public void start() {
    try {
      String line;
      while ((line = in.readLine()) != null) {
        if (!handleServerMessage(line)) {
          break;
        }
      }
    } catch (IOException e) {
      ui.showMessage("Connection lost: " + e.getMessage());
    } finally {
      close();
    }
  }

  private boolean handleServerMessage(String message) {
    if (message.startsWith("WELCOME ")) {
      ui.showMessage("Connected! You are playing as: " + message.substring(8));
    } else if (message.startsWith("INFO ")) {
      ui.showMessage(message.substring(5));
    } else if (message.startsWith("BOARD ")) {
      ui.showBoard(message.substring(6));
    } else if ("YOUR_TURN".equals(message)) {
      promptAndSendMove();
    } else if ("OPPONENT_TURN".equals(message)) {
      ui.showMessage("Opponent's turn. Please wait...");
    } else if (message.startsWith("ERROR ")) {
      ui.showMessage("Error: " + message.substring(6));
      promptAndSendMove();
    } else if (message.startsWith("GAME_OVER ")) {
      ui.showMessage("Game over! Result: " + message.substring(10));
      return false;
    } else {
      ui.showMessage(message);
    }
    return true;
  }

  private void promptAndSendMove() {
    String move = ui.readMove();
    if ("QUIT".equals(move)) {
      out.println("QUIT");
    } else {
      out.println("MOVE " + move);
    }
  }

  /**
   * Closes the client socket connection.
   */
  public void close() {
    try {
      if (socket != null && !socket.isClosed()) {
        socket.close();
      }
    } catch (IOException e) {
      ui.showMessage("Error closing socket: " + e.getMessage());
    }
  }

  /**
   * Application entry point for the client.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    Client client = new Client(new UI());
    try {
      client.connect("localhost", 12345);
      client.start();
    } catch (IOException e) {
      System.err.println("Failed to connect to server: " + e.getMessage());
    }
  }
}