
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class NetworkInfo {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        try {
            // Display local host information
            InetAddress localHost = InetAddress.getLocalHost();

            System.out.println("===== Local Network Information =====");
            System.out.println("Local Host Name: " + localHost.getHostName());
            System.out.println("Local IP Address: " + localHost.getHostAddress());

            // Ask user for a hostname
            System.out.print("\nEnter a hostname to resolve: ");
            String hostname = input.nextLine();

            // Resolve hostname to IP address
            try {
                InetAddress address = InetAddress.getByName(hostname);

                System.out.println("\n===== Hostname Resolution =====");
                System.out.println("Hostname: " + hostname);
                System.out.println("IP Address: " + address.getHostAddress());

            } catch (UnknownHostException e) {
                System.out.println("\nError: Unable to resolve hostname '"
                        + hostname + "'. Please check the hostname or your network connection.");
            }

        } catch (UnknownHostException e) {
            System.out.println("Error: Unable to retrieve local host information.");
        }

        input.close();
    }
}
