package coe817.project.server;

import coe817.project.common.BankConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Bank Server GUI — styled to match ATMClientUI palette.
 * Shows a live activity log with timestamps and a status header bar.
 */
public class BankServerUI extends JFrame {

    private static final Color NAVY      = new Color(0,  53, 128);
    private static final Color NAVY_DARK = new Color(0,  36,  90);
    private static final Color BG        = new Color(245, 247, 252);
    private static final Color LOG_BG    = new Color(18,  28,  48);
    private static final Color LOG_FG    = new Color(180, 220, 255);
    private static final Color OK_COLOR  = new Color(0,  200, 130);
    private static final Color ERR_COLOR = new Color(255, 100,  80);

    private static final Font FONT_BRAND = new Font(Font.SANS_SERIF, Font.BOLD,  20);
    private static final Font FONT_SUB   = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final Font FONT_MONO  = new Font(Font.MONOSPACED, Font.PLAIN, 12);
    private static final Font FONT_HDR   = new Font(Font.SANS_SERIF, Font.BOLD,  13);

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JTextArea logArea;
    private final JLabel    connectionCount;
    private int             connCount = 0;

    public BankServerUI() {
        setTitle("SecureBank — Bank Server");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(680, 500);
        setMinimumSize(new Dimension(500, 380));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        // ── top bar ───────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(NAVY);
        topBar.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel brand = new JLabel("SecureBank  \u2014  Bank Server");
        brand.setFont(FONT_BRAND);
        brand.setForeground(Color.WHITE);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightInfo.setOpaque(false);

        JLabel portLbl = new JLabel("Port: " + BankConfig.PORT);
        portLbl.setFont(FONT_SUB);
        portLbl.setForeground(new Color(160, 200, 255));

        connectionCount = new JLabel("Connections: 0");
        connectionCount.setFont(FONT_SUB);
        connectionCount.setForeground(new Color(0, 200, 130));

        rightInfo.add(portLbl);
        rightInfo.add(connectionCount);
        topBar.add(brand,     BorderLayout.WEST);
        topBar.add(rightInfo, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ── log area ──────────────────────────────────────────────────────────
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BG);
        centerPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel logTitle = new JLabel("Activity Log");
        logTitle.setFont(FONT_HDR);
        logTitle.setForeground(NAVY);
        logTitle.setBorder(new EmptyBorder(0, 0, 8, 0));
        centerPanel.add(logTitle, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(FONT_MONO);
        logArea.setBackground(LOG_BG);
        logArea.setForeground(LOG_FG);
        logArea.setMargin(new Insets(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(NAVY_DARK, 1, true));
        centerPanel.add(scroll, BorderLayout.CENTER);

        // ── bottom status bar ─────────────────────────────────────────────────
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        statusBar.setBackground(new Color(230, 234, 245));
        statusBar.setBorder(new EmptyBorder(2, 8, 2, 8));

        JLabel dot = new JLabel("\u25CF  Listening");   // ● Listening
        dot.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        dot.setForeground(OK_COLOR);
        statusBar.add(dot);

        centerPanel.add(statusBar, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    /** Append a timestamped line to the activity log. */
    public void append(String line) {
        SwingUtilities.invokeLater(() -> {
            String ts = LocalTime.now().format(TIME_FMT);
            logArea.append("[" + ts + "]  " + line + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    /** Increment the active-connection counter in the header. */
    public void incrementConnections() {
        SwingUtilities.invokeLater(() -> {
            connCount++;
            connectionCount.setText("Connections: " + connCount);
        });
    }

    /** Decrement the active-connection counter in the header. */
    public void decrementConnections() {
        SwingUtilities.invokeLater(() -> {
            connCount = Math.max(0, connCount - 1);
            connectionCount.setText("Connections: " + connCount);
        });
    }

    public void showUI() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
