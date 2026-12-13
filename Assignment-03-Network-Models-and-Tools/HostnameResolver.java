
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class HostnameResolver {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.print("Enter hostname: ");
        String hostname = input.nextLine().trim();

        try {
            InetAddress[] addresses =
                    InetAddress.getAllByName(hostname);

            System.out.println("\nIP Addresses for " + hostname + ":");

            for (InetAddress address : addresses) {
                System.out.println(address.getHostAddress());
            }

        } catch (UnknownHostException e) {
            System.out.println("Error: Unknown host!");
            System.out.println("Please enter a valid hostname.");
        }

        input.close();
    }
}
