# ATLAS – Advanced Technology Linked Assistant System

## Project Title
**Design and Implementation of a TCP-Based Client–Server Command Assistant Using Java Socket Programming**

---

## Abstract
**ATLAS (Advanced Technology Linked Assistant System)** is a third-year Computer Science Engineering academic project built on **TCP Socket Programming** concepts (Lab 5). It implements a reliable **Client–Server Command Assistant** in **Java** using `ServerSocket` and `Socket` over TCP port `5000`. A client connects to the server, sends text commands (`HELP`, `TIME`, `DATE`, `CALCULATE`, `FILE`, `STATUS`, `EXIT`), and receives server-computed responses. The networking layer (`AtlasServer` and `AtlasClient`) is cleanly separated from the dark-themed **Java Swing** graphical interface (`AtlasGUI`), which communicates with the server exclusively through real TCP socket connections.

---

## Introduction
In Computer Networks, **TCP (Transmission Control Protocol)** provides reliable, connection-oriented, ordered byte-stream communication between processes across a network. While foundational lab programs often demonstrate single echo messages in C, ATLAS extends the same socket programming lifecycle (`socket` -> `bind`/`listen`/`accept` on the server; `socket` -> `connect` on the client; `send`/`recv` streams; `close`) into a structured Java desktop assistant featuring server-side command evaluation, safe file retrieval from a sandboxed directory, multithreaded client handling, and a modern Swing UI.

---

## Objectives
1. Implement genuine **TCP client–server communication** using Java `ServerSocket` and `Socket` without UDP, HTTP, databases, or external APIs.
2. Separate **TCP networking** (`AtlasClient.java`) cleanly from the **Swing GUI** (`AtlasGUI.java`) so the GUI uses real socket I/O.
3. Process **all commands strictly on the server side** (`CommandProcessor.java` and `FileService.java`).
4. Enforce **security and reliability**: block arbitrary OS commands, restrict `FILE` reads to `shared_files/`, handle division by zero, and manage disconnects cleanly.
5. Support both **terminal execution** and a **dark futuristic desktop GUI** on Windows 11.

---

## Software and Hardware Requirements

### Software Requirements
- **Operating System:** Windows 11 (or Windows 10 / Linux / macOS)
- **Java Development Kit:** JDK 17 or newer (tested on JDK 21.0.9)
- **IDE / Editor:** Visual Studio Code, IntelliJ IDEA, Eclipse, or Windows Terminal / PowerShell

### Hardware Requirements
- **Processor:** Dual-core CPU or higher
- **RAM:** Minimum 4 GB
- **Disk Space:** ~50 MB free space
- **Network:** Loopback interface (`127.0.0.1` / `localhost`) or LAN Wi-Fi/Ethernet for two-machine demos

---

## Technologies Used
- **Language:** Core Java (JDK 17+)
- **Networking:** `java.net.ServerSocket`, `java.net.Socket`, `java.net.InetSocketAddress`
- **Streams & I/O:** `InputStream`, `OutputStream`, `InputStreamReader`, `OutputStreamWriter`, `BufferedReader`, `PrintWriter`, `java.nio.file.*`
- **Concurrency:** `java.util.concurrent.ExecutorService`, `Thread`
- **Graphical User Interface:** Java Swing (`javax.swing.*`, `java.awt.*`)

---

## System Architecture

