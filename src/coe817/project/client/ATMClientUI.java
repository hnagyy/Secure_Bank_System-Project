package coe817.project.client;

import coe817.project.common.BankConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * ATM Client UI — two-screen design.
 *   Screen 1 (LOGIN_CARD):    username / password, Login + Register buttons.
 *   Screen 2 (DASH_CARD):     balance display, amount field, action buttons, activity log.
 * Screens are swapped via CardLayout after a successful login.
 */
public class ATMClientUI extends JFrame implements ClientUI {

    // ── palette ────────────────────────────────────────────────────────────────
    private static final Color NAVY       = new Color(0,  53, 128);
    private static final Color NAVY_DARK  = new Color(0,  36,  90);
    private static final Color NAVY_LIGHT = new Color(26, 111, 181);
    private static final Color ACCENT     = new Color(0, 168, 107);   // green for confirm
    private static final Color DANGER     = new Color(192,  57,  43); // red for withdraw
    private static final Color BG         = new Color(245, 247, 252);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color FIELD_BG   = new Color(250, 251, 255);
    private static final Color LOG_BG     = new Color(18,  28,  48);  // dark console
    private static final Color LOG_FG     = new Color(180, 220, 255);
    private static final Color BORDER_COL = new Color(210, 218, 235);
    private static final Color BALANCE_FG = new Color(0, 140, 90);

    // ── fonts ──────────────────────────────────────────────────────────────────
    private static final Font FONT_BRAND  = new Font(Font.SANS_SERIF, Font.BOLD,  22);
    private static final Font FONT_TITLE  = new Font(Font.SANS_SERIF, Font.BOLD,  16);
    private static final Font FONT_LABEL  = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Font FONT_FIELD  = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Font FONT_BTN    = new Font(Font.SANS_SERIF, Font.BOLD,  13);
    private static final Font FONT_MONO   = new Font(Font.MONOSPACED, Font.PLAIN, 12);
    private static final Font FONT_BAL    = new Font(Font.SANS_SERIF, Font.BOLD,  28);
    private static final Font FONT_SUBHDR = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    // ── card names ─────────────────────────────────────────────────────────────
    private static final String LOGIN_CARD = "LOGIN";
    private static final String DASH_CARD  = "DASH";

    // ── state ──────────────────────────────────────────────────────────────────
    private ATMClient client;
    private final String atmId;
    private final String serverHost;
    private final int    serverPort;
    private final CardLayout cards = new CardLayout();
    private final JPanel root     = new JPanel(cards);

    // login screen widgets
    private JTextField  loginUser;
    private JPasswordField loginPass;
    private JLabel      loginStatus;

    // dashboard widgets
    private JLabel   welcomeLabel;
    private JLabel   balanceLabel;
    private JTextField amtField;
    private JTextArea  logArea;

