import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * CommandProcessor evaluates all predefined ATLAS commands strictly on the server side.
 * Arbitrary operating-system commands are never executed.
 */
public class CommandProcessor {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.ENGLISH);

    private final Calculator calculator = new Calculator();
    private final FileService fileService;

    public CommandProcessor(FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * Encapsulates the server response text and whether the client session should close.
     */
    public static class CommandResult {
        private final String response;
        private final boolean disconnect;

        public CommandResult(String response, boolean disconnect) {
            this.response = response;
            this.disconnect = disconnect;
        }

        public String getResponse() {
            return response;
        }

        public boolean shouldDisconnect() {
            return disconnect;
        }
    }

    /**
     * Processes a single client command line received over TCP.
     *
     * @param rawInput the command text sent by the client
     * @param clientId server-assigned ID of the client
     * @param clientAddress remote IP address of the client
     * @param serverPort TCP port the server is bound to
     * @param activeClients current number of connected clients
     * @return CommandResult containing the server response and disconnect flag
     */
    public CommandResult processCommand(
            String rawInput,
            int clientId,
            String clientAddress,
            int serverPort,
            int activeClients
    ) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return new CommandResult("Error: Empty command. Type HELP to see available commands.", false);
        }

        String trimmed = rawInput.trim();
        String[] parts = trimmed.split("\\s+", 2);
        String command = parts[0].toUpperCase(Locale.ENGLISH);
        String argument = parts.length > 1 ? parts[1].trim() : "";

        switch (command) {
            case "HELP":
                return new CommandResult(buildHelpMessage(), false);

            case "HELLO":
                return new CommandResult("Hello! Welcome to ATLAS. How can I help you?", false);

            case "TIME":
                return new CommandResult(
                        "Server Time: " + LocalTime.now().format(TIME_FORMATTER),
                        false
                );

            case "DATE":
                LocalDate today = LocalDate.now();
                return new CommandResult(
                        "Server Date: " + today.format(DATE_FORMATTER) + " (" + today + ")",
                        false
                );

            case "CALCULATE":
                return new CommandResult(calculator.evaluate(argument), false);

            case "LS":
            case "DIR":
                return new CommandResult(fileService.listSharedFilesDetailed(argument), false);

            case "PWD":
                return new CommandResult("Current Server Directory: /shared_files (Sandboxed)", false);

            case "FILE":
            case "CAT":
                return new CommandResult(fileService.readSharedFile(argument), false);

            case "ECHO":
                return new CommandResult(
                        argument.isEmpty() ? "Usage: ECHO <message>" : "Echo: " + argument,
                        false
                );

            case "PING":
                return new CommandResult("PONG! TCP connection to ATLAS Server is active.", false);

            case "WHOAMI":
                return new CommandResult(
                        "Session Identity: Client #" + clientId + " (IP: " + clientAddress + ", Port: " + serverPort + ")",
                        false
                );

            case "STATUS":
                String statusText = String.join("\n",
                        "ATLAS Server Status : CONNECTED / RUNNING",
                        "Protocol            : TCP (Java ServerSocket)",
                        "Server Port         : " + serverPort,
                        "Active Clients      : " + activeClients,
                        "Your Session        : Client #" + clientId + " (" + clientAddress + ")"
                );
                return new CommandResult(statusText, false);

            case "EXIT":
                return new CommandResult("Goodbye! Disconnecting safely from ATLAS Server.", true);

            default:
                return new CommandResult(
                        "Invalid command: '" + trimmed + "'. Type HELP to see available commands.",
                        false
                );
        }
    }

    private String buildHelpMessage() {
        return String.join("\n",
                "Available ATLAS Commands:",
                "  HELP                         - Display all available commands",
                "  HELLO                        - Greet the ATLAS assistant",
                "  LS / DIR                     - List files inside the server's shared_files directory",
                "  PWD                          - Show current sandboxed server directory",
                "  FILE <filename>              - Read a file from shared_files (e.g., FILE welcome.txt)",
                "  CAT <filename>               - Alias for FILE <filename> (e.g., CAT about.txt)",
                "  TIME                         - Get current time from the server",
                "  DATE                         - Get current date from the server",
                "  CALCULATE <a op b>           - Arithmetic (+, -, *, /), e.g., CALCULATE 25 * 4",
                "  ECHO <text>                  - Echo a message back from the server",
                "  PING                         - Check TCP server responsiveness",
                "  WHOAMI                       - Show your client session ID and IP",
                "  STATUS                       - View server and TCP connection status",
                "  EXIT                         - Disconnect safely from the server"
        );
    }
}
