
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class FileClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;
    private static final int BUFFER_SIZE = 4096;

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("==============================");
        System.out.println("       JAVA FILE CLIENT");
        System.out.println("==============================");

        System.out.print("Enter file path: ");
        String filePath = scanner.nextLine().trim();

        File file = new File(filePath);

        if (!file.exists() || !file.isFile() || !file.canRead()) {
            System.out.println("Error: File does not exist or cannot be read.");
            return;
        }

        if (file.length() <= 0) {
            System.out.println("Error: Empty files are not allowed.");
            return;
        }

        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);

            DataOutputStream output = new DataOutputStream(
                    new BufferedOutputStream(socket.getOutputStream()));

            DataInputStream input = new DataInputStream(
                    new BufferedInputStream(socket.getInputStream()));

            BufferedInputStream fileInput = new BufferedInputStream(
                    new FileInputStream(file))
        ) {

            output.writeUTF(file.getName());
            output.writeLong(file.length());
            output.flush();

            String response = input.readUTF();

            if (!response.equals("READY")) {
                System.out.println("Server rejected file: " + response);
                return;
            }

            byte[] buffer = new byte[BUFFER_SIZE];
            long totalSent = 0;
            long fileSize = file.length();

            System.out.println("Starting file transfer...");

            int bytesRead;

            while ((bytesRead = fileInput.read(buffer)) != -1) {

                output.write(buffer, 0, bytesRead);
                totalSent += bytesRead;

                double progress =
                        (totalSent * 100.0) / fileSize;

                System.out.printf(
                        "\rSent: %.2f%% (%d / %d bytes)",
                        progress, totalSent, fileSize
                );
            }

            output.flush();

            String finalResponse = input.readUTF();

            System.out.println();

            if (finalResponse.equals("SUCCESS")) {
                System.out.println("File transferred successfully!");
            } else {
                System.out.println("Transfer failed: " + finalResponse);
            }

        } catch (IOException e) {

            System.out.println("Connection or transfer error: "
                    + e.getMessage());

        }
    }
}
