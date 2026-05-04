package coe817.project.tools;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * ScreenshotCapture — renders every UI screen to a PNG file.
 *
 * Builds mock frames with pre-filled demo data (no server connection needed).
 * Outputs PNGs to:  report/figures/screenshots/
 *
 * Usage (from Project/ directory):
 *   java -cp build coe817.project.tools.ScreenshotCapture
 *
 * Or use the provided capture_screenshots.bat / .ps1 scripts.
 */
public class ScreenshotCapture {

    // ── palette (mirrors ATMClientUI) ─────────────────────────────────────────
    static final Color NAVY       = new Color(0,  53, 128);
    static final Color NAVY_DARK  = new Color(0,  36,  90);
    static final Color NAVY_LIGHT = new Color(26, 111, 181);
    static final Color ACCENT     = new Color(0, 168, 107);
    static final Color DANGER     = new Color(192,  57,  43);
    static final Color BG         = new Color(245, 247, 252);
    static final Color CARD_BG    = Color.WHITE;
    static final Color FIELD_BG   = new Color(250, 251, 255);
    static final Color LOG_BG     = new Color(18,  28,  48);
    static final Color LOG_FG     = new Color(180, 220, 255);
    static final Color BORDER_COL = new Color(210, 218, 235);

    // ── fonts ─────────────────────────────────────────────────────────────────
    static final Font FONT_BRAND  = new Font(Font.SANS_SERIF, Font.BOLD,  22);
    static final Font FONT_TITLE  = new Font(Font.SANS_SERIF, Font.BOLD,  16);
    static final Font FONT_LABEL  = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    static final Font FONT_FIELD  = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    static final Font FONT_BTN    = new Font(Font.SANS_SERIF, Font.BOLD,  13);
    static final Font FONT_MONO   = new Font(Font.MONOSPACED, Font.PLAIN, 12);
    static final Font FONT_BAL    = new Font(Font.SANS_SERIF, Font.BOLD,  28);
    static final Font FONT_SUB    = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    static final String OUT_DIR   = "report/figures/screenshots";

    // ── entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) throws Exception {
        try { UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel"); }
        catch (Exception ignored) {}
        UIManager.put("Panel.background", new ColorUIResource(BG));
        UIManager.put("TextField.background", new ColorUIResource(FIELD_BG));
        UIManager.put("TextField.foreground", new ColorUIResource(40, 45, 55));
        UIManager.put("PasswordField.background", new ColorUIResource(FIELD_BG));
        UIManager.put("PasswordField.foreground", new ColorUIResource(40, 45, 55));
        UIManager.put("TextArea.background", new ColorUIResource(LOG_BG));
        UIManager.put("TextArea.foreground", new ColorUIResource(LOG_FG));
        UIManager.put("ScrollPane.background", new ColorUIResource(BG));
        UIManager.put("Viewport.background", new ColorUIResource(BG));

        new File(OUT_DIR).mkdirs();

        List<Scene> scenes = buildScenes();

        // Show each frame, wait for paint, screenshot, close.
        for (Scene s : scenes) {
            System.out.println("Capturing: " + s.filename);
            capture(s);
        }

        System.out.println("\nAll screenshots saved to: " + new File(OUT_DIR).getAbsolutePath());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Scene definitions
    // ══════════════════════════════════════════════════════════════════════════
    static List<Scene> buildScenes() {
        List<Scene> list = new ArrayList<>();

        // 1 — ATM login screen (empty)
        list.add(new Scene("01_atm_login_empty.png",
                buildATMLoginFrame("ATM1", "", "", " ", false),
                480, 600));

        // 2 — ATM login screen (credentials entered)
        list.add(new Scene("02_atm_login_filled.png",
                buildATMLoginFrame("ATM1", "alice", "••••••••", " ", false),
                480, 600));

        // 3 — ATM login error
        list.add(new Scene("03_atm_login_error.png",
                buildATMLoginFrame("ATM1", "alice", "wrongpw", "Login failed — check credentials.", true),
                480, 600));

        // 4 — ATM dashboard (just logged in, balance unknown, amount empty)
        list.add(new Scene("04_atm_dashboard_fresh.png",
                buildATMDashFrame("ATM1", "alice", "—", new String[]{
                        "[20:13:45]  Logged in as alice"}, ""),
                480, 600));

        // 5 — ATM dashboard (after balance inquiry, amount cleared)
        list.add(new Scene("05_atm_dashboard_balance.png",
                buildATMDashFrame("ATM1", "alice", "$1,250.00",
                        new String[]{"[20:13:45]  Logged in as alice",
                                     "[20:13:52]  BALANCE  → OK\t1250.0"}, ""),
                480, 600));

        // 6 — ATM dashboard (amount typed, about to deposit)
        list.add(new Scene("06_atm_dashboard_typing_deposit.png",
                buildATMDashFrame("ATM1", "alice", "$1,250.00",
                        new String[]{"[20:13:45]  Logged in as alice",
                                     "[20:13:52]  BALANCE  → OK\t1250.0"}, "500.00"),
                480, 600));

        // 7 — ATM dashboard (after deposit, amount cleared)
        list.add(new Scene("07_atm_dashboard_after_deposit.png",
                buildATMDashFrame("ATM1", "alice", "$1,750.00",
                        new String[]{"[20:13:45]  Logged in as alice",
                                     "[20:13:52]  BALANCE  → OK\t1250.0",
                                     "[20:14:08]  DEPOSIT  $500.00 → OK\t1750.0"}, ""),
                480, 600));

        // 8 — ATM dashboard (after withdrawal, amount cleared)
        list.add(new Scene("08_atm_dashboard_after_withdraw.png",
                buildATMDashFrame("ATM1", "alice", "$1,550.00",
                        new String[]{"[20:13:45]  Logged in as alice",
                                     "[20:13:52]  BALANCE  → OK\t1250.0",
                                     "[20:14:08]  DEPOSIT  $500.00 → OK\t1750.0",
                                     "[20:14:31]  WITHDRAW $200.00 → OK\t1550.0"}, ""),
                480, 600));

        // 9 — ATM dashboard (insufficient funds error, amount cleared)
        list.add(new Scene("09_atm_dashboard_insufficient.png",
                buildATMDashFrame("ATM1", "alice", "$1,550.00",
                        new String[]{"[20:14:31]  WITHDRAW $200.00 → OK\t1550.0",
                                     "[20:15:02]  WITHDRAW $9999.00 → Error: Insufficient funds or invalid amount"}, ""),
                480, 600));

        // 10 — Second ATM (bob), amount cleared after balance
        list.add(new Scene("10_atm2_dashboard.png",
                buildATMDashFrame("ATM2", "bob", "$800.00",
                        new String[]{"[20:15:10]  Logged in as bob",
                                     "[20:15:18]  DEPOSIT  $1000.00 → OK\t1000.0",
                                     "[20:15:30]  WITHDRAW $200.00  → OK\t800.0",
                                     "[20:15:44]  BALANCE  → OK\t800.0"}, ""),
                480, 600));

        // 11 — Server UI (busy)
        list.add(new Scene("11_server_active.png",
                buildServerFrame(new String[]{
                        "Bank Server starting on port 5000...",
                        "Listening for ATM connections.",
                        "New ATM connected: /127.0.0.1:51234",
                        "Registered: alice",
                        "Login challenge sent for: alice",
                        "Authenticated: alice",
                        "BALANCE_INQUIRY for alice",
                        "DEPOSIT 500.0 for alice",
                        "WITHDRAW 200.0 for alice",
                        "New ATM connected: /127.0.0.1:51280",
                        "Registered: bob",
                        "Login challenge sent for: bob",
                        "Authenticated: bob",
                        "DEPOSIT 1000.0 for bob",
                        "WITHDRAW 200.0 for bob",
                        "BALANCE_INQUIRY for bob",
                }, 2),
                680, 500));

        return list;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ATM Login Frame builder
    // ══════════════════════════════════════════════════════════════════════════
    static JFrame buildATMLoginFrame(String atmId, String user, String pass,
                                     String statusMsg, boolean isError) {
        JFrame f = new JFrame("SecureBank ATM — " + atmId);
        f.setUndecorated(false);
        f.getContentPane().setBackground(BG);
        f.setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                new EmptyBorder(36, 44, 32, 44)));
        card.setPreferredSize(new Dimension(360, 460));

        // brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        brand.setBackground(CARD_BG);
        JLabel icon = new JLabel("\uD83C\uDFE6");
        icon.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 30));
        JLabel name = new JLabel("SecureBank");
        name.setFont(FONT_BRAND);
        name.setForeground(NAVY);
        brand.add(icon); brand.add(name);
        brand.setAlignmentX(CENTER_ALIGN);
        card.add(brand);
        card.add(Box.createVerticalStrut(4));

        JLabel atmLbl = new JLabel(atmId, SwingConstants.CENTER);
        atmLbl.setFont(FONT_SUB);
        atmLbl.setForeground(new Color(130, 140, 160));
        atmLbl.setAlignmentX(CENTER_ALIGN);
        card.add(atmLbl);
        card.add(Box.createVerticalStrut(28));

        card.add(divider("Sign in to your account"));
        card.add(Box.createVerticalStrut(20));

        card.add(fieldLabel("Username"));
        card.add(Box.createVerticalStrut(5));
        JTextField uField = styledField(user);
        card.add(uField);
        card.add(Box.createVerticalStrut(14));

        card.add(fieldLabel("Password"));
        card.add(Box.createVerticalStrut(5));
        JTextField pField = styledField(pass);
        card.add(pField);
        card.add(Box.createVerticalStrut(22));

        JButton loginBtn = solidBtn("Login", NAVY);
        loginBtn.setAlignmentX(CENTER_ALIGN);
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(10));

        JButton regBtn = outlineBtn("Create Account");
        regBtn.setAlignmentX(CENTER_ALIGN);
        card.add(regBtn);
        card.add(Box.createVerticalStrut(18));

        JLabel status = new JLabel(statusMsg, SwingConstants.CENTER);
        status.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        status.setForeground(isError ? DANGER : ACCENT);
        status.setAlignmentX(CENTER_ALIGN);
        card.add(status);

        card.add(Box.createVerticalStrut(16));
        JLabel footer = new JLabel("COE817 Network Security — W2026", SwingConstants.CENTER);
        footer.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        footer.setForeground(new Color(170, 180, 200));
        footer.setAlignmentX(CENTER_ALIGN);
        card.add(footer);

        f.add(card);
        return f;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ATM Dashboard Frame builder
    // ══════════════════════════════════════════════════════════════════════════
    static JFrame buildATMDashFrame(String atmId, String username,
                                    String balance, String[] logLines) {
        return buildATMDashFrame(atmId, username, balance, logLines, "");
    }

    static JFrame buildATMDashFrame(String atmId, String username,
                                    String balance, String[] logLines,
                                    String amountFieldText) {
        JFrame f = new JFrame("SecureBank ATM — " + atmId);
        f.getContentPane().setBackground(BG);
        f.setLayout(new BorderLayout());

        // top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(NAVY);
        topBar.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel brand = new JLabel("SecureBank");
        brand.setFont(FONT_BRAND); brand.setForeground(Color.WHITE);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JLabel welcome = new JLabel("Welcome, " + username);
        welcome.setFont(FONT_SUB); welcome.setForeground(new Color(180, 210, 255));
        JButton logout = new JButton("Logout");
        logout.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        logout.setForeground(Color.WHITE); logout.setBackground(new Color(60, 80, 130));
        logout.setOpaque(true); logout.setBorderPainted(false);
        right.add(welcome); right.add(logout);
        topBar.add(brand, BorderLayout.WEST); topBar.add(right, BorderLayout.EAST);
        f.add(topBar, BorderLayout.NORTH);

        // center
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(20, 24, 8, 24));

        // balance card
        JPanel balCard = new JPanel(new BorderLayout());
        balCard.setBackground(NAVY_DARK);
        balCard.setBorder(new EmptyBorder(20, 28, 20, 28));
        balCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        JLabel balTitle = new JLabel("Current Balance");
        balTitle.setFont(FONT_SUB); balTitle.setForeground(new Color(160, 200, 255));
        JLabel balLbl = new JLabel(balance);
        balLbl.setFont(FONT_BAL); balLbl.setForeground(Color.WHITE);
        JPanel balText = new JPanel();
        balText.setLayout(new BoxLayout(balText, BoxLayout.Y_AXIS));
        balText.setOpaque(false);
        balText.add(balTitle); balText.add(Box.createVerticalStrut(6)); balText.add(balLbl);
        JLabel atmTag = new JLabel(atmId);
        atmTag.setFont(FONT_SUB); atmTag.setForeground(new Color(100, 140, 200));
        balCard.add(balText, BorderLayout.WEST); balCard.add(atmTag, BorderLayout.EAST);
        balCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(balCard);
        center.add(Box.createVerticalStrut(18));

        // amount row
        JPanel amtRow = new JPanel(new BorderLayout(10, 0));
        amtRow.setBackground(BG);
        amtRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        amtRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel amtLbl = new JLabel("Amount ($):");
        amtLbl.setFont(FONT_LABEL); amtLbl.setPreferredSize(new Dimension(90, 36));
        JTextField amtF = new JTextField(amountFieldText);
        amtF.setFont(FONT_FIELD); amtF.setBackground(FIELD_BG);
        amtF.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        amtRow.add(amtLbl, BorderLayout.WEST); amtRow.add(amtF, BorderLayout.CENTER);
        center.add(amtRow);
        center.add(Box.createVerticalStrut(14));

        // buttons
        JPanel btnRow = new JPanel(new GridLayout(1, 3, 10, 0));
        btnRow.setBackground(BG);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.add(solidBtn("Deposit",  ACCENT));
        btnRow.add(solidBtn("Withdraw", DANGER));
        btnRow.add(solidBtn("Balance",  NAVY_LIGHT));
        center.add(btnRow);
        center.add(Box.createVerticalStrut(18));

        // log
        JLabel logTitle = new JLabel("Activity Log");
        logTitle.setFont(FONT_TITLE); logTitle.setForeground(NAVY);
        logTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(logTitle);
        center.add(Box.createVerticalStrut(6));

        JTextArea log = new JTextArea(8, 0);
        log.setEditable(false); log.setFont(FONT_MONO);
        log.setBackground(LOG_BG); log.setForeground(LOG_FG);
        log.setMargin(new Insets(8, 10, 8, 10));
        StringBuilder sb = new StringBuilder();
        for (String l : logLines) sb.append(l).append("\n");
        log.setText(sb.toString());
        JScrollPane logScroll = new JScrollPane(log);
        logScroll.setBorder(BorderFactory.createLineBorder(NAVY_DARK, 1, true));
        logScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(logScroll);

        f.add(center, BorderLayout.CENTER);
        return f;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Server UI Frame builder
    // ══════════════════════════════════════════════════════════════════════════
    static JFrame buildServerFrame(String[] logLines, int connections) {
        JFrame f = new JFrame("SecureBank — Bank Server");
        f.getContentPane().setBackground(BG);
        f.setLayout(new BorderLayout());

        // top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(NAVY);
        topBar.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel brand = new JLabel("SecureBank  \u2014  Bank Server");
        brand.setFont(FONT_BRAND); brand.setForeground(Color.WHITE);
        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightInfo.setOpaque(false);
        JLabel portLbl = new JLabel("Port: 5000");
        portLbl.setFont(FONT_SUB); portLbl.setForeground(new Color(160, 200, 255));
        JLabel connLbl = new JLabel("Connections: " + connections);
        connLbl.setFont(FONT_SUB); connLbl.setForeground(new Color(0, 200, 130));
        rightInfo.add(portLbl); rightInfo.add(connLbl);
        topBar.add(brand, BorderLayout.WEST); topBar.add(rightInfo, BorderLayout.EAST);
        f.add(topBar, BorderLayout.NORTH);

        // center
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BG);
        centerPanel.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel logTitle = new JLabel("Activity Log");
        logTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        logTitle.setForeground(NAVY);
        logTitle.setBorder(new EmptyBorder(0, 0, 8, 0));
        centerPanel.add(logTitle, BorderLayout.NORTH);

        JTextArea log = new JTextArea();
        log.setEditable(false); log.setFont(FONT_MONO);
        log.setBackground(LOG_BG); log.setForeground(LOG_FG);
        log.setMargin(new Insets(10, 12, 10, 12));
        // Build timestamped log
        String[] times = {"20:12:01","20:12:01","20:13:40","20:13:41",
                          "20:13:45","20:13:45","20:13:52","20:14:08",
                          "20:14:31","20:15:08","20:15:09","20:15:10",
                          "20:15:10","20:15:18","20:15:30","20:15:44"};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < logLines.length; i++) {
            String ts = i < times.length ? times[i] : "20:16:00";
            sb.append("[").append(ts).append("]  ").append(logLines[i]).append("\n");
        }
        log.setText(sb.toString());

        JScrollPane scroll = new JScrollPane(log);
        scroll.setBorder(BorderFactory.createLineBorder(NAVY_DARK, 1, true));
        centerPanel.add(scroll, BorderLayout.CENTER);

        // status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        statusBar.setBackground(new Color(230, 234, 245));
        statusBar.setBorder(new EmptyBorder(2, 8, 2, 8));
        JLabel dot = new JLabel("\u25CF  Listening");
        dot.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        dot.setForeground(ACCENT);
        statusBar.add(dot);
        centerPanel.add(statusBar, BorderLayout.SOUTH);

        f.add(centerPanel, BorderLayout.CENTER);
        return f;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Screenshot capture
    // ══════════════════════════════════════════════════════════════════════════
    static void capture(Scene s) throws Exception {
        final JFrame[] frameRef = new JFrame[1];

        SwingUtilities.invokeAndWait(() -> {
            JFrame f = s.frame;
            f.setSize(s.width, s.height);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            f.toFront();
            frameRef[0] = f;
        });

        // Wait for the OS compositor to paint the window.
        Thread.sleep(350);

        // Additional repaint pass to ensure all components are drawn.
        SwingUtilities.invokeAndWait(() -> frameRef[0].repaint());
        Thread.sleep(150);

        SwingUtilities.invokeAndWait(() -> {
            try {
                JFrame f = frameRef[0];
                Point loc = f.getLocationOnScreen();
                Rectangle bounds = new Rectangle(loc.x, loc.y, f.getWidth(), f.getHeight());
                Robot robot = new Robot();
                BufferedImage img = robot.createScreenCapture(bounds);
                File out = new File(OUT_DIR, s.filename);
                ImageIO.write(img, "PNG", out);
                System.out.println("  Saved: " + out.getAbsolutePath());
                f.setVisible(false);
                f.dispose();
            } catch (Exception ex) {
                System.err.println("  ERROR capturing " + s.filename + ": " + ex.getMessage());
            }
        });
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Widget helpers
    // ══════════════════════════════════════════════════════════════════════════
    static final float CENTER_ALIGN = Component.CENTER_ALIGNMENT;

    static JTextField styledField(String text) {
        JTextField f = new JTextField(text);
        f.setFont(FONT_FIELD); f.setBackground(FIELD_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return f;
    }

    static JButton solidBtn(String label, Color bg) {
        JButton b = new JButton(label);
        b.setFont(FONT_BTN); b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setOpaque(true); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setBorder(new EmptyBorder(10, 24, 10, 24));
        return b;
    }

    static JButton outlineBtn(String label) {
        JButton b = new JButton(label);
        b.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        b.setBackground(CARD_BG); b.setForeground(NAVY); b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY_LIGHT, 1, true),
                new EmptyBorder(8, 24, 8, 24)));
        b.setFocusPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return b;
    }

    static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        l.setForeground(new Color(70, 80, 100));
        l.setAlignmentX(CENTER_ALIGN);
        return l;
    }

    static JPanel divider(String text) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(CARD_BG);
        row.setAlignmentX(CENTER_ALIGN);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        row.add(new JSeparator(), gbc);
        gbc.weightx = 0; gbc.insets = new Insets(0, 8, 0, 8);
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        lbl.setForeground(new Color(150, 160, 180));
        row.add(lbl, gbc);
        gbc.insets = new Insets(0, 0, 0, 0); gbc.weightx = 1;
        row.add(new JSeparator(), gbc);
        return row;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Scene record
    // ══════════════════════════════════════════════════════════════════════════
    static class Scene {
        final String filename;
        final JFrame frame;
        final int    width, height;
        Scene(String filename, JFrame frame, int width, int height) {
            this.filename = filename; this.frame = frame;
            this.width = width;      this.height = height;
        }
    }
}
