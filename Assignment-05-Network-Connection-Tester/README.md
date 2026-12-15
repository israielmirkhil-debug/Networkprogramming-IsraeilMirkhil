Assignment 05: Java Network Connection Tester
1. Introduction
This project is a Java Network Connection Tester. It accepts a hostname and port number from the user and tests a TCP connection.
2. Main Features
•	Accepts hostname and port from the user.
•	Validates hostname and port.
•	Resolves hostname using InetAddress.
•	Attempts a TCP connection using Socket.
•	Uses a configurable connection timeout.
•	Uses try-with-resources to close the socket automatically.
•	Handles different exceptions separately.
•	Displays user-friendly messages and developer diagnostic information.
3. Java Classes
•	InetAddress: Resolves the hostname into an IP address.
•	Socket: Creates the TCP connection.
•	InetSocketAddress: Combines the IP address and port.
•	Scanner: Reads user input.
4. Exception Handling
The program handles:
•	NumberFormatException
•	UnknownHostException
•	SocketTimeoutException
•	ConnectException
•	IOException
•	SecurityException
5. Timeout
The connection timeout is configured to 3000 milliseconds (3 seconds).
6. Try-with-resources
The program uses try-with-resources to automatically close the Socket after the connection test.
7. Conclusion
This project demonstrates hostname resolution, TCP connection testing, input validation, timeout configuration, resource management, and exception handling in Java.

