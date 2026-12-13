
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class ServerDirectory {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        // Create ArrayList
        ArrayList<Server> servers = new ArrayList<>();

        // Create HashMap
        HashMap<String, Server> serverMap = new HashMap<>();

        // Create five Server objects
        Server s1 = new Server("Google", "8.8.8.8", 53, "DNS");
        Server s2 = new Server("WebServer", "192.168.1.10", 80, "HTTP");
        Server s3 = new Server("SecureWeb", "192.168.1.20", 443, "HTTPS");
        Server s4 = new Server("FileServer", "192.168.1.30", 21, "FTP");
        Server s5 = new Server("SSHServer", "192.168.1.40", 22, "SSH");

        // Add servers to ArrayList
        servers.add(s1);
        servers.add(s2);
        servers.add(s3);
        servers.add(s4);
        servers.add(s5);

        // Add servers to HashMap
        for (Server server : servers) {
            serverMap.put(server.getName().toLowerCase(), server);
        }

        int choice = 0;

        while (choice != 4) {

            System.out.println("\n===== SERVER DIRECTORY =====");
            System.out.println("1. Display All Servers");
            System.out.println("2. Search by Protocol");
            System.out.println("3. Search by Server Name");
            System.out.println("4. Exit");

            System.out.print("Enter your choice: ");

            if (!input.hasNextInt()) {
                System.out.println("Please enter a number!");
                input.nextLine();
                continue;
            }

            choice = input.nextInt();
            input.nextLine();

            switch (choice) {

                case 1:
                    System.out.println("\n--- All Servers ---");

                    for (Server server : servers) {
                        System.out.println(server);
                    }
                    break;

                case 2:
                    System.out.print("Enter protocol: ");
                    String protocol = input.nextLine().trim();

                    boolean found = false;

                    for (Server server : servers) {

                        if (server.getProtocol().equalsIgnoreCase(protocol)) {
                            System.out.println(server);
                            found = true;
                        }
                    }

                    if (!found) {
                        System.out.println("Server not found!");
                    }
                    break;

                case 3:
                    System.out.print("Enter server name: ");
                    String name = input.nextLine().trim().toLowerCase();

                    Server result = serverMap.get(name);

                    if (result != null) {
                        System.out.println("\nServer Found:");
                        System.out.println(result);
                    } else {
                        System.out.println("Server not found!");
                    }
                    break;

                case 4:
                    System.out.println("Thank you for using Server Directory!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }

        input.close();
    }
}
