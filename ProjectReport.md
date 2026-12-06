# B.N.M. INSTITUTE OF TECHNOLOGY
### Department of Computer Science and Engineering
### Computer Networks – Activity Report

---

**Project Title:**  
**ATLAS – Design and Implementation of a TCP-Based Client-Server Command Assistant Using Java Socket Programming**

**Project Name:** ATLAS (Advanced Technology Linked Assistant System)  
**Subject:** Computer Networks  

**Submitted By:**  
- **Student Name:** `[Enter Student Name]`  
- **USN:** `[Enter USN]`  
- **Semester & Section:** `[5th / 6th Semester, Section __]`  
- **Academic Year:** `[2025–2026 / 2026–2027]`  

**Faculty In-Charge:** `[Enter Faculty Name]`  

---

## TABLE OF CONTENTS

1. **CHAPTER 1 – INTRODUCTION**
   - 1.1 Project Introduction
   - 1.2 Problem Statement
   - 1.3 Objectives
2. **CHAPTER 2 – DESCRIPTION OF THE PROJECT**
   - 2.1 Project Description
   - 2.2 Client-Server Architecture
   - 2.3 System Architecture Diagram
   - 2.4 Flowchart
   - 2.5 Working Principle
3. **CHAPTER 3 – IMPLEMENTATION**
   - 3.1 Java Technologies Used
   - 3.2 TCP Socket Programming Overview
   - 3.3 Server Implementation
   - 3.4 Client Implementation
   - 3.5 Command Processing
   - 3.6 Pseudocode
   - 3.7 Important Code Snippets
4. **CHAPTER 4 – RESULTS**
   - 4.1 Application Screenshots
   - 4.2 Server Output
   - 4.3 Client Output
   - 4.4 Multiple Client Testing
   - 4.5 Test Cases
5. **CHAPTER 5 – CONCLUSION**
   - 5.1 Conclusion
   - 5.2 Advantages
   - 5.3 Limitations
   - 5.4 Future Improvements
6. **REFERENCES**

---

## CHAPTER 1 – INTRODUCTION

### 1.1 Project Introduction
Computer Networks form the backbone of modern distributed applications, enabling devices to exchange data reliably across local networks and the Internet. One of the fundamental concepts in Computer Networks is the **Client-Server Architecture**, where a central server provides services and multiple clients request those services over a communication protocol such as **TCP (Transmission Control Protocol)**.

**ATLAS (Advanced Technology Linked Assistant System)** is a desktop-based Client-Server command assistant built completely in **Java** using **Java TCP Socket Programming** (`ServerSocket` and `Socket`) and **Java Swing** for the graphical user interface. It consists of two independent desktop applications:
1. **ATLAS Server** – Listens on a TCP port (default `5000`), accepts multiple client connections concurrently using multithreading, processes all user commands on the server side, and displays live connection logs and responses.
2. **ATLAS Client** – Connects to the ATLAS Server over TCP using the server's IP address and port, sends user commands through the socket output stream, and displays server responses in a clean chat-style interface.

### 1.2 Problem Statement
Students learning Computer Networks often study theoretical concepts such as TCP three-way handshakes, sockets, ports, IP addresses, and multithreaded servers, without seeing how these concepts work together in a real desktop application. Command-line socket demos can be hard to visualize, especially when demonstrating multiple clients connecting to a single server simultaneously.

There is a need for a simple, reliable, visually clear desktop application built purely with standard Java TCP sockets that demonstrates:
- Real-time client-server communication over TCP.
- Server-side command processing without relying on external APIs or databases.
- Simultaneous handling of multiple independent clients using threads.
- Clear graphical monitoring of client connections, incoming requests, and server responses.

### 1.3 Objectives
The main objectives of the ATLAS project are:
1. To design and implement a genuine **TCP-based Client-Server application** using Java `ServerSocket` and `Socket`.
2. To build two independent **Java Swing GUI** desktop applications (**ATLAS Server** and **ATLAS Client**) with a clean dark-themed interface.
3. To support **multiple simultaneous clients** using Java multithreading (`ExecutorService`), ensuring one client's disconnection never affects others.
4. To perform **all command processing strictly on the server side** (`hello`, `time`, `date`, `calculate`, `status`, `about`, `help`, `exit`).
5. To handle network failures, invalid commands, division by zero, and graceful disconnections safely without freezing the GUI.

---

## CHAPTER 2 – DESCRIPTION OF THE PROJECT

