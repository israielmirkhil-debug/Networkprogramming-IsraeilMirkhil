Assignment 09 - Java TCP File Transfer Application
Description
A Java TCP client-server program that sends a file from a client to a server using DataInputStream, DataOutputStream, buffered streams, and a fixed-size byte buffer.
Features
TCP communication on port 5000
Filename and file-size metadata
4096-byte transfer buffer
Progress percentage and byte count
Maximum file size of 10 MB
Filename validation and path traversal protection
Rejects empty, oversized, and duplicate-name files
Temporary file cleanup after incomplete transfers
Handles EOF, socket timeout, and I/O errors
Fixed thread pool for server-side transfers
Source files
FileServer.java
FileClient.java
Documentation
Documentation/Protocol_Format.txt
Documentation/IO_Classes_Explanation.txt
Compile
Open a terminal in this folder:
javac FileServer.java FileClient.java
Run
Terminal 1:
java FileServer
Terminal 2:
java FileClient
Enter a local file path when prompted. For a file in this project folder, enter its name, for example test_file.txt. The received file is saved in ReceivedFiles.
Settings
Host: localhost (same-computer test)
Port: 5000
Maximum file size: 10 MB
Buffer: 4096 bytes
Server worker threads: 5
Course: Network Programming
Author: Israeil Mirkhil