```text
+--------------------------+          TCP (Port 5000)         +-------------------------------------+
|        ATLAS GUI         |                                  |            ATLAS SERVER             |
|      (AtlasGUI.java)     |                                  |          (AtlasServer.java)         |
|  Swing Dark Navy / Cyan  |                                  |   ServerSocket + ExecutorService    |
+------------+-------------+                                  +------------------+------------------+
             | uses                                                              | spawns per client
             v                                                                   v
+--------------------------+       InputStream / OutputStream +-------------------------------------+
|       ATLAS CLIENT       | <==============================> |           ClientHandler             |
|     (AtlasClient.java)   |       BufferedReader / PrintWriter|       (ClientHandler.java)          |
+--------------------------+                                  +------------------+------------------+
                                                                                 | delegates
                                                                                 v
                                                              +-------------------------------------+
                                                              |          CommandProcessor           |
                                                              |       (CommandProcessor.java)       |
                                                              +---------+-----------------+---------+
                                                                        |                 |
                                                                        v                 v
                                                              +---------------+   +-----------------+
                                                              |  Calculator   |   |   FileService   |
                                                              | (Arithmetic)  |   | (shared_files/) |
                                                              +---------------+   +-----------------+
```

---

## TCP Communication Workflow

### Server Sequence (`AtlasServer` + `ClientHandler`)
1. Create `ServerSocket` and bind to TCP port `5000`.
2. Listen for incoming client connections.
3. Accept a client `Socket` via `serverSocket.accept()`.
4. Spawn a `ClientHandler` thread and send an initial welcome message.
5. Receive client commands line by line through `InputStream` -> `BufferedReader`.
6. Process each command in `CommandProcessor` (`HELP`, `TIME`, `DATE`, `CALCULATE`, `FILE`, `STATUS`, `EXIT`).
7. Send framed responses (`<<END>>` sentinel) back through `OutputStream` -> `PrintWriter`.
8. Continue serving requests until the client sends `EXIT` or disconnects, then close the client socket safely.

### Client Sequence (`AtlasClient`)
1. Create a TCP `Socket`.
2. Connect to `127.0.0.1` (localhost) on port `5000`.
3. Read the welcome banner from the server.
4. Send user commands through `OutputStream` -> `PrintWriter`.
5. Receive responses through `InputStream` -> `BufferedReader` until `<<END>>`.
6. Display responses in the terminal or `AtlasGUI`, and close the socket safely on `EXIT` or disconnect.

---

## Explanation of Each Java Class

