
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {

    public static final int PORT = 5000;

    public static final ConcurrentHashMap<String, ClientHandler> users =
            new ConcurrentHashMap<>();

    private static final ExecutorService threadPool =
            Executors.newFixedThreadPool(10);

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("       JAVA CHAT SERVER");
        System.out.println("================================");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server started on port: " + PORT);
            System.out.println("Waiting for clients...");

            while (!serverSocket.isClosed()) {

                Socket clientSocket = serverSocket.accept();

                System.out.println(
                        "New client connected: " +
                        clientSocket.getInetAddress()
                );

                ClientHandler handler =
                        new ClientHandler(clientSocket);

                threadPool.execute(handler);
            }

        } catch (IOException e) {

            System.out.println("Server stopped: " + e.getMessage());

        } finally {

            System.out.println("Closing server connections...");

            for (ClientHandler client : users.values()) {
                client.closeConnection();
            }

            threadPool.shutdown();

            System.out.println("Server shutdown completed.");
        }
    }

    public static void broadcast(String message) {

        for (ClientHandler client : users.values()) {
            client.sendMessage(message);
        }
    }

    public static String getUsersList() {

        return String.join(", ", users.keySet());
    }
}
