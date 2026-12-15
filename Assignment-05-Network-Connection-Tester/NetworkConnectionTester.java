
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.io.IOException;
import java.util.Scanner;

public class NetworkConnectionTester {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("    JAVA NETWORK CONNECTION TESTER");
        System.out.println("==================================");

        // Hostname Input
        System.out.print("Enter hostname: ");
        String hostname = input.nextLine().trim();

        // Hostname Validation
        if (hostname.isEmpty() || hostname.contains(" ")) {
            System.out.println("User Message: Invalid hostname!");
            System.out.println("Developer Diagnostic: Hostname is empty or contains spaces.");
            input.close();
            return;
        }

        // Port Input
        System.out.print("Enter port: ");
        String portInput = input.nextLine().trim();

        int port;

        try {
            port = Integer.parseInt(portInput);

            if (port < 1 || port > 65535) {
                System.out.println("User Message: Port must be between 1 and 65535.");
                System.out.println("Developer Diagnostic: Port out of valid range.");
                input.close();
                return;
            }

        } catch (NumberFormatException e) {
            System.out.println("User Message: Please enter a valid numeric port.");
            System.out.println("Developer Diagnostic: " + e);
            input.close();
            return;
        }

        // Timeout Configuration
        int timeout = 3000;

        System.out.println("\nHostname: " + hostname);
        System.out.println("Port: " + port);
        System.out.println("Timeout: " + timeout + " milliseconds");

        try {

            // Resolve Hostname
            InetAddress address = InetAddress.getByName(hostname);

            System.out.println("\nResolved IP Address: "
                    + address.getHostAddress());

            System.out.println("Checking TCP connection...");

            // Try-with-resources
            try (Socket socket = new Socket()) {

                socket.connect(
                        new InetSocketAddress(address, port),
                        timeout
                );

                System.out.println("\nSUCCESS!");
                System.out.println("User Message: Connection established successfully.");

                System.out.println("Developer Diagnostic: Connected to "
                        + address.getHostAddress() + ":" + port);

            } catch (java.net.SocketTimeoutException e) {

                System.out.println("\nCONNECTION TIMEOUT!");
                System.out.println("User Message: The server did not respond in time.");
                System.out.println("Developer Diagnostic: " + e);

            } catch (java.net.ConnectException e) {

                System.out.println("\nCONNECTION REFUSED!");
                System.out.println("User Message: The server refused the connection.");
                System.out.println("Developer Diagnostic: " + e);

            } catch (IOException e) {

                System.out.println("\nCONNECTION ERROR!");
                System.out.println("User Message: Could not establish connection.");
                System.out.println("Developer Diagnostic: " + e);

            }

        } catch (UnknownHostException e) {

            System.out.println("\nHOST NOT FOUND!");
            System.out.println("User Message: The hostname could not be resolved.");
            System.out.println("Developer Diagnostic: " + e);

        } catch (SecurityException e) {

            System.out.println("\nSECURITY ERROR!");
            System.out.println("User Message: Network access was denied.");
            System.out.println("Developer Diagnostic: " + e);
        }

        input.close();

        System.out.println("\n===== TEST FINISHED =====");
    }
}