| File | Role |
| :--- | :--- |
| `src/AtlasServer.java` | Terminal TCP server (`ServerSocket` on port `5000`) that accepts connections, manages active clients with `ExecutorService`, and logs events to the console. |
| `src/ClientHandler.java` | Worker `Runnable` managing `InputStream`/`OutputStream` for a single client session and framing multi-line responses with `<<END>>`. |
| `src/CommandProcessor.java` | Server-side command router handling `HELP`, `TIME`, `DATE`, `CALCULATE`, `FILE`, `STATUS`, `EXIT`, and rejecting unknown commands. |
| `src/FileService.java` | Reads files strictly from the `shared_files/` directory and blocks path traversal (`..`, `/`, `\`, `:`, symlinks outside `shared_files`). |
| `src/Calculator.java` | Safe arithmetic parser supporting `+`, `-`, `*`, `/` with division-by-zero and invalid-format protection. |
| `src/AtlasClient.java` | Pure Java TCP networking client (`Socket`, `BufferedReader`, `PrintWriter`) used by `AtlasGUI` and also runnable standalone in a terminal. |
| `src/AtlasGUI.java` | Dark futuristic Java Swing desktop interface (black/navy/cyan) that connects to `AtlasServer` via `AtlasClient`. |

---

## Features
- Genuine Java TCP Socket communication (`ServerSocket` & `Socket`).
- Separate Server, CLI Client, and Swing GUI processes.
- Concurrent multi-client support via `ExecutorService`.
- Server-side `TIME`, `DATE`, `CALCULATE`, `FILE`, `STATUS`, `HELP`, and `EXIT` commands.
- Sandboxed `shared_files/` file reader (`welcome.txt`, `about.txt`) protected against directory traversal.
- Dark-themed Swing UI with connection status indicator, scrollable output console, `Send`, `Clear`, `Connect`, and `Disconnect` controls.

---

## Project Structure

```text
ATLAS/
├── src/
│   ├── AtlasServer.java
│   ├── AtlasClient.java
│   ├── AtlasGUI.java
│   ├── ClientHandler.java
│   ├── CommandProcessor.java
│   ├── FileService.java
│   └── Calculator.java
├── shared_files/
│   ├── welcome.txt
│   └── about.txt
├── run-server.bat
├── run-client.bat
├── run-gui.bat
└── README.md
```

---

## How to Compile and Run (VS Code / Windows Terminal / PowerShell)

Open a terminal inside the **`ATLAS`** folder:

### 1. Compile all Java files
```powershell
mkdir bin -Force
javac -encoding UTF-8 -d bin src\*.java
```

### 2. Start the ATLAS Server (Terminal 1)
```powershell
java -cp bin AtlasServer
```

### 3. Start the ATLAS Terminal Client (Terminal 2)
```powershell
java -cp bin AtlasClient
```

### 4. Launch the ATLAS Graphical Interface (Terminal 3 or Separate Process)
```powershell
java -cp bin AtlasGUI
```

*(Alternatively on Windows 11, double-click `run-server.bat`, `run-client.bat`, or `run-gui.bat`.)*

### 5. Test Every Command
Once connected in either `AtlasClient` or `AtlasGUI`, run these commands one by one:
```text
HELP
TIME
DATE
CALCULATE 100 + 200
CALCULATE 50 - 18
CALCULATE 12 * 12
CALCULATE 15 / 2
CALCULATE 10 / 0
FILE welcome.txt
FILE about.txt
FILE ../README.md
FILE missing.txt
STATUS
whoami
EXIT
```

---

## Sample Inputs and Outputs

```text
ATLAS > HELP
Available ATLAS Commands:
  HELP                         - Display all available commands
  TIME                         - Get current time from the server
  DATE                         - Get current date from the server
  CALCULATE <a op b>           - Arithmetic (+, -, *, /), e.g., CALCULATE 25 * 4
  FILE <filename>              - Read a file from shared_files (e.g., FILE welcome.txt)
  STATUS                       - View server and TCP connection status
  EXIT                         - Disconnect safely from the server

ATLAS > CALCULATE 100 + 200
Result = 300

ATLAS > CALCULATE 10 / 0
Error: Division by zero is not allowed.

ATLAS > FILE welcome.txt
--- FILE: welcome.txt ---
Welcome to ATLAS - Advanced Technology Linked Assistant System!
...
--- END OF FILE ---

ATLAS > FILE ../README.md
Access Denied: Invalid filename. Only direct filenames inside 'shared_files' are allowed.

ATLAS > whoami
Invalid command: 'whoami'. Type HELP to see available commands.

ATLAS > EXIT
Goodbye! Disconnecting safely from ATLAS Server.
```

---

## Advantages
1. Demonstrates authentic Lab 5 TCP socket programming in pure Java.
2. Clean separation between networking (`AtlasClient`) and UI (`AtlasGUI`).
3. Handles multiple simultaneous clients safely without freezing the GUI.
4. Enforces strict server-side command validation and safe `shared_files` sandboxing.

## Limitations
1. Uses unencrypted plain-text TCP sockets (suitable for academic/LAN demonstration).
2. `CALCULATE` evaluates single binary operations (`num1 op num2`).
3. `FILE` supports reading text files inside `shared_files/` (no binary upload/download).

## Future Enhancements
1. Upgrade sockets to TLS/SSL (`SSLServerSocket` and `SSLSocket`) for encrypted communication.
2. Add user authentication and role-based command permissions.
3. Add support for uploading/downloading binary files with chunked TCP framing.
4. Persist server logs to a rotating log file.

---

## Conclusion
ATLAS successfully translates foundational C TCP Socket Programming Lab concepts into a modular, secure, and visually engaging Java Client–Server desktop system. By keeping all command processing and file access strictly on the server and connecting the Swing GUI through real TCP sockets, ATLAS provides a clear, practical demonstration of Computer Networks principles.
