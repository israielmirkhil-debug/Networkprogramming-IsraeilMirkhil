
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class FileServer {

    private static final int PORT = 5000;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final int BUFFER_SIZE = 4096;

    private static final ExecutorService pool =
            Executors.newFixedThreadPool(5);

    public static void main(String[] args) {

        File folder = new File("ReceivedFiles");

        if (!folder.exists()) {
            folder.mkdirs();
        }

        System.out.println("================================");
        System.out.println("       JAVA FILE SERVER");
        System.out.println("================================");

        try (ServerSocket server = new ServerSocket(PORT)) {

            System.out.println("Server started on port: " + PORT);
            System.out.println("Waiting for clients...");

            while (true) {
                Socket socket = server.accept();
                System.out.println("Client connected.");

                pool.execute(() -> receiveFile(socket, folder));
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdown();
            System.out.println("Server stopped.");
        }
    }

    private static void receiveFile(Socket socket, File folder) {

        File destination = null;
        boolean completed = false;

        try (
            Socket client = socket;
            DataInputStream input = new DataInputStream(
                new BufferedInputStream(client.getInputStream()));
            DataOutputStream output = new DataOutputStream(
                new BufferedOutputStream(client.getOutputStream()))
        ) {

            String fileName = input.readUTF();
            long fileSize = input.readLong();

            if (fileName == null ||
                !fileName.matches("[a-zA-Z0-9._-]+") ||
                fileName.equals(".") || fileName.equals("..")) {

                output.writeUTF("ERROR: Invalid filename");
                output.flush();
                return;
            }

            if (fileSize <= 0 || fileSize > MAX_FILE_SIZE) {
                output.writeUTF("ERROR: Invalid or oversized file");
                output.flush();
                return;
            }

            destination = new File(folder, fileName);

            if (destination.exists()) {
                output.writeUTF("ERROR: File already exists");
                output.flush();
                return;
            }

            output.writeUTF("READY");
            output.flush();

            byte[] buffer = new byte[BUFFER_SIZE];
            long total = 0;

            try (BufferedOutputStream fileOutput =
                    new BufferedOutputStream(
                        new FileOutputStream(destination))) {

                while (total < fileSize) {

                    int length = (int) Math.min(
                        buffer.length, fileSize - total);

                    int count = input.read(buffer, 0, length);

                    if (count == -1) {
                        throw new EOFException("Incomplete file transfer");
                    }

                    fileOutput.write(buffer, 0, count);
                    total += count;

                    System.out.printf(
                        "\rReceived: %.2f%% (%d/%d bytes)",
                        total * 100.0 / fileSize, total, fileSize);
                }
            }

            completed = true;
            output.writeUTF("SUCCESS");
            output.flush();

            System.out.println("\nFile received: " + fileName);

        } catch (IOException e) {
            System.out.println("\nTransfer error: " + e.getMessage());

        } finally {
            if (!completed && destination != null &&
                destination.exists()) {
                destination.delete();
            }
        }
    }
}
