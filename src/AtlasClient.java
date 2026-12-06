import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * AtlasClient handles genuine TCP Socket networking with AtlasServer.
 * It is completely separate from AtlasGUI and can also be run directly in the terminal.
 *
 * Networking Sequence:
 * 1. Create Socket
 * 2. Connect to server (default localhost:5000)
 * 3. Send commands via OutputStream / PrintWriter
 * 4. Receive responses via InputStream / BufferedReader
 * 5. Close connection safely
 */
public class AtlasClient {

    public static final String DEFAULT_HOST = "127.0.0.1";
    public static final int DEFAULT_PORT = 5000;
    private static final int CONNECT_TIMEOUT_MS = 3000;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private volatile boolean connected = false;

    /**
     * Connects to the ATLAS TCP Server and returns the server's welcome message.
     */
    public String connect(String host, int port) throws IOException {
        if (connected) {
            disconnect();
        }

        // 1 & 2. Create Socket and connect to server
        Socket newSocket = new Socket();
        newSocket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);

        InputStream inputStream = newSocket.getInputStream();
        OutputStream outputStream = newSocket.getOutputStream();

        this.socket = newSocket;
        this.in = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        this.out = new PrintWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8), true);
        this.connected = true;

        // Read initial welcome banner sent by the server
        String welcome = readResponse();
        return welcome != null ? welcome : "Connected to ATLAS Server.";
    }

    /**
     * Sends a single command line to the ATLAS Server over the TCP socket.
     */
    public void sendCommand(String command) throws IOException {
        if (!isConnected() || out == null) {
            throw new IOException("Not connected to ATLAS Server.");
        }
        out.println(command);
        out.flush();
        if (out.checkError()) {
            disconnect();
            throw new IOException("Failed to send command over TCP socket.");
        }
    }

    /**
     * Reads one complete framed response from the server (terminated by <<END>>).
     *
     * @return the response text, or null if the server closed the connection
     */
    public String readResponse() throws IOException {
        BufferedReader reader = this.in;
        if (reader == null) {
            return null;
        }

        StringBuilder response = new StringBuilder();
        String line;
        boolean receivedAnyLine = false;

        while ((line = reader.readLine()) != null) {
            receivedAnyLine = true;
            if (ClientHandler.END_MARKER.equals(line)) {
                return response.toString();
            }
            if (response.length() > 0) {
                response.append('\n');
            }
            response.append(line);
        }

        // Stream reached EOF (server disconnected)
        disconnect();
        return receivedAnyLine && response.length() > 0 ? response.toString() : null;
    }

    /**
     * Convenience method for synchronous request-response over TCP.
     */
    public String sendAndReceive(String command) throws IOException {
        sendCommand(command);
        return readResponse();
    }

    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed() && socket.isConnected();
    }

    /**
     * Closes streams and the TCP socket safely.
     */
    public synchronized void disconnect() {
        connected = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        socket = null;
        in = null;
        out = null;
    }

    /**
     * Terminal-based interactive TCP client entry point.
     */
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = DEFAULT_PORT;
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port '" + args[1] + "'. Using default port " + DEFAULT_PORT);
            }
        }

        System.out.println("============================================================");
        System.out.println("  ATLAS CLIENT - Advanced Technology Linked Assistant System");
        System.out.println("============================================================");
        System.out.println("Connecting to ATLAS Server at " + host + ":" + port + "...");

        AtlasClient client = new AtlasClient();
        try {
            String welcome = client.connect(host, port);
            System.out.println("\n[ATLAS] " + welcome + "\n");

            BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            while (client.isConnected()) {
                System.out.print("ATLAS > ");
                String input = console.readLine();
                if (input == null) {
                    client.sendCommand("EXIT");
                    break;
                }
                if (input.trim().isEmpty()) {
                    continue;
                }

                String response = client.sendAndReceive(input);
                if (response == null) {
                    System.out.println("\n[SYSTEM] Server closed the connection.");
                    break;
                }

                System.out.println("\n" + response + "\n");

                if ("EXIT".equalsIgnoreCase(input.trim())) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Unable to connect or communicate with server: " + e.getMessage());
            System.err.println("Please ensure AtlasServer is running on " + host + ":" + port + ".");
        } finally {
            client.disconnect();
            System.out.println("[SYSTEM] Disconnected safely from ATLAS Server.");
        }
    }
}
