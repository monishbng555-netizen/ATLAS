# ATLAS – Computer Networks Viva Questions & Answers

---

### 1. What is the purpose of our ATLAS project?
**Answer:** ATLAS (Advanced Technology Linked Assistant System) is a desktop-based Client-Server command assistant built using Java TCP Socket Programming. Its purpose is to practically demonstrate how a central server communicates reliably with multiple clients over TCP, processes commands on the server side, and returns responses to client GUIs.

---

### 2. What is TCP?
**Answer:** TCP (Transmission Control Protocol) is a **connection-oriented, reliable** transport-layer protocol. Before sending data, TCP establishes a connection using a three-way handshake (`SYN`, `SYN-ACK`, `ACK`) and guarantees that packets arrive in order and without errors.

---

### 3. What is UDP?
**Answer:** UDP (User Datagram Protocol) is a **connectionless, unreliable** transport-layer protocol. It sends data packets (datagrams) without establishing a connection or guaranteeing delivery or packet order, making it faster for live video/audio streaming or gaming, but unsuitable when every byte must arrive accurately.

---

### 4. What is the difference between TCP and UDP?
**Answer:**
- **Connection:** TCP is connection-oriented; UDP is connectionless.
- **Reliability:** TCP guarantees delivery, ordering, and error recovery; UDP does not.
- **Speed & Overhead:** TCP has higher overhead (handshake, acknowledgments); UDP is lighter and faster.
- **Use Cases:** TCP is used for web browsing (HTTP), email, file transfer, and ATLAS; UDP is used for DNS lookups, VoIP, and live streaming.

---

### 5. Why are we using TCP in ATLAS instead of UDP?
**Answer:** In a command assistant, every command (`calculate 100 + 200`, `time`, `exit`) and every line of the response must arrive **completely, accurately, and in exact order**. TCP guarantees reliable, ordered byte-stream delivery, whereas UDP could drop or reorder messages.

---

### 6. What is socket programming?
**Answer:** Socket programming is a way of connecting two nodes (applications) on a network so they can exchange data. A **socket** acts as one endpoint of a two-way communication link between two programs running over a network.

---

### 7. What is a TCP connection?
**Answer:** A TCP connection is a logical, full-duplex communication session established between a client socket and a server socket identified by `(Client IP, Client Port, Server IP, Server Port)`. It is created via a three-way handshake and closed via a four-way termination (`FIN`/`ACK`).

---

### 8. What is `ServerSocket` in Java?
**Answer:** `ServerSocket` (`java.net.ServerSocket`) is a Java class used on the **server side** to bind to a specific TCP port (e.g., `5000`) and listen for incoming client connection requests. Its `accept()` method waits until a client connects and then returns a `Socket` object for that client.

---

### 9. What is `Socket` in Java?
**Answer:** `Socket` (`java.net.Socket`) represents an active **TCP communication endpoint** on either the client or the server. Using a `Socket`, a program obtains an `InputStream` to read incoming data and an `OutputStream` to send outgoing data.

---

### 10. What is an IP address?
**Answer:** An IP (Internet Protocol) address is a unique numerical label (such as `192.168.1.10` in IPv4 or `127.0.0.1` for loopback) assigned to a device on a network so packets can be routed to the correct machine.

---

### 11. What is a port number?
**Answer:** A port number is a 16-bit integer (`0` to `65535`) that identifies a specific application or service running on a device. While an IP address identifies the **machine**, the port number identifies the **process** on that machine.

---

### 12. What is `localhost` (`127.0.0.1`)?
**Answer:** `localhost` (IPv4 address `127.0.0.1`) is the **loopback address** of the local computer. It allows a client and server running on the same laptop to communicate through the TCP/IP network stack without needing an external network or router.

---

### 13. What is port `5000` in our project?
**Answer:** Port `5000` is the default TCP port on which the ATLAS Server listens for incoming client connections. It is a user/unregistered port (above well-known ports `0–1023`), so it does not conflict with standard services like HTTP (`80`) or HTTPS (`443`).

---

### 14. What is client-server architecture?
**Answer:** Client-server architecture is a network model where tasks are divided between **servers** (service providers that wait for requests and process them) and **clients** (service requesters that initiate connections and display results). In ATLAS, all command processing happens on the server.

---

### 15. What is multithreading, and why is it used in ATLAS Server?
**Answer:** Multithreading is the ability of a program to execute multiple threads concurrently within a single process. In ATLAS Server, the main accept loop spawns a separate `ClientHandler` thread (managed by `ExecutorService`) for each connected client so multiple clients can send commands simultaneously without blocking one another or freezing the Swing GUI.

---

### 16. What is `InputStream`?
**Answer:** `InputStream` (`java.io.InputStream`) is an abstract byte stream class used to **read incoming bytes** from a source such as a TCP `Socket` (`socket.getInputStream()`). In ATLAS, we wrap it with `InputStreamReader` and `BufferedReader` to read text commands line by line.

---

### 17. What is `OutputStream`?
**Answer:** `OutputStream` (`java.io.OutputStream`) is an abstract byte stream class used to **write outgoing bytes** to a destination such as a TCP `Socket` (`socket.getOutputStream()`). In ATLAS, we wrap it with `OutputStreamWriter` and `PrintWriter` to send text responses easily.

---

### 18. How does the client communicate with the server in ATLAS?
**Answer:**
1. The client opens a TCP `Socket` to the server's IP (`127.0.0.1`) and port (`5000`).
2. When the user enters a command, the client sends it as a line of UTF-8 text via `PrintWriter`.
3. The server's `ClientHandler` reads the line via `BufferedReader`, passes it to `CommandHandler`, and sends back the response lines followed by `<<END>>`.
4. The client's background listener thread reads the response lines until `<<END>>` and displays them in the chat console.

---

### 19. Can multiple clients connect to one server at the same time?
**Answer:** **Yes.** `AtlasServer` accepts each incoming connection in a loop and hands the new `Socket` to a `ClientHandler` running on an `ExecutorService` thread pool. Each client has its own independent socket, streams, and thread.

---

### 20. What happens when one client disconnects?
**Answer:** When a client sends `exit` or closes its window, only that client's `ClientHandler` exits its read loop, closes its `Socket`, and notifies `AtlasServer` to decrement the connected client count and log `CLIENT DISCONNECTED`. The `ServerSocket` remains open, and all other connected clients continue working normally.

---

### 21. Why do we use `SwingUtilities.invokeLater()` in a socket application?
**Answer:** Java Swing components are not thread-safe and must only be updated on the **Event Dispatch Thread (EDT)**. Because socket reading/accepting runs on background threads, `SwingUtilities.invokeLater()` safely schedules UI updates (logs, client count, chat messages) onto the EDT without race conditions or UI freezes.

---

### 22. Why did we use `<<END>>` at the end of server responses?
**Answer:** Some commands like `help`, `about`, and `status` return multiple lines. Since `BufferedReader.readLine()` reads one line at a time, `<<END>>` acts as a simple framing delimiter so the client knows exactly when the full multi-line response has finished arriving.
