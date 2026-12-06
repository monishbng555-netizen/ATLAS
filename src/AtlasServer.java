import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * AtlasServer is the TCP Server application for ATLAS
 * (Advanced Technology Linked Assistant System).
 *
 * Networking Sequence:
 * 1. Create ServerSocket
 * 2. Bind to TCP port (default 5000)
 * 3. Listen for incoming client connections
 * 4. Accept client Socket connections
 * 5. Delegate request/response handling to ClientHandler threads
 */
public class AtlasServer implements ClientHandler.ServerCallback {

    public static final int DEFAULT_PORT = 5000;
    private static final DateTimeFormatter LOG_TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final int port;
    private final FileService fileService;
    private final CommandProcessor commandProcessor;
    private final AtomicInteger nextClientId = new AtomicInteger(1);
    private final Map<Integer, ClientHandler> activeClients = new ConcurrentHashMap<>();

    private volatile boolean running = false;
    private ServerSocket serverSocket;
    private ExecutorService clientPool;

    public AtlasServer(int port) {
        this.port = port;
        this.fileService = new FileService();
        this.commandProcessor = new CommandProcessor(fileService);
    }

    /**
     * Starts the TCP server, binds to the configured port, and accepts clients in a loop.
     */
    public void start() throws IOException {
        // 1 & 2. Create ServerSocket and bind to port
        serverSocket = new ServerSocket(port);
        running = true;
        clientPool = Executors.newCachedThreadPool();

        log("============================================================");
        log("  ATLAS SERVER - Advanced Technology Linked Assistant System");
        log("============================================================");
        log("ServerSocket created and bound to TCP port " + port + ".");
        log("Shared files directory: " + fileService.getSharedDirPath());
        log("Listening for incoming client connections... (Press Ctrl+C to stop)");

        // 3 & 4. Listen for and accept incoming client connections
        while (running && !serverSocket.isClosed()) {
            try {
                Socket clientSocket = serverSocket.accept();
                int clientId = nextClientId.getAndIncrement();
                ClientHandler handler = new ClientHandler(clientId, clientSocket, commandProcessor, this, port);
                activeClients.put(clientId, handler);
                clientPool.execute(handler);
            } catch (IOException e) {
                if (running) {
                    log("Error accepting client connection: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Stops the server cleanly and closes all active client connections.
     */
    public void stop() {
        if (!running && serverSocket == null) {
            return;
        }
        running = false;
        log("Shutting down ATLAS Server...");

        for (ClientHandler handler : activeClients.values()) {
            handler.close();
        }
        activeClients.clear();

        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }

        if (clientPool != null) {
            clientPool.shutdownNow();
        }
        log("ATLAS Server stopped.");
    }

    private void log(String message) {
        String time = LocalTime.now().format(LOG_TIME);
        System.out.println("[" + time + "] [SERVER] " + message);
    }

    @Override
    public void onClientConnected(ClientHandler handler) {
        log("CLIENT CONNECTED -> Client #" + handler.getClientId()
                + " (" + handler.getClientAddress() + ":" + handler.getClientPort() + ")"
                + " | Active clients: " + activeClients.size());
    }

    @Override
    public void onCommandReceived(ClientHandler handler, String command) {
        log("[CLIENT #" + handler.getClientId() + " | " + handler.getClientAddress() + ":" + handler.getClientPort() + "] SENT COMMAND -> " + command);
    }

    @Override
    public void onResponseSent(ClientHandler handler, String response) {
        String summary = response.replaceAll("\\R", " | ");
        if (summary.length() > 140) {
            summary = summary.substring(0, 140) + "...";
        }
        log("[SERVER -> CLIENT #" + handler.getClientId() + "] RESPONSE -> " + summary);
    }

    @Override
    public void onClientDisconnected(ClientHandler handler) {
        boolean removed = activeClients.remove(handler.getClientId()) != null;
        if (removed || running) {
            log("CLIENT DISCONNECTED -> Client #" + handler.getClientId()
                    + " (" + handler.getClientAddress() + ":" + handler.getClientPort() + ")"
                    + " | Active clients: " + activeClients.size());
        }
    }

    @Override
    public int getActiveClientCount() {
        return activeClients.size();
    }

    public boolean isRunning() {
        return running;
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port argument '" + args[0] + "'. Using default port " + DEFAULT_PORT);
            }
        }

        AtlasServer server = new AtlasServer(port);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop, "ATLAS-Shutdown"));

        try {
            server.start();
        } catch (IOException e) {
            System.err.println("[SERVER ERROR] Could not start ATLAS Server on port " + port + ": " + e.getMessage());
        }
    }
}
