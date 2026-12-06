# ATLAS Presentation Guide (What to Say Tomorrow)

Do not worry—even if you are new to Java, this project is very easy to explain in **4–5 minutes**. Follow this guide slide by slide.

---

## 1. The One-Sentence Summary (Memorize This!)
> *"My project is **ATLAS (Advanced Technology Linked Assistant System)**. It is a Client–Server desktop application built in Java using **TCP Socket Programming**, where a client sends commands to a server over port 5000, the server processes every command safely on its side, and sends the result back."*

---

## 2. What to Say for Each Slide

### Slide 1 — Title
- *"Good morning everyone. Today I am presenting my Computer Networks project: **ATLAS – Design and Implementation of a TCP-Based Client–Server Command Assistant Using Java Socket Programming**."*

### Slide 2 — Introduction
- *"Our project has two independent Java applications: **ATLAS Server** and **ATLAS Client**."*
- *"It works just like our Socket Programming Lab 5 program, except instead of sending just one plain text line in C, we built a full command assistant in Java with both a terminal client and a dark-themed Swing GUI."*

### Slide 3 — Problem Statement
- *"Basic command-line socket demos only show a single echo message, so it is hard to see how real servers handle multiple clients, commands, and files at the same time."*
- *"ATLAS makes TCP networking easy to see live—you can watch the client send commands and watch the server log every request and reply in real time."*

### Slide 4 — Objectives
- *"Our main objectives were:"*
  1. *"Use genuine **TCP sockets** (`ServerSocket` and `Socket`), not UDP or fake simulated data."*
  2. *"Keep the **GUI (`AtlasGUI`) separate from the networking (`AtlasClient`)**."*
  3. *"Run **all command logic on the server side**, never on the client."*
  4. *"Keep it **secure**—block OS commands and block file access outside `shared_files`."*
  5. *"Support **multiple clients at the same time** using threads."*

### Slide 5 — Technologies Used
- *"We used **Core Java (JDK 21)**, **TCP Sockets (`ServerSocket`, `Socket`)**, **`BufferedReader` and `PrintWriter`** for reading and writing over `InputStream` and `OutputStream`, **`ExecutorService`** for multithreading, and **Java Swing** for the GUI."*
- *"There are no external APIs, no AI APIs, and no internet connection needed—everything runs locally on `127.0.0.1` port `5000`."*

### Slide 6 — System Architecture (Point to the Diagram)
- *"On the left is the Client side: `AtlasGUI` is only the screen. It calls `AtlasClient`, which opens a real TCP `Socket` to `127.0.0.1:5000`."*
- *"On the right is the Server side: `AtlasServer` opens a `ServerSocket` on port `5000`. Whenever a client connects, `AtlasServer` creates a `ClientHandler` thread for that client so multiple clients can work simultaneously."*
- *"Each `ClientHandler` sends the command to `CommandProcessor`, which calls `Calculator` for math or `FileService` for files inside `shared_files/`."*

### Slide 7 — How the Code Works (Simple Explanation of Each File)
If faculty asks *"What does each file do?"*, give this 1-line answer per file:
- **`AtlasServer.java`**: *"Starts the TCP server on port 5000, waits for clients using `accept()`, and prints live logs in the terminal."*
- **`ClientHandler.java`**: *"Runs on a separate thread for each client, reads commands using `BufferedReader`, and sends responses back using `PrintWriter`."*
- **`CommandProcessor.java`**: *"Checks what command the user typed (`HELP`, `LS`, `TIME`, `DATE`, `CALCULATE`, `FILE`, `STATUS`, `EXIT`, etc.) and generates the server response."*
- **`FileService.java`**: *"Reads text files only from the `shared_files` folder and blocks hackers or invalid paths like `../`."*
- **`Calculator.java`**: *"Safely solves `+`, `-`, `*`, `/` and stops division by zero."*
- **`AtlasClient.java`**: *"Handles the TCP socket connection from the client side (`connect`, `sendCommand`, `readResponse`, `disconnect`)."*
- **`AtlasGUI.java`**: *"Creates the dark-themed Swing window and sends user commands through `AtlasClient`."*

### Slide 8 — Live Demo Script (What to Click & Type Live)
Before your turn, open **2 terminals** in VS Code inside `C:\Users\91911\OneDrive\Desktop\cn project`:

1. **In Terminal 1 (Server):**
   ```powershell
   java -cp ATLAS\bin AtlasServer
   ```
   Say: *"First I start the ATLAS Server. It binds to TCP port 5000 and waits for connections."*

2. **In Terminal 2 (Client GUI):**
   ```powershell
   java -cp ATLAS\bin AtlasGUI
   ```
   Say: *"Next I launch the ATLAS GUI. It automatically connects over TCP to `127.0.0.1:5000` and shows `CONNECTED` in green."*

3. **Type these 6 commands one by one in the GUI (`ATLAS >` box):**
   - `HELP` -> *"Shows all supported commands."*
   - `LS` -> *"Lists the files in the server's `shared_files` folder."*
   - `CAT welcome.txt` -> *"Fetches `welcome.txt` from the server over TCP."*
   - `CALCULATE 100 + 200` -> *"Server calculates and returns `Result = 300`."*
   - `FILE ../README.md` -> *"Demonstrates security: access outside `shared_files` is denied."*
   - `STATUS` -> *"Shows server port and active client count."*

4. **Point to Terminal 1 (Server):**
   Say: *"Notice how every command I typed in the GUI immediately appeared in the Server terminal logs."*

5. **Finish with `EXIT`:**
   Type `EXIT` -> *"The client disconnects safely, and the server keeps running ready for the next client."*

### Slide 9 — Results
- *"All commands, error handling (like division by zero), path-traversal security, multi-client support, and both the CLI client and Swing GUI were compiled and tested cleanly."*

### Slide 10 — Conclusion
- *"In conclusion, ATLAS shows how TCP guarantees reliable, ordered communication in a Client–Server architecture using pure Java sockets. In the future, we can add SSL/TLS encryption and login authentication. Thank you—I am happy to answer any questions."*

---

## 3. Quick Answers to Likely Faculty Questions
1. **Why TCP and not UDP?**  
   *"Because TCP is connection-oriented and reliable—commands like `CALCULATE` or `FILE` must arrive completely and in exact order without packet loss."*
2. **Where is the port number defined?**  
   *"Default TCP port `5000` in `AtlasServer.java` and `AtlasClient.java`."*
3. **Why did you use `<<END>>` at the end of responses?**  
   *"Commands like `HELP` and `FILE` return multiple lines. `<<END>>` tells the client's `BufferedReader` that the full server response has finished."*
4. **How do you handle multiple clients at once?**  
   *"Using `ExecutorService` (`Executors.newCachedThreadPool()`) in `AtlasServer`, which runs each client in its own `ClientHandler` thread."*
5. **What if someone tries `FILE ../something` or an OS command like `rm -rf`?**  
   *"`CommandProcessor` rejects any command not in the predefined `switch` list, and `FileService` rejects `..`, `/`, `\`, and `:` so nothing outside `shared_files` can be read."*
6. **Does the GUI fake the server responses?**  
   *"No—`AtlasGUI` uses `AtlasClient` to open a real TCP `Socket` to `AtlasServer`. If the server is stopped, the GUI shows `DISCONNECTED`."*
