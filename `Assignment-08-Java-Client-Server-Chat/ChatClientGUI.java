
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;

public class ChatClientGUI extends JFrame {

    private JTextField hostField;
    private JTextField portField;
    private JTextField usernameField;
    private JTextField messageField;

    private JTextArea chatArea;

    private JLabel statusLabel;

    private JButton connectButton;
    private JButton disconnectButton;
    private JButton sendButton;
    private JButton usersButton;
    private JButton pingButton;

    private volatile Socket socket;
    private volatile BufferedReader input;
    private volatile PrintWriter output;

    private volatile boolean connected = false;
    private volatile boolean loggedIn = false;

    public ChatClientGUI() {

        setTitle("Java Client-Server Chat Application");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        createInterface();
        updateButtons();

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                disconnect();
                dispose();
            }
        });
    }

    private void createInterface() {

        setLayout(new BorderLayout(10, 10));

        // Connection Panel
        JPanel connectionPanel =
                new JPanel(new GridLayout(2, 4, 5, 5));

        hostField = new JTextField("localhost");
        portField = new JTextField("5000");
        usernameField = new JTextField();

        connectButton = new JButton("Connect");
        disconnectButton = new JButton("Disconnect");

        connectionPanel.add(new JLabel("Server Host:"));
        connectionPanel.add(hostField);

        connectionPanel.add(new JLabel("Port:"));
        connectionPanel.add(portField);

        connectionPanel.add(new JLabel("Username:"));
        connectionPanel.add(usernameField);

        connectionPanel.add(connectButton);
        connectionPanel.add(disconnectButton);

        add(connectionPanel, BorderLayout.NORTH);

        // Chat Area
        chatArea = new JTextArea();

        chatArea.setEditable(false);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(chatArea);

        add(scrollPane, BorderLayout.CENTER);

        // Message Panel
        JPanel messagePanel =
                new JPanel(new BorderLayout(5, 5));

        messageField = new JTextField();

        sendButton = new JButton("Send");
        usersButton = new JButton("Users");
        pingButton = new JButton("Ping");

        JPanel buttonsPanel = new JPanel(new FlowLayout());

        buttonsPanel.add(sendButton);
        buttonsPanel.add(usersButton);
        buttonsPanel.add(pingButton);

        messagePanel.add(messageField, BorderLayout.CENTER);
        messagePanel.add(buttonsPanel, BorderLayout.EAST);

        // Status Panel
        JPanel bottomPanel =
                new JPanel(new BorderLayout());

        statusLabel = new JLabel("Status: Disconnected");
        statusLabel.setForeground(Color.RED);

        bottomPanel.add(messagePanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        // Events
        connectButton.addActionListener(e -> connect());

        disconnectButton.addActionListener(e -> disconnect());

        sendButton.addActionListener(e -> sendMessage());

        usersButton.addActionListener(e -> requestUsers());

        pingButton.addActionListener(e -> sendPing());

        messageField.addActionListener(e -> sendMessage());
    }

    private void connect() {

        if (connected) {
            return;
        }

        String host = hostField.getText().trim();
        String username = usernameField.getText().trim();

        int port;

        try {

            port = Integer.parseInt(portField.getText().trim());

            if (host.isEmpty() || host.contains(" ")) {
                throw new IllegalArgumentException("Invalid host.");
            }

            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException(
                        "Port must be between 1 and 65535."
                );
            }

            if (username.isEmpty() || username.contains(" ")) {
                throw new IllegalArgumentException(
                        "Invalid username."
                );
            }

        } catch (IllegalArgumentException ex) {

            showMessage("Input Error: " + ex.getMessage());
            return;
        }

        connectButton.setEnabled(false);
        updateStatus("Connecting...", Color.ORANGE);

        new SwingWorker<Boolean, Void>() {

            private String errorMessage;

            @Override
            protected Boolean doInBackground() {

                try {

                    socket = new Socket(host, port);

                    input = new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()
                            )
                    );

                    output = new PrintWriter(
                            socket.getOutputStream(), true
                    );

                    output.println("LOGIN " + username);

                    String response = input.readLine();

                    if (response == null ||
                            !response.startsWith("LOGIN_OK ")) {

                        errorMessage = response == null
                                ? "Server closed the connection."
                                : response;

                        return false;
                    }

                    return true;

                } catch (IOException ex) {

                    errorMessage = ex.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {

                try {

                    connected = get();
                    loggedIn = connected;

                    if (connected) {

                        showMessage("Connected successfully.");

                        updateStatus(
                                "Connected as " + username,
                                Color.GREEN
                        );

                        startReceiver();

                    } else {

                        showMessage(
                                "Connection failed: " + errorMessage
                        );

                        closeConnection();

                        updateStatus(
                                "Disconnected",
                                Color.RED
                        );
                    }

                } catch (Exception ex) {

                    showMessage(
                            "Connection error: " + ex.getMessage()
                    );

                    closeConnection();
                }

                updateButtons();
            }

        }.execute();
    }

    private void startReceiver() {

        Thread receiver = new Thread(() -> {

            try {

                String message;

                while (connected &&
                        (message = input.readLine()) != null) {

                    String received = message;

                    SwingUtilities.invokeLater(() ->
                            showMessage(received)
                    );
                }

            } catch (IOException ex) {

                if (connected) {

                    SwingUtilities.invokeLater(() ->
                            showMessage("Server connection lost.")
                    );
                }

            } finally {

                SwingUtilities.invokeLater(() -> {

                    if (connected) {

                        closeConnection();

                        updateStatus(
                                "Disconnected",
                                Color.RED
                        );

                        updateButtons();
                    }
                });
            }

        }, "Chat-Receiver");

        receiver.setDaemon(true);
        receiver.start();
    }

    private void sendMessage() {

        if (!loggedIn || output == null) {
            return;
        }

        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        output.println("MSG " + message);

        messageField.setText("");
    }

    private void requestUsers() {

        if (loggedIn && output != null) {
            output.println("USERS");
        }
    }

    private void sendPing() {

        if (loggedIn && output != null) {
            output.println("PING");
            showMessage("PING sent to server.");
        }
    }

    private void disconnect() {

        if (output != null && loggedIn) {
            output.println("QUIT");
        }

        closeConnection();

        showMessage("Disconnected from server.");

        updateStatus("Disconnected", Color.RED);

        updateButtons();
    }

    private void closeConnection() {

        connected = false;
        loggedIn = false;

        Socket currentSocket = socket;

        socket = null;
        input = null;
        output = null;

        if (currentSocket != null) {

            try {
                currentSocket.close();
            } catch (IOException ex) {
                showMessage("Error closing connection.");
            }
        }
    }

    private void updateButtons() {

        connectButton.setEnabled(!connected);

        disconnectButton.setEnabled(connected);

        sendButton.setEnabled(loggedIn);

        usersButton.setEnabled(loggedIn);

        pingButton.setEnabled(loggedIn);

        messageField.setEnabled(loggedIn);
    }

    private void updateStatus(String text, Color color) {

        statusLabel.setText("Status: " + text);

        statusLabel.setForeground(color);
    }

    private void showMessage(String message) {

        chatArea.append(message + "\n");

        chatArea.setCaretPosition(
                chatArea.getDocument().getLength()
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ChatClientGUI gui = new ChatClientGUI();

            gui.setVisible(true);
        });
    }
}
