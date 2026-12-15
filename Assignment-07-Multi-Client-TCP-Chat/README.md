# Assignment 07 – Multi-Client TCP Chat System

## 1. Project Description
This project is a Java-based Multi-Client TCP Chat System. It allows multiple clients to connect to one server and exchange messages simultaneously.

## 2. Technologies Used
- Java
- TCP Socket Programming
- ServerSocket and Socket
- Multithreading
- Runnable Interface
- ExecutorService
- ConcurrentHashMap
- BufferedReader and PrintWriter

## 3. Project Files
- `ChatServer.java`: Starts the server and accepts client connections.
- `ClientHandler.java`: Manages each connected client and processes chat commands.
- `ChatClient.java`: Connects clients to the server and sends and receives messages.

## 4. Communication Protocol

The application uses a line-based text protocol.

| Command | Description |
|---|---|
| JOIN username | Connects a client using a username. |
| MSG message | Sends a message to all connected clients. |
| USERS | Displays connected usernames. |
| QUIT | Disconnects a client from the server. |

## 5. System Architecture
The server uses `ServerSocket` to accept incoming TCP connections. A fixed thread pool manages client tasks concurrently.

Each client is managed by a separate `ClientHandler`. Connected clients are stored in a thread-safe `ConcurrentHashMap`.

Messages are broadcast to all connected clients.

## 6. Important Features
- Multiple clients can connect simultaneously.
- Each client must have a unique username.
- Messages are broadcast to connected clients.
- Users can view connected clients.
- Clients can disconnect safely.
- Invalid commands are handled with error messages.

## 7. Screenshots
The Screenshots folder contains evidence of:
- Server startup.
- Two connected clients.
- Message broadcasting.
- Connected users list.
- Client disconnection.
- Duplicate username rejection.

## 8. Conclusion
This project demonstrates TCP communication, socket programming, multithreading, thread pools, and thread-safe collections in Java.
