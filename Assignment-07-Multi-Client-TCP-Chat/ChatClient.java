
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {

        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);

            BufferedReader serverInput = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter serverOutput = new PrintWriter(
                socket.getOutputStream(), true
            );

            BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in)
            )
        ) {

            System.out.print("Enter your username: ");
            String username = keyboard.readLine();

            if (username == null || username.trim().isEmpty()
                    || username.trim().contains(" ")) {
                System.out.println("Invalid username.");
                return;
            }

            // Join the chat
            serverOutput.println("JOIN " + username.trim());

            String response = serverInput.readLine();

            if (response == null || !response.startsWith("OK:")) {
                System.out.println("Connection rejected: " + response);
                return;
            }

            System.out.println(response);
            System.out.println("Type a message to send.");
            System.out.println("Commands: /users, /quit");

            // Thread for receiving server messages
            Thread receiver = new Thread(() -> {
                try {
                    String serverMessage;

                    while ((serverMessage = serverInput.readLine()) != null) {
                        System.out.println("\n" + serverMessage);
                        System.out.print("> ");
                    }

                } catch (IOException e) {
                    System.out.println("\nDisconnected from server.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            // Send messages to server
            String message;

            while ((message = keyboard.readLine()) != null) {

                if (message.equalsIgnoreCase("/quit")) {
                    serverOutput.println("QUIT");
                    break;

                } else if (message.equalsIgnoreCase("/users")) {
                    serverOutput.println("USERS");

                } else if (!message.trim().isEmpty()) {
                    serverOutput.println("MSG " + message);
                }
            }

            System.out.println("You left the chat.");

        } catch (IOException e) {

            System.out.println("Connection Error: " + e.getMessage());
            System.out.println("Make sure the server is running.");

        }
    }
}
