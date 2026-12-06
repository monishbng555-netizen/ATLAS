# ATLAS – Presentation Slides (10 Slides)

---

## Slide 1: Project Title
**ATLAS – Design and Implementation of a TCP-Based Client–Server Command Assistant Using Java Socket Programming**

- **Full Form:** Advanced Technology Linked Assistant System
- **Subject:** Computer Networks (3rd Year CSE – TCP Socket Programming Lab 5 Extension)
- **Technology:** Core Java (JDK 21), TCP Sockets (`ServerSocket` & `Socket`), Java Swing
- **Presented By:** `[Your Name]` | **USN:** `[Your USN]`

---

## Slide 2: Introduction
- **What is ATLAS?**
  - A desktop Client–Server Command Assistant built completely in **Java** using **TCP Socket Programming**.
- **Two Separate Applications:**
  1. **ATLAS Server (`AtlasServer`)** — Runs in the terminal, listens on TCP port `5000`, handles multiple clients concurrently, and executes all commands safely on the server.
  2. **ATLAS Client (`AtlasClient` & `AtlasGUI`)** — Connects over TCP (`127.0.0.1:5000`), sends user commands, and displays server responses in a terminal or dark-themed Swing GUI.

---

## Slide 3: Problem Statement
- In Lab 5, basic TCP client-server programs only send a single message or simple echo string in C.
- Beginners often struggle to see:
  - How multiple clients connect to one server simultaneously.
  - How real commands, math evaluation, and safe file transfer work over TCP streams.
  - How a Graphical User Interface (`Swing`) stays cleanly separated from TCP socket networking.
- **Goal:** Extend Lab 5 TCP socket fundamentals into a clean, interactive, secure Java desktop assistant.

---

## Slide 4: Objectives
1. Implement genuine **TCP Socket Programming** in Java (`ServerSocket`, `Socket`, `InputStream`, `OutputStream`, `BufferedReader`, `PrintWriter`).
2. Separate **TCP Networking (`AtlasClient`)** cleanly from the **Swing GUI (`AtlasGUI`)**—no simulated responses.
3. Process **all commands strictly on the server side** (`CommandProcessor`, `FileService`, `Calculator`).
4. Enforce **security**: never execute OS shell commands and restrict file access to `shared_files/`.
5. Support **multiple concurrent clients** using multithreading (`ExecutorService` + `ClientHandler`).

---

## Slide 5: Technologies Used
- **Language:** Java (JDK 17+ / JDK 21)
- **Networking:** `java.net.ServerSocket`, `java.net.Socket`, TCP/IP (Port `5000`)
- **I/O Streams:** `InputStream`, `OutputStream`, `BufferedReader`, `PrintWriter` (UTF-8)
- **Multithreading:** `ExecutorService` (`Executors.newCachedThreadPool()`) + `Runnable` (`ClientHandler`)
- **Desktop GUI:** Java Swing (`AtlasGUI` – black/dark navy/cyan futuristic theme)
- **Zero external APIs, AI models, or databases** — 100% pure Java.

---

## Slide 6: System Architecture
```text
+--------------------------+          TCP (Port 5000)         +-------------------------------------+
|        ATLAS GUI         |                                  |            ATLAS SERVER             |
|      (AtlasGUI.java)     |                                  |          (AtlasServer.java)         |
+------------+-------------+                                  +------------------+------------------+
             | uses                                                              | spawns per client
             v                                                                   v
+--------------------------+       BufferedReader/PrintWriter +-------------------------------------+
|       ATLAS CLIENT       | <==============================> |           ClientHandler             |
|     (AtlasClient.java)   |       (InputStream/OutputStream) |       (ClientHandler.java)          |
+--------------------------+                                  +------------------+------------------+
                                                                                 |
                                                                                 v
                                                              +-------------------------------------+
                                                              |          CommandProcessor           |
                                                              +---------+-----------------+---------+
                                                                        |                 |
                                                                        v                 v
                                                              +---------------+   +-----------------+
                                                              |  Calculator   |   |   FileService   |
                                                              | (+, -, *, /)  |   | (shared_files/) |
                                                              +---------------+   +-----------------+
```

---

## Slide 7: How Each Java File Works (Implementation)
- **`AtlasServer.java`** — Creates `ServerSocket(5000)`, waits with `accept()`, assigns each client an ID, logs all commands and responses.
- **`ClientHandler.java`** — Runs on its own thread per client; reads requests and sends multi-line responses terminated by `<<END>>`.
- **`CommandProcessor.java`** — Evaluates commands: `HELP`, `HELLO`, `LS`/`DIR`, `PWD`, `FILE`/`CAT`, `TIME`, `DATE`, `CALCULATE`, `ECHO`, `PING`, `WHOAMI`, `STATUS`, `EXIT`.
- **`FileService.java`** — Reads files strictly from `shared_files/` (`welcome.txt`, `about.txt`) and blocks path traversal (`..`, `/`, `\`, `:`).
- **`Calculator.java`** — Safely computes `+`, `-`, `*`, `/` and blocks division by zero.
- **`AtlasClient.java` & `AtlasGUI.java`** — Connects over TCP `Socket` to `127.0.0.1:5000` and displays live responses.

---

## Slide 8: Live Demonstration Flow
1. **Terminal 1 (Server):** `java -cp ATLAS\bin AtlasServer` -> binds to port `5000`.
2. **Terminal 2 (Client GUI):** `java -cp ATLAS\bin AtlasGUI` -> connects automatically (`CONNECTED (127.0.0.1:5000)`).
3. **Run Commands in Client:**
   - `HELP`, `LS`, `CAT welcome.txt`, `TIME`, `DATE`, `CALCULATE 100 + 200`, `PING`, `WHOAMI`, `STATUS`
4. **Show Security:**
   - `FILE ../README.md` -> `Access Denied`
   - `rm -rf` -> `Invalid command`
5. **Show Server Logs & Graceful Exit:**
   - Every command and reply prints live in Terminal 1; `EXIT` closes only that client.

---

## Slide 9: Results & Verification
- Compiled cleanly with `javac` (JDK 21) with zero errors.
- Verified both **separate-process CLI** (`AtlasClient`) and **Swing GUI** (`AtlasGUI`) communicating with `AtlasServer` over real TCP sockets.
- Tested **all commands**, **division-by-zero handling**, **path-traversal blocking**, **rejection of arbitrary OS commands**, and **concurrent multi-client connections**.

---

## Slide 10: Conclusion & Future Scope
- **Conclusion:** ATLAS successfully extends TCP Socket Programming Lab 5 into a secure, multithreaded Java Client–Server desktop assistant.
- **Advantages:** Reliable TCP delivery, clean separation of networking and GUI, zero external dependencies, safe sandboxing.
- **Future Scope:** SSL/TLS socket encryption (`SSLSocket`), user login authentication, and binary file upload/download.
- **Thank You! Questions?**
