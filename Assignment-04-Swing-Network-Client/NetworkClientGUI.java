
import javax.swing.*;
import java.awt.*;

public class NetworkClientGUI extends JFrame {

    private JTextField hostField;
    private JTextField portField;
    private JTextField messageField;

    private JComboBox<String> protocolBox;
    private JTextArea logArea;
    private JLabel statusLabel;

    private JButton connectButton;
    private JButton disconnectButton;
    private JButton sendButton;
    private JButton clearButton;

    public NetworkClientGUI() {

        setTitle("Swing Network Client");
        setSize(650, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Layout
        setLayout(new BorderLayout(10, 10));

        // Connection Panel
        JPanel connectionPanel = new JPanel(new GridLayout(2, 4, 10, 10));

        hostField = new JTextField("google.com");
        portField = new JTextField("80");

        protocolBox = new JComboBox<>(
                new String[]{"HTTP", "HTTPS", "FTP", "TCP"}
        );

        connectionPanel.add(new JLabel("Host:"));
        connectionPanel.add(hostField);
        connectionPanel.add(new JLabel("Port:"));
        connectionPanel.add(portField);

        connectionPanel.add(new JLabel("Protocol:"));
        connectionPanel.add(protocolBox);
        connectionPanel.add(new JLabel("Status:"));

        statusLabel = new JLabel("Disconnected");
        statusLabel.setForeground(Color.RED);
        connectionPanel.add(statusLabel);

        add(connectionPanel, BorderLayout.NORTH);

        // Log Area
        logArea = new JTextArea();
        logArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(logArea);
        add(scrollPane, BorderLayout.CENTER);

        // Message Panel
        JPanel messagePanel = new JPanel(new BorderLayout(5, 5));

        messageField = new JTextField();
        messagePanel.add(new JLabel("Message:"), BorderLayout.WEST);
        messagePanel.add(messageField, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());

        connectButton = new JButton("Connect");
        disconnectButton = new JButton("Disconnect");
        sendButton = new JButton("Send");
        clearButton = new JButton("Clear");

        buttonPanel.add(connectButton);
        buttonPanel.add(disconnectButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(clearButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messagePanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        // Initial Button States
        disconnectButton.setEnabled(false);
        sendButton.setEnabled(false);

        // Connect Button
        connectButton.addActionListener(e -> connect());

        // Disconnect Button
        disconnectButton.addActionListener(e -> disconnect());

        // Send Button
        sendButton.addActionListener(e -> sendMessage());

        // Clear Button
        clearButton.addActionListener(e -> logArea.setText(""));

        logArea.append("Network Client started.\n");
        logArea.append("Status: Disconnected\n");

        setVisible(true);
    }

    private void connect() {

        String host = hostField.getText().trim();
        String portText = portField.getText().trim();

        if (host.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a host name!");
            return;
        }

        if (host.contains(" ")) {
            JOptionPane.showMessageDialog(this,
                    "Invalid host name!");
            return;
        }

        int port;

        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Port must be a number!");
            return;
        }

        if (port < 1 || port > 65535) {
            JOptionPane.showMessageDialog(this,
                    "Port must be between 1 and 65535!");
            return;
        }

        String protocol = (String) protocolBox.getSelectedItem();

        statusLabel.setText("Connected");
        statusLabel.setForeground(Color.GREEN);

        logArea.append("\nConnecting to " + host + ":" + port + "\n");
        logArea.append("Protocol: " + protocol + "\n");
        logArea.append("Connection simulated successfully.\n");

        connectButton.setEnabled(false);
        disconnectButton.setEnabled(true);
        sendButton.setEnabled(true);
    }

    private void disconnect() {

        statusLabel.setText("Disconnected");
        statusLabel.setForeground(Color.RED);

        logArea.append("Disconnected from server.\n");

        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
        sendButton.setEnabled(false);
    }

    private void sendMessage() {

        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a message!");
            return;
        }

        logArea.append("You: " + message + "\n");
        messageField.setText("");
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new NetworkClientGUI();
        });
    }
}
