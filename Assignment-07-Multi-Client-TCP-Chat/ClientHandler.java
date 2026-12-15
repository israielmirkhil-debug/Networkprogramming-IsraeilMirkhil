
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private Socket socket;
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

            // Receive JOIN command
            String joinCommand = input.readLine();

            if (joinCommand == null ||
                    !joinCommand.startsWith("JOIN ")) {

                output.println("ERROR: JOIN command required.");
                return;
            }

            username = joinCommand.substring(5).trim();

            if (username.isEmpty() || username.contains(" ")) {
                output.println("ERROR: Invalid username.");
                return;
            }

            // Check unique username
            if (ChatServer.clients.putIfAbsent(username, this) != null) {
                output.println("ERROR: Username already taken.");
                return;
            }

            output.println("OK: Welcome " + username);

            ChatServer.broadcast(
                    "INFO: " + username + " joined the chat."
            );

            String message;

            while ((message = input.readLine()) != null) {

                if (message.equalsIgnoreCase("QUIT")) {

                    output.println("INFO: Goodbye!");
                    break;

                } else if (message.equalsIgnoreCase("USERS")) {

                    String users = String.join(
                            ", ", ChatServer.clients.keySet()
                    );

                    output.println("USERS: " + users);

                } else if (message.startsWith("MSG ")) {

                    String text = message.substring(4).trim();

                    if (!text.isEmpty()) {
                        ChatServer.broadcast(
                                "MSG [" + username + "]: " + text
                        );
                    }

                } else {

                    output.println("ERROR: Unknown command.");
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Client connection error: " + e.getMessage()
            );

        } finally {

            if (username != null &&
                    ChatServer.clients.remove(username, this)) {

                ChatServer.broadcast(
                        "INFO: " + username + " left the chat."
                );
            }

            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Socket closing error.");
            }

            System.out.println("Client disconnected.");
        }
    }

    public void sendMessage(String message) {

        if (output != null) {
            output.println(message);
        }
    }
}
