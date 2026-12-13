
public class Server {

    // Private variables (Encapsulation)
    private String name;
    private String host;
    private int port;
    private String protocol;

    // Constructor
    public Server(String name, String host, int port, String protocol) {

        // Validation
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        if (host == null || host.trim().isEmpty()) {
            throw new IllegalArgumentException("Host cannot be empty");
        }

        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid port number");
        }

        if (protocol == null || protocol.trim().isEmpty()) {
            throw new IllegalArgumentException("Protocol cannot be empty");
        }

        this.name = name;
        this.host = host;
        this.port = port;
        this.protocol = protocol;
    }

    // Getter methods
    public String getName() {
        return name;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getProtocol() {
        return protocol;
    }

    // Display server information
    @Override
    public String toString() {
        return "Name: " + name
                + " | Host: " + host
                + " | Port: " + port
                + " | Protocol: " + protocol;
    }
}
