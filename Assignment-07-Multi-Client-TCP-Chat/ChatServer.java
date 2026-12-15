
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {

    public static final int PORT = 5000;

    public static final ConcurrentHashMap<String, ClientHandler> clients =
            new ConcurrentHashMap<>();

    private static final ExecutorService pool =
            Executors.newFixedThreadPool(10);

    public static void main(String[] args) {

        System.out.println("Chat Server is starting...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for clients...");

            while (true) {

                Socket socket = serverSocket.accept();

                System.out.println(
                        "New connection: " + socket.getInetAddress()
                );

                ClientHandler handler = new ClientHandler(socket);
                pool.execute(handler);
            }

        } catch (IOException e) {

            System.out.println("Server Error: " + e.getMessage());

        } finally {

            pool.shutdown();
        }
    }

    public static void broadcast(String message) {

        for (ClientHandler client : clients.values()) {
            client.sendMessage(message);
        }
    }
}
