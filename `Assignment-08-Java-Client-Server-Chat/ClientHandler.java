
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;

    private BufferedReader input;
    private PrintWriter output;

    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try {

            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            output = new PrintWriter(
                    socket.getOutputStream(), true
            );

            String command;

            while ((command = input.readLine()) != null) {

                if (command.startsWith("LOGIN ")) {

                    handleLogin(command.substring(6).trim());

                } else if (command.startsWith("MSG ")) {

                    handleMessage(command.substring(4).trim());

                } else if (command.equals("USERS")) {

                    handleUsers();

                } else if (command.equals("PING")) {

                    sendMessage("PONG");

                } else if (command.equals("QUIT")) {

                    sendMessage("BYE");
                    break;

                } else {

                    sendMessage("ERROR Invalid command");
                }
            }

        } catch (IOException e) {

            System.out.println("Client connection lost: " +
                    e.getMessage());

        } finally {

            cleanup();
        }
    }

    private void handleLogin(String name) {

        if (username != null) {
            sendMessage("ERROR Already logged in");
            return;
        }

        if (name.isEmpty() || name.contains(" ")) {
            sendMessage("ERROR Invalid username");
            return;
        }

        ClientHandler existing =
                ChatServer.users.putIfAbsent(name, this);

        if (existing != null) {
            sendMessage("ERROR Username already taken");
            return;
        }

        username = name;

        sendMessage("LOGIN_OK Welcome " + username);

        System.out.println(username + " joined the chat.");

        ChatServer.broadcast(
                "INFO " + username + " joined the chat."
        );
    }

    private void handleMessage(String message) {

        if (username == null) {
            sendMessage("ERROR Please login first");
            return;
        }

        if (message.isEmpty()) {
            sendMessage("ERROR Empty message");
            return;
        }

        ChatServer.broadcast(
                "MSG " + username + ": " + message
        );
    }

    private void handleUsers() {

        if (username == null) {
            sendMessage("ERROR Please login first");
            return;
        }

        sendMessage("USERS " + ChatServer.getUsersList());
    }

    public void sendMessage(String message) {

        if (output != null && !socket.isClosed()) {
            output.println(message);
        }
    }

    private void cleanup() {

        if (username != null &&
                ChatServer.users.remove(username, this)) {

            ChatServer.broadcast(
                    "INFO " + username + " left the chat."
            );

            System.out.println(username + " disconnected.");
        }

        closeConnection();
    }

    public void closeConnection() {

        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Error closing client socket.");
        }
    }
}
