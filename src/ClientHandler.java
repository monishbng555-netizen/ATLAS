import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * ClientHandler handles TCP communication with a single connected client on its own thread.
 */
public class ClientHandler implements Runnable {

    public static final String END_MARKER = "<<END>>";

    private final int clientId;
    private final Socket socket;
    private final CommandProcessor commandProcessor;
    private final ServerCallback callback;
    private final int serverPort;
    private volatile boolean closed = false;

    /**
     * Callback interface for notifying AtlasServer of connection events and logs.
     */
    public interface ServerCallback {
        void onClientConnected(ClientHandler handler);
        void onCommandReceived(ClientHandler handler, String command);
        void onResponseSent(ClientHandler handler, String response);
        void onClientDisconnected(ClientHandler handler);
        int getActiveClientCount();
    }

    public ClientHandler(
            int clientId,
            Socket socket,
            CommandProcessor commandProcessor,
            ServerCallback callback,
            int serverPort
    ) {
        this.clientId = clientId;
        this.socket = socket;
        this.commandProcessor = commandProcessor;
        this.callback = callback;
        this.serverPort = serverPort;
    }

    public int getClientId() {
        return clientId;
    }

    public String getClientAddress() {
        return socket.getInetAddress().getHostAddress();
    }

    public int getClientPort() {
        return socket.getPort();
    }

    @Override
    public void run() {
        callback.onClientConnected(this);

        try {
            InputStream inputStream = socket.getInputStream();
            OutputStream outputStream = socket.getOutputStream();

            BufferedReader in = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8), true);

            // Send initial welcome banner upon TCP connection
            String welcome = "Connected to ATLAS Server Successfully! Type HELP to view available commands.";
            sendFramedResponse(out, welcome);

            String request;
            while (!closed && (request = in.readLine()) != null) {
                callback.onCommandReceived(this, request);

                CommandProcessor.CommandResult result = commandProcessor.processCommand(
                        request,
                        clientId,
                        getClientAddress(),
                        serverPort,
                        callback.getActiveClientCount()
                );

                sendFramedResponse(out, result.getResponse());
                callback.onResponseSent(this, result.getResponse());

                if (result.shouldDisconnect()) {
                    break;
                }
            }
        } catch (IOException e) {
            if (!closed) {
                System.err.println("[Client #" + clientId + "] Connection error: " + e.getMessage());
            }
        } finally {
            close();
            callback.onClientDisconnected(this);
        }
    }

    private void sendFramedResponse(PrintWriter out, String response) {
        String[] lines = response.split("\\R", -1);
        for (String line : lines) {
            out.println(line);
        }
        out.println(END_MARKER);
        out.flush();
    }

    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            if (!socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }
}
