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
      String serverMessage = in.readLine();
      if (serverMessage != null) {
        ui.showMessage(serverMessage);
      }
      out.println("READY");
    } catch (IOException e) {
      ui.showMessage("Connection error: " + e.getMessage());
    } finally {
      close();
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