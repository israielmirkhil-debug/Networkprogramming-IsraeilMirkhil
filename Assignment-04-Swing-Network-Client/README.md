
# Assignment 04: Swing Network Client
## 1. Introduction
This project is a Java Swing-based Network Client interface. It allows users to enter a host name, port number, and select a network protocol.
The connection process is simulated. It does not establish a real network connection.
## 2. Main Components
- **JFrame:** Creates the main application window.
- **JTextField:** Accepts host, port, and message input.
- **JComboBox:** Allows users to select a protocol (HTTP, HTTPS, FTP, or TCP).
- **JLabel:** Displays the connection status.
- **JTextArea:** Displays messages and activity logs.
- **JScrollPane:** Makes the log area scrollable.
- **JButton:** Provides Connect, Disconnect, Send, and Clear actions.
## 3. Layout Managers
- **BorderLayout:** Organizes the main application window.
- **GridLayout:** Arranges connection information fields.
- **FlowLayout:** Arranges the buttons.
- **BorderLayout:** Organizes the message input area and buttons.
## 4. Event Listeners
ActionListeners handle button clicks:
- Connect: Validates the host and port, then simulates a connection.
- Disconnect: Changes the status to Disconnected.
- Send: Displays the entered message in the log area.
- Clear: Removes all log messages.
## 5. Input Validation
The program checks that:
- The host field is not empty and does not contain spaces.
- The port is a valid number.
- The port is between 1 and 65535.
## 6. Conclusion
This project demonstrates Java Swing components, layout managers, event listeners, and input validation. It also demonstrates a simulated connection status changing between Connected and Disconnected.
