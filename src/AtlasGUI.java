import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * AtlasGUI provides a modern dark-themed Java Swing desktop interface for ATLAS.
 * All networking is delegated to AtlasClient over real TCP Socket connections.
 */
public class AtlasGUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Dark futuristic theme colors (black, dark navy, blue, cyan)
    private static final Color BG_BLACK = new Color(8, 12, 24);
    private static final Color BG_NAVY = new Color(15, 23, 42);
    private static final Color BG_CARD = new Color(20, 31, 56);
    private static final Color BG_CONSOLE = new Color(6, 10, 20);
    private static final Color BORDER_BLUE = new Color(37, 68, 118);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_CYAN = new Color(34, 211, 238);
    private static final Color COLOR_CONNECTED = new Color(16, 185, 129);
    private static final Color COLOR_DISCONNECTED = new Color(239, 68, 68);
    private static final Color COLOR_WARNING = new Color(245, 158, 11);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);

    // GUI Components
    private JLabel statusIndicatorLabel;
    private JTextField hostField;
    private JTextField portField;
    private JButton connectButton;
    private JButton disconnectButton;
    private JTextPane outputArea;
    private JTextField commandInputField;
    private JButton sendButton;
    private JButton clearButton;

    // Separate TCP networking client
    private final AtlasClient tcpClient = new AtlasClient();
    private volatile boolean manualDisconnect = false;

    public AtlasGUI() {
        super("ATLAS - Advanced Technology Linked Assistant System");
        initUI();
        // Attempt an automatic initial TCP connection on startup without freezing the GUI
        connectToServer();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(900, 660);
        setMinimumSize(new Dimension(760, 540));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnectFromServer(true);
                dispose();
                System.exit(0);
            }
        });

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_BLACK);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(buildHeaderPanel(), BorderLayout.NORTH);
        root.add(buildOutputPanel(), BorderLayout.CENTER);
        root.add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(12, 10));
        header.setBackground(BG_NAVY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));

        // Top branding + status row
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);

        JPanel branding = new JPanel();
        branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));
        branding.setOpaque(false);

        JLabel titleLabel = new JLabel("ATLAS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(ACCENT_CYAN);

        JLabel fullFormLabel = new JLabel("Advanced Technology Linked Assistant System");
        fullFormLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        fullFormLabel.setForeground(TEXT_MUTED);

        branding.add(titleLabel);
        branding.add(Box.createVerticalStrut(2));
        branding.add(fullFormLabel);

        // Connection status badge
        JPanel statusCard = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        statusCard.setBackground(BG_CARD);
        statusCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                new EmptyBorder(6, 14, 6, 14)
        ));

        JLabel statusCaption = new JLabel("CONNECTION:");
        statusCaption.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusCaption.setForeground(TEXT_MUTED);

        statusIndicatorLabel = new JLabel("DISCONNECTED");
        statusIndicatorLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusIndicatorLabel.setForeground(COLOR_DISCONNECTED);

        statusCard.add(statusCaption);
        statusCard.add(statusIndicatorLabel);

        topRow.add(branding, BorderLayout.WEST);
        topRow.add(statusCard, BorderLayout.EAST);

        // Server connection bar
        JPanel connectionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        connectionBar.setOpaque(false);
        connectionBar.setBorder(new EmptyBorder(8, 0, 0, 0));

        JLabel hostLbl = new JLabel("Server IP:");
        hostLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        hostLbl.setForeground(TEXT_LIGHT);

        hostField = createTextField(AtlasClient.DEFAULT_HOST, 13);

        JLabel portLbl = new JLabel("Port:");
        portLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        portLbl.setForeground(TEXT_LIGHT);

        portField = createTextField(String.valueOf(AtlasClient.DEFAULT_PORT), 6);
        portField.setHorizontalAlignment(SwingConstants.CENTER);

        connectButton = createButton("Connect", ACCENT_BLUE, Color.WHITE);
        disconnectButton = createButton("Disconnect", COLOR_DISCONNECTED, Color.WHITE);
        disconnectButton.setEnabled(false);

        connectButton.addActionListener(e -> connectToServer());
        disconnectButton.addActionListener(e -> disconnectFromServer(true));

        connectionBar.add(hostLbl);
        connectionBar.add(hostField);
        connectionBar.add(portLbl);
        connectionBar.add(portField);
        connectionBar.add(connectButton);
        connectionBar.add(disconnectButton);

        header.add(topRow, BorderLayout.NORTH);
        header.add(connectionBar, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 8));
        panel.setBackground(BG_NAVY);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                new EmptyBorder(10, 14, 12, 14)
        ));

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);

        JLabel title = new JLabel("TCP TERMINAL OUTPUT & SERVER RESPONSES");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(ACCENT_CYAN);

        clearButton = createButton("Clear", BG_CARD, ACCENT_CYAN);
        clearButton.addActionListener(e -> outputArea.setText(""));

        titleBar.add(title, BorderLayout.WEST);
        titleBar.add(clearButton, BorderLayout.EAST);

        outputArea = new JTextPane();
        outputArea.setEditable(false);
        outputArea.setBackground(BG_CONSOLE);
        outputArea.setForeground(TEXT_LIGHT);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        outputArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_BLUE, 1));
        scrollPane.getViewport().setBackground(BG_CONSOLE);

        panel.add(titleBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);

        JPanel inputBar = new JPanel(new BorderLayout(10, 0));
        inputBar.setBackground(BG_NAVY);
        inputBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel promptLbl = new JLabel("ATLAS >");
        promptLbl.setFont(new Font("Consolas", Font.BOLD, 15));
        promptLbl.setForeground(ACCENT_CYAN);

        commandInputField = createTextField("", 40);
        commandInputField.setEnabled(false);
        commandInputField.addActionListener(e -> sendCommand());

        sendButton = createButton("Send", ACCENT_BLUE, Color.WHITE);
        sendButton.setEnabled(false);
        sendButton.setPreferredSize(new Dimension(110, 38));
        sendButton.addActionListener(e -> sendCommand());

        inputBar.add(promptLbl, BorderLayout.WEST);
        inputBar.add(commandInputField, BorderLayout.CENTER);
        inputBar.add(sendButton, BorderLayout.EAST);

        JLabel hintLabel = new JLabel(
                "Commands: HELP | LS | PWD | CAT <file> | FILE <file> | TIME | DATE | CALCULATE <a op b> | PING | ECHO | WHOAMI | STATUS | EXIT"
        );
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hintLabel.setForeground(TEXT_MUTED);

        bottom.add(inputBar, BorderLayout.CENTER);
        bottom.add(hintLabel, BorderLayout.SOUTH);
        return bottom;
    }

    private JTextField createTextField(String initial, int cols) {
        JTextField field = new JTextField(initial, cols);
        field.setFont(new Font("Consolas", Font.PLAIN, 14));
        field.setBackground(BG_CONSOLE);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(ACCENT_CYAN);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                new EmptyBorder(7, 10, 7, 10)
        ));
        return field;
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                new EmptyBorder(7, 16, 7, 16)
        ));
        return btn;
    }

    private void connectToServer() {
        if (tcpClient.isConnected()) {
            return;
        }

        String host = hostField.getText().trim();
        if (host.isEmpty()) {
            appendNotice("Please enter a valid Server IP address.", COLOR_WARNING);
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("Out of range");
            }
        } catch (NumberFormatException ex) {
            appendNotice("Invalid port number. Enter a TCP port between 1 and 65535.", COLOR_WARNING);
            return;
        }

        manualDisconnect = false;
        connectButton.setEnabled(false);
        statusIndicatorLabel.setText("CONNECTING...");
        statusIndicatorLabel.setForeground(COLOR_WARNING);

        Thread worker = new Thread(() -> {
            try {
                String welcome = tcpClient.connect(host, port);
                SwingUtilities.invokeLater(() -> {
                    setConnectedUI(host, port);
                    appendNotice("TCP connection established with " + host + ":" + port + ".", COLOR_CONNECTED);
                    appendServerResponse(welcome);
                });
                listenForServerResponses();
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> {
                    setDisconnectedUI();
                    appendNotice(
                            "Unable to connect to ATLAS Server (" + host + ":" + port + "). "
                                    + "Ensure AtlasServer is running and click Connect.",
                            COLOR_DISCONNECTED
                    );
                });
            }
        }, "ATLAS-GUI-Connect");
        worker.start();
    }

    private void listenForServerResponses() {
        try {
            while (tcpClient.isConnected()) {
                String response = tcpClient.readResponse();
                if (response == null) {
                    break;
                }
                appendServerResponse(response);
            }
        } catch (IOException ignored) {
        } finally {
            tcpClient.disconnect();
            SwingUtilities.invokeLater(() -> {
                setDisconnectedUI();
                if (!manualDisconnect) {
                    appendNotice("Disconnected from ATLAS Server.", COLOR_WARNING);
                }
            });
        }
    }

    private void sendCommand() {
        String command = commandInputField.getText().trim();
        if (command.isEmpty()) {
            return;
        }
        if (!tcpClient.isConnected()) {
            appendNotice("Not connected to ATLAS Server. Click Connect first.", COLOR_DISCONNECTED);
            return;
        }

        commandInputField.setText("");
        appendUserCommand(command);

        Thread sender = new Thread(() -> {
            try {
                tcpClient.sendCommand(command);
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> {
                    setDisconnectedUI();
                    appendNotice("Connection lost while sending command: " + ex.getMessage(), COLOR_DISCONNECTED);
                });
            }
        }, "ATLAS-GUI-Send");
        sender.start();
    }

    private void disconnectFromServer(boolean userInitiated) {
        manualDisconnect = userInitiated;
        boolean wasConnected = tcpClient.isConnected();

        if (userInitiated && wasConnected) {
            Thread disconnectThread = new Thread(() -> {
                try {
                    tcpClient.sendCommand("EXIT");
                } catch (IOException ignored) {
                } finally {
                    tcpClient.disconnect();
                }
            }, "ATLAS-GUI-Disconnect");
            disconnectThread.start();
        } else {
            tcpClient.disconnect();
        }

        SwingUtilities.invokeLater(() -> {
            setDisconnectedUI();
            if (wasConnected && userInitiated) {
                appendNotice("Disconnected safely from ATLAS Server.", COLOR_WARNING);
            }
        });
    }

    private void setConnectedUI(String host, int port) {
        statusIndicatorLabel.setText("CONNECTED (" + host + ":" + port + ")");
        statusIndicatorLabel.setForeground(COLOR_CONNECTED);
        hostField.setEnabled(false);
        portField.setEnabled(false);
        connectButton.setEnabled(false);
        disconnectButton.setEnabled(true);
        commandInputField.setEnabled(true);
        sendButton.setEnabled(true);
        commandInputField.requestFocusInWindow();
    }

    private void setDisconnectedUI() {
        statusIndicatorLabel.setText("DISCONNECTED");
        statusIndicatorLabel.setForeground(COLOR_DISCONNECTED);
        hostField.setEnabled(true);
        portField.setEnabled(true);
        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
        commandInputField.setEnabled(false);
        sendButton.setEnabled(false);
    }

    private void appendUserCommand(String command) {
        String time = LocalTime.now().format(TIME_FMT);
        SwingUtilities.invokeLater(() -> {
            appendStyled("[" + time + "] You > ", ACCENT_CYAN, true);
            appendStyled(command + "\n", TEXT_LIGHT, false);
        });
    }

    private void appendServerResponse(String response) {
        String time = LocalTime.now().format(TIME_FMT);
        SwingUtilities.invokeLater(() -> {
            appendStyled("[" + time + "] ATLAS:\n", COLOR_CONNECTED, true);
            appendStyled(response + "\n\n", TEXT_LIGHT, false);
        });
    }

    private void appendNotice(String message, Color color) {
        String time = LocalTime.now().format(TIME_FMT);
        SwingUtilities.invokeLater(() ->
                appendStyled("[" + time + "] [STATUS] " + message + "\n\n", color, true)
        );
    }

    private void appendStyled(String text, Color color, boolean bold) {
        StyledDocument doc = outputArea.getStyledDocument();
        SimpleAttributeSet attrs = new SimpleAttributeSet();
        StyleConstants.setForeground(attrs, color);
        StyleConstants.setBold(attrs, bold);
        try {
            doc.insertString(doc.getLength(), text, attrs);
            outputArea.setCaretPosition(doc.getLength());
        } catch (BadLocationException ignored) {
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            AtlasGUI gui = new AtlasGUI();
            gui.setVisible(true);
        });
    }
}