### 2.1 Project Description
ATLAS works as a lightweight command assistant over a TCP network connection. When the user starts the **ATLAS Server**, it opens a `ServerSocket` on TCP port `5000` and waits for connection requests. Any user running **ATLAS Client** (on the same laptop via `127.0.0.1` or on another laptop on the same LAN using the server's IPv4 address) can connect to port `5000`.

Once connected, the client sends plain-text commands (such as `hello`, `time`, `date`, or `calculate 100 + 200`). The server reads the command from the socket's `InputStream`, processes it in `CommandHandler`, and writes the result back through the socket's `OutputStream`. The client reads the response in a background thread and displays it in the chat window.

### 2.2 Client-Server Architecture
ATLAS follows the classic **two-tier Client-Server Architecture**:
- **Server (Provider):** Centralized process (`AtlasServer`) that binds to a known TCP port (`5000`), listens passively, spawns a dedicated `ClientHandler` thread for each accepted `Socket`, evaluates commands, and returns responses.
- **Client (Requester):** Initiates an active TCP connection to `(Server IP, Server Port)`, sends requests, and renders responses without performing any command logic locally.

### 2.3 System Architecture Diagram

```text
+-----------------------+                         +-----------------------------------+
|    ATLAS CLIENT 1     |                         |           ATLAS SERVER            |
|  (Swing GUI + Socket) |                         |    (Swing GUI + ServerSocket)     |
|  IP: 127.0.0.1        |                         |    Listening on TCP Port: 5000    |
+-----------+-----------+                         +-----------------+-----------------+
            |                                                       |
            |  1. TCP Connect (3-Way Handshake)                     |
            +------------------------------------------------------>+
            |  2. Command: "calculate 100 + 200"                    |  Spawns Thread 1
            +------------------------------------------------------>+  (ClientHandler #1)
            |  3. Response: "Result = 300"                          |       |
            +<------------------------------------------------------+       v
                                                                      CommandHandler
+-----------------------+                                                   +
|    ATLAS CLIENT 2     |                                                   |
|  (Swing GUI + Socket) |                                                   v
+-----------+-----------+                                              Calculator
            |                                                       ^
            |  1. TCP Connect (3-Way Handshake)                     |
            +------------------------------------------------------>+
            |  2. Command: "time"                                   |  Spawns Thread 2
            +------------------------------------------------------>+  (ClientHandler #2)
            |  3. Response: "Current time is ..."                   |
            +<------------------------------------------------------+
```

### 2.4 Flowchart

#### Server Flowchart
```text
[Start ATLAS Server]
         |
         v
[Click "Start Server" (Port 5000)]
         |
         v
[Create ServerSocket(5000)]
         |
         v
[Wait for Client Connection: serverSocket.accept()] <-------+
         |                                                  |
         v                                                  |
[Client Connected -> Assign Client ID]                      |
         |                                                  |
         v                                                  |
[Submit ClientHandler to ExecutorService] ------------------+
         |
         v (Inside ClientHandler Thread)
[Read Command via BufferedReader]
         |
    +----+----+
    |  null?  |--Yes--> [Close Socket & Update Client Count]
    +----+----+
         | No
         v
[Process Command in CommandHandler]
         |
         v
[Send Response + "<<END>>" via PrintWriter]
         |
    +----+----+
    | "exit"? |--Yes--> [Close Socket & Update Client Count]
    +----+----+
         | No
         +----> (Loop back to Read Command)
```

#### Client Flowchart
```text
[Start ATLAS Client]
         |
         v
[Enter Server IP & Port -> Click "Connect"]
         |
         v
[Create TCP Socket in Background Thread]
         |
    +----+----+
    |Success? |--No---> [Display "Unable to connect..."]
    +----+----+
         | Yes
         v
[Display "Connected to ATLAS Server Successfully!"]
         |
         v
[Start Background Reader Thread]
         |
         v
[User Enters Command & Clicks Send] ---> [Send over PrintWriter]
         |
         v
[Reader Thread Reads Lines Until "<<END>>"]
         |
         v
[Display ATLAS Response in Chat Area]
```

### 2.5 Working Principle
1. **TCP Connection Setup:** When the client calls `socket.connect(new InetSocketAddress(host, port), 3000)`, the operating system completes a **TCP three-way handshake** (`SYN`, `SYN-ACK`, `ACK`) with the server's `ServerSocket`.
2. **Stream Creation:** Both sides wrap the raw byte streams (`getInputStream()` and `getOutputStream()`) using UTF-8 `BufferedReader` and `PrintWriter` for reliable line-by-line text transmission.
3. **Response Framing:** Because commands like `help`, `about`, and `status` return multiple lines, the server appends a sentinel marker `<<END>>` after the last line of every response. The client collects lines until it reads `<<END>>` and then displays the complete message.
4. **Concurrency:** `AtlasServer` uses `Executors.newCachedThreadPool()` so `accept()` returns immediately to listen for the next client while each `ClientHandler` runs independently.
5. **Thread-Safe GUI:** All Swing UI updates from network threads are dispatched via `SwingUtilities.invokeLater(...)` so neither window ever freezes.

---

## CHAPTER 3 – IMPLEMENTATION

### 3.1 Java Technologies Used
- **Java JDK 17+ (Tested on JDK 21.0.9)**
- **`java.net.ServerSocket`** – Binds to TCP port 5000 and accepts client connection requests.
- **`java.net.Socket`** – Represents an active TCP connection endpoint.
- **`java.io.InputStream` / `OutputStream`**, **`BufferedReader` / `PrintWriter`** – Reads and writes UTF-8 text messages over the TCP stream.
- **`java.util.concurrent.ExecutorService`** – Manages worker threads for concurrent clients.
- **`javax.swing.*` & `java.awt.*`** – Builds the dark-themed desktop graphical interfaces.

### 3.2 TCP Socket Programming Overview
In Java, TCP communication follows a clear sequence:
- **Server:** `new ServerSocket(port)` -> `accept()` -> `getInputStream()` / `getOutputStream()` -> `close()`.
- **Client:** `new Socket()` -> `connect(address, timeout)` -> `getOutputStream()` / `getInputStream()` -> `close()`.

### 3.3 Server Implementation
The server side is split into four focused classes inside `ATLAS/src/`:
1. **`AtlasServer.java`:** Provides the Swing dashboard (`Start Server`, `Stop Server`, `Clear Logs`, port field, status cards, connected client `JTable`, incoming command log, and server response log) and runs the `ServerSocket` accept loop on a background thread.
2. **`ClientHandler.java`:** Implements `Runnable`. Each connected client gets a unique ID (`Client #1`, `Client #2`, ...), its own `BufferedReader` and `PrintWriter`, and notifies `AtlasServer` on connect, command received, response sent, and disconnect.
3. **`CommandHandler.java`:** Inspects the incoming command string and generates the appropriate response (`hello`, `time`, `date`, `calculate`, `status`, `about`, `help`, `exit`, or unknown command error).
4. **`Calculator.java`:** Uses a regular expression (`Pattern`) to safely parse `<number1> <operator> <number2>` for `+`, `-`, `*`, and `/`, preventing division by zero and malformed inputs without executing arbitrary code.

### 3.4 Client Implementation
`AtlasClient.java` provides the Swing client window containing:
- Title (`ATLAS`), Connection Status indicator, Server IP field (`127.0.0.1`), Port field (`5000`), `Connect`, `Disconnect`, `Help`, and `Clear Chat` buttons.
- A styled `JTextPane` chat display area showing color-coded User, ATLAS, and System messages.
- A command input bar (`JTextField`) and `Send` button (also triggered by pressing Enter).
- Background threads for connecting (`ATLAS-Client-Connect`), reading responses (`listenForResponses`), and sending commands (`ATLAS-Client-Send`).

### 3.5 Command Processing
| Command | Server Action |
| :--- | :--- |
| `hello` | Returns greeting: `Hello! Welcome to ATLAS. How can I help you?` |
| `time` | Reads server `LocalTime.now()` and returns formatted time |
| `date` | Reads server `LocalDate.now()` and returns formatted date |
| `calculate <a> <op> <b>` | Calls `Calculator.evaluate()` and returns `Result = ...` or safe error |
| `status` | Returns server status (`RUNNING`), port, active client count, and session info |
| `about` | Returns project name, architecture, protocol, and technology summary |
| `help` | Lists all supported commands and usage examples |
| `exit` | Returns `Goodbye! Disconnecting from ATLAS Server.` and closes client socket |

### 3.6 Pseudocode

#### Server Accept Loop & ClientHandler Pseudocode
```text
BEGIN Server
  Open ServerSocket on port 5000
  WHILE server is running DO
    socket <- serverSocket.accept()
    clientId <- nextClientId++
    Create ClientHandler(clientId, socket)
    Submit ClientHandler to thread pool
  END WHILE
END Server

BEGIN ClientHandler
  Notify GUI: CLIENT CONNECTED
  WHILE (command <- readLine from socket) != NULL DO
    Log incoming command
    result <- CommandHandler.processCommand(command)
    Write result lines + "<<END>>" to socket
    Log server response
    IF result.shouldDisconnect() THEN
      BREAK
    END IF
  END WHILE
  Close socket
  Notify GUI: CLIENT DISCONNECTED
END ClientHandler
```

### 3.7 Important Code Snippets

#### 1. Accepting Clients Concurrently (`AtlasServer.java`)
```java
private void acceptClients(int port) {
    while (running && serverSocket != null && !serverSocket.isClosed()) {
        try {
            Socket clientSocket = serverSocket.accept();
            int clientId = nextClientId.getAndIncrement();
            ClientHandler handler = new ClientHandler(clientId, clientSocket, commandHandler, this, port);
            activeClients.put(clientId, handler);
            clientPool.execute(handler);
        } catch (IOException e) {
            if (running) {
                appendIncomingLog("Accept error: " + e.getMessage());
            }
        }
    }
}
```

#### 2. Per-Client TCP Communication (`ClientHandler.java`)
```java
String line;
while (!closed && (line = in.readLine()) != null) {
    listener.onCommandReceived(this, line);

    CommandHandler.CommandResult result = commandHandler.processCommand(
            line,
            clientId,
            getClientIp(),
            serverPort,
            listener.getActiveClientCount()
    );

    sendFramedResponse(out, result.getResponse());
    listener.onResponseSent(this, result.getResponse());

    if (result.shouldDisconnect()) {
        break;
    }
}
```

#### 3. Safe Arithmetic Evaluation (`Calculator.java`)
```java
switch (operator) {
    case "+": result = num1 + num2; break;
    case "-": result = num1 - num2; break;
    case "*": result = num1 * num2; break;
    case "/":
        if (num2 == 0.0) {
            return "Error: Division by zero is not allowed.";
        }
        result = num1 / num2;
        break;
}
```

---

## CHAPTER 4 – RESULTS

### 4.1 Application Screenshots
> *Note: Run `run-server.bat` and `run-client.bat` on Windows to capture screenshots of the live GUI windows and place them below before final submission.*

1. **ATLAS Server – Running & Connected Clients:**  
   `[Insert Screenshot of ATLAS Server Window here]`
2. **ATLAS Client – Command & Response Session:**  
   `[Insert Screenshot of ATLAS Client Window here]`
3. **Multiple Clients Connected Simultaneously:**  
   `[Insert Screenshot showing Client 1, Client 2, and Server with Connected Clients = 2 here]`

### 4.2 Server Output
During automated integration testing against `AtlasServer` on TCP port `5000`, the server successfully:
- Started listening on port `5000` with initial client count `0`.
- Accepted concurrent connections from multiple clients (`Client #1` and `Client #2`), updating the active client count to `1` and `2`.
- Processed all commands (`hello`, `time`, `date`, `calculate`, `help`, `about`, `status`, `exit`, and invalid commands) on the server side.
- Dropped the active client count back to `1` when Client 1 executed `exit`, while continuing to serve Client 2.
- Closed all active sockets cleanly on server shutdown (`stopServer()`) and allowed fresh connections when restarted.

### 4.3 Client Output
Observed responses received by the TCP test client during verification:
- `hello` -> `Hello! Welcome to ATLAS. How can I help you?`
- `time` -> `Current time is 06:27:42 PM`
- `date` -> `Current date is Thursday, 03 December 2026 (2026-12-03)`
- `calculate 100 + 200` -> `Result = 300`
- `calculate 50 - 18` -> `Result = 32`
- `calculate 12 * 12` -> `Result = 144`
- `calculate 15 / 2` -> `Result = 7.5`
- `calculate 10 / 0` -> `Error: Division by zero is not allowed.`
- `calculate abc + 5` -> `Error: Invalid expression. Use format: calculate <num1> <+|-|*|/> <num2> (e.g., calculate 100 + 200)`
- `unknowncmd` -> `Unknown command: 'unknowncmd'. Type 'help' to see available commands.`
- `exit` -> `Goodbye! Disconnecting from ATLAS Server.`

### 4.4 Multiple Client Testing
Two concurrent TCP clients (`Client 1` and `Client 2`) were connected simultaneously to `127.0.0.1:5000`:
- Active client count reported by the server reached `2`.
- `Client 1` sent `hello` and received `Hello! Welcome to ATLAS. How can I help you?`.
- `Client 2` sent `time` and received `Current time is ...`.
- `Client 1` sent `exit` and disconnected gracefully.
- `Client 2` remained connected and executed `status`, receiving `Active Clients : 1`, proving complete session independence.

### 4.5 Test Cases
| Test ID | Test Case | Input / Action | Expected Output | Observed Status |
| :--- | :--- | :--- | :--- | :--- |
| TC-01 | Server Startup | Start server on port `5000` | Server listens on port `5000`, clients = `0` | **PASS** |
| TC-02 | Client Connection | Connect client to `127.0.0.1:5000` | Connection succeeds, client count = `1` | **PASS** |
| TC-03 | Hello Command | `hello` | `Hello! Welcome to ATLAS. How can I help you?` | **PASS** |
| TC-04 | Time Command | `time` | Current system time displayed | **PASS** |
| TC-05 | Date Command | `date` | Current system date displayed | **PASS** |
| TC-06 | Calculator (`+,-,*,/`) | `calculate 100 + 200`, `50 - 18`, `12 * 12`, `15 / 2` | `Result = 300`, `32`, `144`, `7.5` | **PASS** |
| TC-07 | Calculator Error Handling | `calculate 10 / 0`, `calculate abc + 5` | Safe division-by-zero & format error messages | **PASS** |
| TC-08 | Help, About & Status | `help`, `about`, `status` | Command list, project info, and server status | **PASS** |
| TC-09 | Invalid Command | `unknowncmd` | `Unknown command...` message returned | **PASS** |
| TC-10 | Multiple Clients | Connect 2 clients; Client 1 exits, Client 2 stays | Client 2 continues unaffected; count = `1` | **PASS** |
| TC-11 | Server Shutdown | Stop server while client connected, then reconnect | Client receives EOF; new connection refused | **PASS** |
| TC-12 | Reconnection | Restart server and connect new client | Client reconnects and receives `hello` reply | **PASS** |

---

## CHAPTER 5 – CONCLUSION

### 5.1 Conclusion
The **ATLAS** project successfully demonstrates the practical implementation of **Client-Server Architecture** using **Java TCP Socket Programming** and **Java Swing**. Both the ATLAS Server and ATLAS Client operate as independent desktop applications communicating reliably over TCP port `5000`. By using `ExecutorService` for multithreading and background I/O threads for the client, the system handles multiple concurrent users smoothly without freezing the graphical interface.

### 5.2 Advantages
1. **Reliable Communication:** Uses TCP, ensuring ordered and error-free delivery of commands and responses.
2. **Concurrent Multi-Client Support:** Handles multiple clients simultaneously using independent worker threads.
3. **Clear Separation of Concerns:** All command logic resides on the server; the client strictly handles user input and display.
4. **Responsive GUI:** Network operations run on background threads, keeping both Swing windows responsive.
5. **Zero External Dependencies:** Runs purely on standard Java JDK 17+ with no databases, cloud services, or third-party libraries.

### 5.3 Limitations
1. Communication is plain-text TCP without TLS/SSL encryption.
2. Supports local or LAN networks directly; connecting over the Internet requires router port forwarding or a public IP.
3. Calculator supports binary expressions (`num1 op num2`) rather than multi-operator parenthesized expressions.

### 5.4 Future Improvements
1. Add **SSL/TLS Sockets** (`SSLServerSocket` and `SSLSocket`) for encrypted communication.
2. Add user authentication (username/password) on connection.
3. Support additional utility commands such as file transfer or server-to-client broadcast announcements.
4. Save server logs to a `.txt` log file for later inspection.

---

## REFERENCES
1. Oracle Java Documentation – *All About Sockets* (`java.net.Socket` and `java.net.ServerSocket`): https://docs.oracle.com/javase/tutorial/networking/sockets/
2. Oracle Java Documentation – *Creating a GUI With Swing*: https://docs.oracle.com/javase/tutorial/uiswing/
3. Andrew S. Tanenbaum & David J. Wetherall, *Computer Networks*, 5th Edition, Pearson Education.
4. James F. Kurose & Keith W. Ross, *Computer Networking: A Top-Down Approach*, 8th Edition, Pearson Education.