    // ── constructor ────────────────────────────────────────────────────────────
    public ATMClientUI(String host, int port, String atmId) {
        this.atmId = atmId;
        this.serverHost = host;
        this.serverPort = port;

        setTitle("SecureBank ATM — " + atmId);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (client != null) client.disconnect();
                dispose();
            }
        });
        setSize(480, 600);
        setMinimumSize(new Dimension(400, 520));
        setLocationRelativeTo(null);
        Container content = getContentPane();
        content.setBackground(BG);
        if (content instanceof JComponent) {
            ((JComponent) content).setOpaque(true);
        }
        setBackground(BG);

        root.setOpaque(true);
        root.setBackground(BG);
        root.add(buildLoginScreen(), LOGIN_CARD);
        root.add(buildDashScreen(),  DASH_CARD);
        add(root);

        client = new ATMClient(host, port, this);
        if (!client.connect()) {
            loginStatus.setText("Cannot connect to server — check host/port.");
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SCREEN 1 — LOGIN
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildLoginScreen() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(true);
        outer.setBackground(BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(true);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                new EmptyBorder(36, 44, 32, 44)));
        card.setMaximumSize(new Dimension(360, 460));

        // ── brand header ──────────────────────────────────────────────────────
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        brand.setOpaque(true);
        brand.setBackground(CARD_BG);
        
        JLabel icon = new JLabel("\uD83C\uDFE6"); // 🏦
        icon.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 30));
        
        JLabel name = new JLabel("SecureBank");
        name.setFont(FONT_BRAND);
        name.setForeground(NAVY);
        brand.add(icon);
        brand.add(name);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(brand);
        card.add(Box.createVerticalStrut(4));

        JLabel atmLbl = new JLabel(atmId, SwingConstants.CENTER);
        atmLbl.setFont(FONT_SUBHDR);
        atmLbl.setForeground(new Color(130, 140, 160));
        atmLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(atmLbl);
        card.add(Box.createVerticalStrut(28));

        // ── divider ───────────────────────────────────────────────────────────
        card.add(makeDivider("Sign in to your account"));
        card.add(Box.createVerticalStrut(20));

        // ── fields ────────────────────────────────────────────────────────────
        card.add(fieldLabel("Username"));
        card.add(Box.createVerticalStrut(5));
        loginUser = styledTextField("Enter username");
        card.add(loginUser);
        card.add(Box.createVerticalStrut(14));

        card.add(fieldLabel("Password"));
        card.add(Box.createVerticalStrut(5));
        loginPass = styledPasswordField("Enter password");
        card.add(loginPass);
        card.add(Box.createVerticalStrut(22));

        // ── buttons ───────────────────────────────────────────────────────────
        JButton loginBtn = primaryButton("Login", NAVY);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(10));

        JButton registerBtn = outlineButton("Create Account");
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> doRegister());
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(18));

        // ── status label ──────────────────────────────────────────────────────
        loginStatus = new JLabel(" ", SwingConstants.CENTER);
        loginStatus.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        loginStatus.setForeground(DANGER);
        loginStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(loginStatus);

        // ── footer ────────────────────────────────────────────────────────────
        card.add(Box.createVerticalStrut(16));
        JLabel footer = new JLabel("COE817 Network Security — W2026", SwingConstants.CENTER);
        footer.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        footer.setForeground(new Color(170, 180, 200));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(footer);

        outer.add(card);
        return outer;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SCREEN 2 — DASHBOARD
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildDashScreen() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(true);
        outer.setBackground(BG);

        // ── top bar ───────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(true);
        topBar.setBackground(NAVY);
        topBar.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel brand = new JLabel("SecureBank");
        brand.setFont(FONT_BRAND);
        brand.setForeground(Color.WHITE);

        welcomeLabel = new JLabel("Welcome", SwingConstants.RIGHT);
        welcomeLabel.setFont(FONT_SUBHDR);
        welcomeLabel.setForeground(new Color(180, 210, 255));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(70, 100, 150));
        logoutBtn.setOpaque(true);
        logoutBtn.setContentAreaFilled(true);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> doLogout());

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBar.setOpaque(false);
        rightBar.add(welcomeLabel);
        rightBar.add(logoutBtn);

        topBar.add(brand, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);
        outer.add(topBar, BorderLayout.NORTH);

        // ── center card ───────────────────────────────────────────────────────
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(true);
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(20, 24, 8, 24));

        // balance card
        JPanel balCard = new JPanel(new BorderLayout());
        balCard.setOpaque(true);
        balCard.setBackground(NAVY_DARK);
        balCard.setBorder(new EmptyBorder(20, 28, 20, 28));
        balCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel balTitle = new JLabel("Current Balance");
        balTitle.setFont(FONT_SUBHDR);
        balTitle.setForeground(new Color(160, 200, 255));

        balanceLabel = new JLabel("—");
        balanceLabel.setFont(FONT_BAL);
        balanceLabel.setForeground(Color.WHITE);

        JPanel balText = new JPanel();
        balText.setLayout(new BoxLayout(balText, BoxLayout.Y_AXIS));
        balText.setOpaque(false);
        balText.add(balTitle);
        balText.add(Box.createVerticalStrut(6));
        balText.add(balanceLabel);
        balCard.add(balText, BorderLayout.WEST);

        JLabel atmTag = new JLabel(atmId);
        atmTag.setFont(FONT_SUBHDR);
        atmTag.setForeground(new Color(100, 140, 200));
        balCard.add(atmTag, BorderLayout.EAST);

        balCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(balCard);
        center.add(Box.createVerticalStrut(18));

        // amount row
        JPanel amtRow = new JPanel(new BorderLayout(10, 0));
        amtRow.setOpaque(true);
        amtRow.setBackground(BG);
        amtRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        amtRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel amtLbl = new JLabel("Amount ($):");
        amtLbl.setFont(FONT_LABEL);
        amtLbl.setPreferredSize(new Dimension(90, 36));
        amtField = new JTextField();
        amtField.setFont(FONT_FIELD);
        amtField.setOpaque(true);
        amtField.setBackground(FIELD_BG);
        amtField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        amtRow.add(amtLbl,   BorderLayout.WEST);
        amtRow.add(amtField, BorderLayout.CENTER);
        center.add(amtRow);
        center.add(Box.createVerticalStrut(14));

        // action buttons row
        JPanel btnRow = new JPanel(new GridLayout(1, 3, 10, 0));
        btnRow.setOpaque(true);
        btnRow.setBackground(BG);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton depositBtn  = actionButton("Deposit",  ACCENT);
        JButton withdrawBtn = actionButton("Withdraw", DANGER);
        JButton balanceBtn  = actionButton("Balance",  NAVY_LIGHT);

        depositBtn .addActionListener(e -> doDeposit());
        withdrawBtn.addActionListener(e -> doWithdraw());
        balanceBtn .addActionListener(e -> doBalance());

        btnRow.add(depositBtn);
        btnRow.add(withdrawBtn);
        btnRow.add(balanceBtn);
        center.add(btnRow);
        center.add(Box.createVerticalStrut(18));

        // activity log
        JLabel logTitle = new JLabel("Activity Log");
        logTitle.setFont(FONT_TITLE);
        logTitle.setForeground(NAVY);
        logTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(logTitle);
        center.add(Box.createVerticalStrut(6));

        logArea = new JTextArea(8, 0);
        logArea.setEditable(false);
        logArea.setFont(FONT_MONO);
        logArea.setBackground(LOG_BG);
        logArea.setForeground(LOG_FG);
        logArea.setMargin(new Insets(8, 10, 8, 10));
        
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(NAVY_DARK, 1, true));
        logScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        logScroll.getViewport().setOpaque(true);
        logScroll.getViewport().setBackground(LOG_BG);
        center.add(logScroll);

        outer.add(center, BorderLayout.CENTER);
        return outer;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════════════════
    private void doRegister() {
        String user = loginUser.getText().trim();
        String pass = new String(loginPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            setLoginStatus("Please enter username and password.", true);
            return;
        }
        boolean ok = client.register(user, pass);
        if (ok) setLoginStatus("Account created. You can now log in.", false);
        else    setLoginStatus("Registration failed — username may exist.", true);
    }

    private void doLogin() {
        String user = loginUser.getText().trim();
        String pass = new String(loginPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            setLoginStatus("Please enter username and password.", true);
            return;
        }
        setLoginStatus("Authenticating…", false);
        boolean ok = client.login(user, pass);
        if (ok) {
            SwingUtilities.invokeLater(() -> {
                welcomeLabel.setText("Welcome, " + user);
                balanceLabel.setText("—");
                logArea.setText("");
                cards.show(root, DASH_CARD);
                loginUser.setText("");
                loginPass.setText("");
                loginStatus.setText(" ");
            });
        } else {
            setLoginStatus("Login failed — check credentials.", true);
        }
    }

    private void doLogout() {
        if (client != null) client.disconnect();
        SwingUtilities.invokeLater(() -> {
            cards.show(root, LOGIN_CARD);
            client = new ATMClient(serverHost, serverPort, this);
            if (!client.connect()) {
                setLoginStatus("Reconnection failed.", true);
            }
        });
    }

    private void doDeposit() {
        double amt = parseAmount(); if (amt <= 0) return;
        amtField.setText("");
        String r = client.deposit(amt);
        appendLog("DEPOSIT  $" + String.format("%.2f", amt) + " → " + r);
        refreshBalanceFromResponse(r);
    }

    private void doWithdraw() {
        double amt = parseAmount(); if (amt <= 0) return;
        amtField.setText("");
        String r = client.withdraw(amt);
        appendLog("WITHDRAW $" + String.format("%.2f", amt) + " → " + r);
        refreshBalanceFromResponse(r);
    }

    private void doBalance() {
        amtField.setText("");
        String r = client.balance();
        appendLog("BALANCE  → " + r);
        refreshBalanceFromResponse(r);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ClientUI callback
    // ══════════════════════════════════════════════════════════════════════════
    @Override
    public void message(String text) {
        SwingUtilities.invokeLater(() -> appendLog(text));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    private double parseAmount() {
        String s = amtField.getText().trim();
        try {
            double v = Double.parseDouble(s);
            if (v <= 0) { appendLog("Enter a positive amount."); return -1; }
            return v;
        } catch (NumberFormatException e) {
            appendLog("Invalid amount: \"" + s + "\"");
            return -1;
        }
    }

    private void refreshBalanceFromResponse(String response) {
        // Response format from server: "balance:1234.56" or plain number or "OK|1234.56|..."
        SwingUtilities.invokeLater(() -> {
            String[] parts = response.replace(",", "").split("[|: ]+");
            for (String p : parts) {
                try {
                    double v = Double.parseDouble(p);
                    balanceLabel.setText(String.format("$%.2f", v));
                    balanceLabel.setForeground(v >= 0 ? Color.WHITE : DANGER);
                    return;
                } catch (NumberFormatException ignored) {}
            }
        });
    }

    private void appendLog(String text) {
        String ts = LocalTime.now().format(TIME_FMT);
        logArea.append("[" + ts + "]  " + text + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void setLoginStatus(String msg, boolean error) {
        SwingUtilities.invokeLater(() -> {
            loginStatus.setText(msg);
            loginStatus.setForeground(error ? DANGER : ACCENT);
        });
    }

    // ── widget factories ──────────────────────────────────────────────────────
    private JTextField styledTextField(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(FONT_FIELD);
        f.setOpaque(true);
        f.setBackground(FIELD_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return f;
    }

    private JPasswordField styledPasswordField(String placeholder) {
        JPasswordField f = new JPasswordField();
        f.setFont(FONT_FIELD);
        f.setOpaque(true);
        f.setBackground(FIELD_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return f;
    }

    private JButton primaryButton(String label, Color bg) {
        JButton b = new JButton(label);
        b.setFont(FONT_BTN);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setBorder(new EmptyBorder(10, 24, 10, 24));
        return b;
    }

    private JButton outlineButton(String label) {
        JButton b = new JButton(label);
        b.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        b.setBackground(CARD_BG);
        b.setForeground(NAVY);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY_LIGHT, 1, true),
                new EmptyBorder(8, 24, 8, 24)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return b;
    }

    private JButton actionButton(String label, Color bg) {
        JButton b = new JButton(label);
        b.setFont(FONT_BTN);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        l.setForeground(new Color(70, 80, 100));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel makeDivider(String text) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(true);
        row.setBackground(CARD_BG);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        row.add(new JSeparator(), gbc);
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 8, 0, 8);
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        lbl.setForeground(new Color(150, 160, 180));
        row.add(lbl, gbc);
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.weightx = 1;
        row.add(new JSeparator(), gbc);
        return row;
    }

    /**
     * Lock down LAF defaults so transparent / unpainted regions never show random
     * desktop compositing (often looks like magenta/yellow on the last-opened window).
     */
    private static void installSecureBankUiDefaults() {
        UIManager.put("Panel.background", new ColorUIResource(BG));
        UIManager.put("TextField.background", new ColorUIResource(FIELD_BG));
        UIManager.put("TextField.foreground", new ColorUIResource(40, 45, 55));
        UIManager.put("PasswordField.background", new ColorUIResource(FIELD_BG));
        UIManager.put("PasswordField.foreground", new ColorUIResource(40, 45, 55));
        UIManager.put("TextArea.background", new ColorUIResource(LOG_BG));
        UIManager.put("TextArea.foreground", new ColorUIResource(LOG_FG));
        UIManager.put("ScrollPane.background", new ColorUIResource(BG));
        UIManager.put("Viewport.background", new ColorUIResource(BG));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Metal LAF + explicit defaults: avoids per-window color glitches on Windows
        // when multiple javaw processes open in quick succession.
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception ignored) {}
        installSecureBankUiDefaults();

        String host  = args.length > 0 ? args[0]                        : "localhost";
        int    port  = args.length > 1 ? Integer.parseInt(args[1])       : BankConfig.PORT;
        String atmId = args.length > 2 ? args[2]                         : "ATM1";

        SwingUtilities.invokeLater(() -> new ATMClientUI(host, port, atmId).setVisible(true));
    }
}
