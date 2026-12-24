package footballclub;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel title = new JLabel();
    private final Map<String, Refreshable> pages = new LinkedHashMap<>();
    private final Map<String, Btn> navButtons = new LinkedHashMap<>();
    private final JPanel menu = new JPanel();
    public MainFrame(String user) {
        super("Football Club Management System");
        setIconImage(Theme.logo(64));
        ClubSystem club = new ClubSystem();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        addPage("Dashboard", new DashboardPanel(club, user));
        addPage("Players", new PlayerPanel(club));
        addPage("Coaches", new CoachPanel(club));
        addPage("Training Sessions", new SessionPanel(club));
        addPage("Fixtures", new FixturePanel(club));
        addPage("Performance Records", new PerformancePanel(club));
        addPage("Payroll", new PayrollPanel(club));
        // Left sidebar: logo, menu and log out button
        JLabel brand = new JLabel("<html><b style='font-size:15px'>FC Manager</b><br><span style='color:#9AA8C4'>Management System</span></html>",
                new ImageIcon(Theme.logo(42)), SwingConstants.LEFT);
        brand.setForeground(Color.WHITE);
        brand.setIconTextGap(12);
        brand.setBorder(BorderFactory.createEmptyBorder(22, 20, 18, 12));
        Btn logout = Btn.ghost("Log out");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 12, 16, 12));
        bottom.add(logout, BorderLayout.CENTER);
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        // Top bar with the page title
        title.setFont(Theme.font(Font.BOLD, 20));
        title.setForeground(Theme.TEXT);
        JLabel who = new JLabel("Signed in as " + user);
        who.setForeground(Theme.MUTED);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder( BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));
        header.setPreferredSize(new Dimension(0, 62));
        header.add(title, BorderLayout.WEST);
        header.add(who, BorderLayout.EAST);
        JPanel right = new JPanel(new BorderLayout());
        right.add(header, BorderLayout.NORTH);
        right.add(content, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        showPage("Dashboard");
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
    // Adds a page to the card layout and a button to the menu
    private <T extends JPanel & Refreshable> void addPage(String name, T page) {
        content.add(page, name);
        pages.put(name, page);
        Btn b = Btn.nav(name);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.addActionListener(e -> showPage(name));
        navButtons.put(name, b);
        menu.add(b);
        menu.add(Box.createVerticalStrut(4));
    }
    private void showPage(String name) {
        pages.get(name).refresh();   // Polymorphism: each page reloads its own data
        cards.show(content, name);
        title.setText(name);
        navButtons.forEach((key, button) -> button.setSelectedNav(key.equals(name)));
    }
    public static void main(String[] args) {
        Theme.install();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

class LoginFrame extends JFrame {
    private final JTextField user = new JTextField();
    private final JPasswordField password = new JPasswordField();
    public LoginFrame() {
        super("Login - Football Club");
        setIconImage(Theme.logo(64));
        // Left side: green and blue background with the logo
        JPanel left = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR, getWidth(), getHeight(), new Color(0x14663A)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) { Theme.paintLogo((Graphics2D) g, 0, 0, 110); }
        };
        logo.setPreferredSize(new Dimension(112, 112));
        JLabel name = new JLabel("<html><div style='text-align:center'>Football Club<br>Management System</div></html>", SwingConstants.CENTER);
        name.setFont(Theme.font(Font.BOLD, 26));
        name.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Players  |  Coaches  |  Training  |  Fixtures  |  Payroll", SwingConstants.CENTER);
        tagline.setForeground(new Color(0xB8C4DC));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(8, 20, 8, 20);
        left.add(logo, g);
        left.add(name, g);
        left.add(tagline, g);
        // Right side: the form
        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(Theme.font(Font.BOLD, 28));
        welcome.setForeground(Theme.TEXT);
        JLabel sub = new JLabel("Sign in to your account to continue");
        sub.setForeground(Theme.MUTED);
        user.setPreferredSize(new Dimension(320, 40));
        password.setPreferredSize(new Dimension(320, 40));
        Btn login = Btn.primary("Login");
        Btn register = Btn.link("Register a new account");
        JLabel hint = new JLabel("To register, type a username and a password (6+ characters), then click Register.");
        hint.setFont(Theme.font(Font.PLAIN, 11));
        hint.setForeground(Theme.MUTED);
        JLabel demo = new JLabel("Demo account:  admin / admin123");
        demo.setFont(Theme.font(Font.PLAIN, 12));
        demo.setForeground(Theme.MUTED);
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        for (JComponent c : new JComponent[]{welcome, sub, label("Username"), user, label("Password"), password, login, register, hint, demo}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            box.add(c);
            if (c == sub) box.add(Box.createVerticalStrut(22));
            if (c == user || c == password) box.add(Box.createVerticalStrut(14));
            if (c == login) box.add(Box.createVerticalStrut(10));
            if (c == hint) box.add(Box.createVerticalStrut(4));
        }
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        register.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        register.setHorizontalAlignment(SwingConstants.LEFT);
        register.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.add(box);
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(left);
        root.add(right);
        add(root);
        login.addActionListener(e -> login());
        register.addActionListener(e -> register());
        getRootPane().setDefaultButton(login);   // Enter key = Login
        setSize(900, 540);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.TEXT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return l;
    }
    private void login() {
        String name = user.getText().trim();
        try {
            Database db = Database.get();
            if (!db.hasUsers()) db.addUser("admin", hash("admin", "admin123"));   // demo account
            if (db.checkUser(name, hash(name, new String(password.getPassword())))) {
                FileManager.log("Login: " + name);
                dispose();
                new MainFrame(name).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Wrong username or password");
                password.setText("");
            }
        } catch (IllegalStateException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
    private void register() {
        String name = user.getText().trim();
        String pass = new String(password.getPassword());
        if (name.isEmpty() || pass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Enter a username and a password of 6+ characters");
            return;
        }
        try {
            Database db = Database.get();
            if (db.userExists(name)) {
                JOptionPane.showMessageDialog(this, "Username already exists");
                return;
            }
            db.addUser(name, hash(name, pass));
            JOptionPane.showMessageDialog(this, "Account created. Now click Login.");
        } catch (IllegalStateException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
    // The password is never saved as plain text (SHA-256, username used as salt)
    private static String hash(String name, String pass) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest((name + ":" + pass).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
// All database code is in this class. Data is stored in the MS Access file club.accdb
// (JDBC driver: UCanAccess). The file is created automatically if it does not exist.

class Database {
    private static Database instance;
    private Connection con;
    public static Database get() {
        if (instance == null) instance = new Database();
        return instance;
    }
    private Database() {
        try {
            String url = "jdbc:ucanaccess://" + new File("club.accdb").getAbsolutePath() + ";newdatabaseversion=V2010";
            con = DriverManager.getConnection(url);
            createTable("users", "u_name VARCHAR(100) PRIMARY KEY, u_hash VARCHAR(100)");
            createTable("meta", "m_key VARCHAR(50) PRIMARY KEY");
            createTable("players", "p_seq INTEGER, p_id VARCHAR(20) PRIMARY KEY, p_name VARCHAR(100), p_age INTEGER, p_contact VARCHAR(100), "
                    + "p_nationality VARCHAR(100), p_position VARCHAR(50), p_jersey INTEGER, p_contract VARCHAR(50), p_salary DOUBLE, p_injured INTEGER");
            createTable("coaches", "c_seq INTEGER, c_id VARCHAR(20) PRIMARY KEY, c_name VARCHAR(100), c_age INTEGER, c_contact VARCHAR(100), "
                    + "c_spec VARCHAR(100), c_salary DOUBLE, c_days VARCHAR(50), c_from VARCHAR(10), c_to VARCHAR(10)");
            createTable("sessions", "s_id INTEGER PRIMARY KEY, s_player VARCHAR(20), s_coach VARCHAR(20), s_date VARCHAR(10), s_time VARCHAR(10), s_status VARCHAR(20)");
            createTable("fixtures", "f_seq INTEGER, f_date VARCHAR(10), f_opponent VARCHAR(100), f_venue VARCHAR(100), f_result VARCHAR(50)");
            createTable("records", "r_seq INTEGER, r_player VARCHAR(20), r_date VARCHAR(10), r_apps INTEGER, r_goals INTEGER, r_assists INTEGER, "
                    + "r_injury VARCHAR(100), r_notes LONGVARCHAR");
            createTable("plans", "t_seq INTEGER, t_player VARCHAR(20), t_date VARCHAR(10), t_drills LONGVARCHAR");
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot open the database. Add the UCanAccess JAR to the project, and close club.accdb if it is open in Access. (" + e.getMessage() + ")");
        }
    }
    // Creates the table only if it is not there yet
    private void createTable(String name, String columns) throws SQLException {
        try (ResultSet r = con.getMetaData().getTables(null, null, "%", new String[]{"TABLE"})) {
            while (r.next()) { if (r.getString("TABLE_NAME").equalsIgnoreCase(name)) return; }
        }
        try (Statement st = con.createStatement()) { st.execute("CREATE TABLE " + name + " (" + columns + ")"); }
    }
    // Runs INSERT, UPDATE or DELETE with ? values
    private void run(String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            ps.executeUpdate();
        }
    }
    private ResultSet query(String sql, Object... values) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
        return ps.executeQuery();
    }
    private boolean exists(String sql, Object... values) {
        try (ResultSet r = query(sql, values)) {
            return r.next();
        } catch (SQLException e) { throw new IllegalStateException("Database error: " + e.getMessage()); }
    }
    // Empty text is saved as NULL, and read back as ""
    private String blank(String s) { return s == null || s.isEmpty() ? null : s; }
    private String text(ResultSet r, int column) throws SQLException {
        String s = r.getString(column);
        return s == null ? "" : s;
    }
    // ---------- users (login) ----------
    public boolean checkUser(String name, String hash) { return exists("SELECT u_name FROM users WHERE u_name = ? AND u_hash = ?", name, hash); }
    public boolean userExists(String name) { return exists("SELECT u_name FROM users WHERE u_name = ?", name); }
    public boolean hasUsers() { return exists("SELECT u_name FROM users"); }
    public void addUser(String name, String hash) {
        try {
            run("INSERT INTO users (u_name, u_hash) VALUES (?, ?)", name, hash);
        } catch (SQLException e) { throw new IllegalStateException("Database error: " + e.getMessage()); }
    }
    // ---------- sample data flag ----------
    public boolean isSeeded() { return exists("SELECT m_key FROM meta WHERE m_key = 'seeded'"); }
    public void markSeeded() {
        try {
            run("INSERT INTO meta (m_key) VALUES ('seeded')");
        } catch (SQLException e) { throw new IllegalStateException("Database error: " + e.getMessage()); }
    }
    // ---------- save: rewrites the club tables from the lists (in one transaction) ----------
    public void save(ClubSystem club) {
        try {
            con.setAutoCommit(false);
            for (String table : new String[]{"players", "coaches", "sessions", "fixtures", "records", "plans"}) {
                run("DELETE FROM " + table);
            }
            int n = 0;
            for (Player p : club.getPlayers()) {
                run("INSERT INTO players (p_seq, p_id, p_name, p_age, p_contact, p_nationality, p_position, p_jersey, p_contract, p_salary, p_injured) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?)", n++, p.getId(), p.getName(), p.getAge(), blank(p.getContact()),
                        blank(p.getNationality()), p.getPosition(), p.getJerseyNumber(), p.getContractType(),
                        p.getBaseSalary(), p.isInjured() ? 1 : 0);
            }
            n = 0;
            for (Coach c : club.getCoaches()) {
                run("INSERT INTO coaches (c_seq, c_id, c_name, c_age, c_contact, c_spec, c_salary, c_days, c_from, c_to) VALUES (?,?,?,?,?,?,?,?,?,?)",
                        n++, c.getId(), c.getName(), c.getAge(), blank(c.getContact()), c.getSpecialization(),
                        c.getMonthlySalary(), c.getAvailableDays(), c.getFrom().toString(), c.getTo().toString());
            }
            for (TrainingSession s : club.getSessions()) {
                run("INSERT INTO sessions (s_id, s_player, s_coach, s_date, s_time, s_status) VALUES (?,?,?,?,?,?)",
                        s.getId(), s.getPlayer().getId(), s.getCoach().getId(), s.getDate().toString(), s.getTime().toString(), s.getStatus());
            }
            n = 0;
            for (Fixture f : club.getFixtures()) {
                run("INSERT INTO fixtures (f_seq, f_date, f_opponent, f_venue, f_result) VALUES (?,?,?,?,?)",
                        n++, f.getDate().toString(), f.getOpponent(), f.getVenue(), blank(f.getResult()));
            }
            n = 0;
            for (PerformanceRecord r : club.getRecords()) {
                run("INSERT INTO records (r_seq, r_player, r_date, r_apps, r_goals, r_assists, r_injury, r_notes) VALUES (?,?,?,?,?,?,?,?)",
                        n++, r.getPlayer().getId(), r.getDate().toString(), r.getAppearances(), r.getGoals(), r.getAssists(),
                        blank(r.getInjury()), blank(r.getNotes()));
            }
            n = 0;
            for (TrainingPlan t : club.getPlans()) {
                run("INSERT INTO plans (t_seq, t_player, t_date, t_drills) VALUES (?,?,?,?)",
                        n++, t.getPlayer().getId(), t.getDate().toString(), t.getDrills());
            }
            con.commit();
        } catch (SQLException e) {
            try { con.rollback(); } catch (SQLException ignored) { }
            throw new IllegalStateException("Database error: " + e.getMessage());
        } finally {
            try { con.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }
    // ---------- load: fills the lists from the tables ----------
    public void load(ClubSystem club) {
        try {
            ResultSet r = query("SELECT * FROM players ORDER BY p_seq");
            while (r.next()) {
                club.getPlayers().add(new Player(r.getString("p_id"), r.getString("p_name"), r.getInt("p_age"), text(r, 5),
                        text(r, 6), r.getString("p_position"), r.getInt("p_jersey"), r.getString("p_contract"),
                        r.getDouble("p_salary"), r.getInt("p_injured") == 1));
            }
            r = query("SELECT * FROM coaches ORDER BY c_seq");
            while (r.next()) {
                club.getCoaches().add(new Coach(r.getString("c_id"), r.getString("c_name"), r.getInt("c_age"), text(r, 5),
                        r.getString("c_spec"), r.getDouble("c_salary"), r.getString("c_days"),
                        LocalTime.parse(r.getString("c_from")), LocalTime.parse(r.getString("c_to"))));
            }
            r = query("SELECT * FROM sessions ORDER BY s_id");
            while (r.next()) {
                TrainingSession s = new TrainingSession(r.getInt("s_id"), club.findPlayer(r.getString("s_player")),
                        club.findCoach(r.getString("s_coach")), LocalDate.parse(r.getString("s_date")), LocalTime.parse(r.getString("s_time")));
                if (r.getString("s_status").equals("Cancelled")) s.cancel();
                club.getSessions().add(s);
            }
            r = query("SELECT * FROM fixtures ORDER BY f_seq");
            while (r.next()) {
                club.getFixtures().add(new Fixture(LocalDate.parse(r.getString("f_date")), r.getString("f_opponent"),
                        r.getString("f_venue"), text(r, 5)));
            }
            r = query("SELECT * FROM records ORDER BY r_seq");
            while (r.next()) {
                club.getRecords().add(new PerformanceRecord(club.findPlayer(r.getString("r_player")), LocalDate.parse(r.getString("r_date")),
                        r.getInt("r_apps"), r.getInt("r_goals"), r.getInt("r_assists"), text(r, 7), text(r, 8)));
            }
            r = query("SELECT * FROM plans ORDER BY t_seq");
            while (r.next()) {
                club.getPlans().add(new TrainingPlan(club.findPlayer(r.getString("t_player")), LocalDate.parse(r.getString("t_date")), r.getString("t_drills")));
            }
        } catch (SQLException e) { throw new IllegalStateException("Database error: " + e.getMessage()); }
    }
}
// Colors, fonts and small helpers that give every screen the same look

class Theme {
    public static final Color SIDEBAR = new Color(0x0F1F3D);
    public static final Color ACCENT = new Color(0x1F8A4C);
    public static final Color ACCENT_DARK = new Color(0x176B3B);
    public static final Color DANGER = new Color(0xD64545);
    public static final Color SECONDARY = new Color(0x2F4B7C);
    public static final Color BG = new Color(0xF3F5F9);
    public static final Color BORDER = new Color(0xDCE1EA);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color STRIPE = new Color(0xF8FAFC);
    public static final Color HEADER = new Color(0xEEF2F7);
    public static final Color SELECT = new Color(0xD7F0E1);
    public static Font font(int style, int size) { return new Font("Segoe UI", style, size); }
    // Call once, before any window is created
    public static void install() {
        UIManager.put("defaultFont", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("control", BG);
        UIManager.put("nimbusBase", SECONDARY);
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusSelectionBackground", ACCENT);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) UIManager.setLookAndFeel(info.getClassName());
            }
        } catch (Exception e) {
            // the normal look is used
        }
    }
    // Round "FC" badge used as the app logo
    public static void paintLogo(Graphics2D g, int x, int y, int d) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillOval(x, y, d, d);
        g.setColor(ACCENT);
        g.fillOval(x + d / 14, y + d / 14, d - d / 7, d - d / 7);
        g.setColor(Color.WHITE);
        g.setFont(font(Font.BOLD, d * 2 / 5));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("FC", x + (d - fm.stringWidth("FC")) / 2, y + (d + fm.getAscent() - fm.getDescent()) / 2);
    }
    public static BufferedImage logo(int d) {
        BufferedImage img = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        paintLogo(g, 0, 0, d - 1);
        g.dispose();
        return img;
    }
    // A table with striped rows, a light header and a green selection
    public static JTable table(TableModel model) {
        JTable t = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                if (c instanceof JComponent) {
                    ((JComponent) c).setOpaque(true);
                    ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                }
                c.setForeground(TEXT);
                c.setBackground(isRowSelected(row) ? SELECT : (row % 2 == 0 ? Color.WHITE : STRIPE));
                return c;
            }
        };
        t.setRowHeight(32);
        t.setFont(font(Font.PLAIN, 13));
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(BORDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 36));
        h.setDefaultRenderer((tbl, value, sel, focus, row, col) -> {
            JLabel l = new JLabel(value == null ? "" : value.toString());
            l.setOpaque(true);
            l.setBackground(HEADER);
            l.setForeground(TEXT);
            l.setFont(font(Font.BOLD, 12));
            l.setBorder(BorderFactory.createCompoundBorder( BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            return l;
        });
        return t;
    }
}
// A flat rounded button. Use the static methods to make one.

class Btn extends JButton {
    private Color base;
    private final Color hover;
    private Btn(String label, Color base, Color hover, Color text) {
        super(label);
        this.base = base; this.hover = hover;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(Font.BOLD, 13));
        setForeground(text);
        setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        setPreferredSize(new Dimension(getPreferredSize().width, 38));
    }
    @Override
    public void updateUI() {
        super.updateUI();
        setUI(new BasicButtonUI());   // plain look, so our own painting is used
    }
    public static Btn primary(String label) { return new Btn(label, Theme.ACCENT, Theme.ACCENT_DARK, Color.WHITE); }
    public static Btn danger(String label) { return new Btn(label, Theme.DANGER, new Color(0xB93636), Color.WHITE); }
    public static Btn secondary(String label) { return new Btn(label, Theme.SECONDARY, new Color(0x3D5F99), Color.WHITE); }
    public static Btn link(String label) { return new Btn(label, new Color(0, 0, 0, 0), new Color(0x1F, 0x8A, 0x4C, 30), Theme.ACCENT); }
    public static Btn ghost(String label) { return new Btn(label, new Color(255, 255, 255, 30), new Color(255, 255, 255, 60), Color.WHITE); }
    public static Btn nav(String label) {
        Btn b = new Btn(label, new Color(0, 0, 0, 0), new Color(255, 255, 255, 35), Color.WHITE);
        b.setHorizontalAlignment(LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 10));
        return b;
    }
    // Highlights the button of the page that is open
    public void setSelectedNav(boolean on) {
        base = on ? Theme.ACCENT : new Color(0, 0, 0, 0);
        repaint();
    }
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = !isEnabled() ? Theme.BORDER : getModel().isPressed() ? hover.darker()
                : getModel().isRollover() ? hover : base;
        g2.setColor(c);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
// A white rounded panel with a thin border

class Card extends JPanel {
    public Card() {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.dispose();
        super.paintComponent(g);
    }
}
// A text field that shows grey hint text while it is empty

class HintField extends JTextField {
    private final String hint;
    public HintField(String hint) { this.hint = hint; }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.MUTED);
            g2.setFont(getFont());
            g2.drawString(hint, getInsets().left + 2, (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
            g2.dispose();
        }
    }
}
// Every screen that can reload its data
interface Refreshable { void refresh(); }
// Home page: key numbers and the next sessions and fixtures

class DashboardPanel extends JPanel implements Refreshable {
    private final ClubSystem club;
    private final JLabel[] numbers = new JLabel[5];
    private final DefaultTableModel sessionModel = new DefaultTableModel(new String[]{"Date", "Time", "Player", "Coach"}, 0);
    private final DefaultTableModel fixtureModel = new DefaultTableModel(new String[]{"Date", "Opponent", "Venue"}, 0);
    public DashboardPanel(ClubSystem club, String user) {
        this.club = club;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel welcome = new JLabel("Welcome back, " + user);
        welcome.setFont(Theme.font(Font.BOLD, 24));
        welcome.setForeground(Theme.TEXT);
        JLabel today = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        today.setForeground(Theme.MUTED);
        JPanel header = new JPanel(new BorderLayout(0, 2));
        header.setOpaque(false);
        header.add(welcome, BorderLayout.NORTH);
        header.add(today, BorderLayout.CENTER);
        String[] captions = {"Players", "Coaches", "Booked sessions", "Upcoming fixtures", "Injured players"};
        JPanel stats = new JPanel(new GridLayout(1, 5, 16, 0));
        stats.setOpaque(false);
        for (int i = 0; i < 5; i++) {
            numbers[i] = new JLabel("0");
            numbers[i].setFont(Theme.font(Font.BOLD, 32));
            numbers[i].setForeground(i == 4 ? Theme.DANGER : Theme.ACCENT);
            JLabel caption = new JLabel(captions[i]);
            caption.setForeground(Theme.MUTED);
            Card card = new Card();
            card.setLayout(new BorderLayout(0, 4));
            card.add(numbers[i], BorderLayout.CENTER);
            card.add(caption, BorderLayout.SOUTH);
            stats.add(card);
        }
        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);
        JPanel lists = new JPanel(new GridLayout(1, 2, 16, 0));
        lists.setOpaque(false);
        lists.add(listCard("Upcoming training sessions", sessionModel));
        lists.add(listCard("Upcoming fixtures", fixtureModel));
        add(top, BorderLayout.NORTH);
        add(lists, BorderLayout.CENTER);
    }
    private Card listCard(String title, DefaultTableModel model) {
        JLabel l = new JLabel(title);
        l.setFont(Theme.font(Font.BOLD, 15));
        JTable t = Theme.table(model);
        t.setEnabled(false);   // read only
        JScrollPane scroll = new JScrollPane(t);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        Card card = new Card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(l, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }
    @Override
    public void refresh() {
        LocalDate today = LocalDate.now();
        int booked = 0, upcoming = 0, injured = 0;
        for (TrainingSession s : club.getSessions()) if (s.getStatus().equals("Booked")) booked++;
        for (Fixture f : club.getFixtures()) if (!f.getDate().isBefore(today)) upcoming++;
        for (Player p : club.getPlayers()) if (p.isInjured()) injured++;
        int[] values = {club.getPlayers().size(), club.getCoaches().size(), booked, upcoming, injured};
        for (int i = 0; i < 5; i++) numbers[i].setText("" + values[i]);
        sessionModel.setRowCount(0);
        club.getSessions().stream()
                .filter(s -> s.getStatus().equals("Booked") && !s.getDate().isBefore(today))
                .sorted(Comparator.comparing(TrainingSession::getDate).thenComparing(TrainingSession::getTime))
                .limit(8)
                .forEach(s -> sessionModel.addRow(new Object[]{s.getDate(), s.getTime(), s.getPlayer().getName(), s.getCoach().getName()}));
        fixtureModel.setRowCount(0);
        club.getFixtures().stream()
                .filter(f -> !f.getDate().isBefore(today))
                .sorted(Comparator.comparing(Fixture::getDate))
                .limit(8)
                .forEach(f -> fixtureModel.addRow(new Object[]{f.getDate(), f.getOpponent(), f.getVenue()}));
    }
}

abstract class Person {
    private String id;
    private String name;
    private int age;
    private String contact;
    public Person(String id, String name, int age, String contact) {
        this.id = id; this.name = name; this.age = age; this.contact = contact;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getContact() { return contact; }
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setContact(String contact) { this.contact = contact; }
    @Override
    public String toString() { return id + " - " + name; }
}

class Player extends Person {   // Inheritance
    private String nationality;
    private String position;
    private int jerseyNumber;
    private String contractType;
    private double baseSalary;
    private boolean injured;
    public Player(String id, String name, int age, String contact, String nationality,
                  String position, int jerseyNumber, String contractType,
                  double baseSalary, boolean injured) {
        super(id, name, age, contact);
        this.nationality = nationality; this.position = position;
        this.jerseyNumber = jerseyNumber; this.contractType = contractType;
        this.baseSalary = baseSalary; this.injured = injured;
    }
    public String getNationality() { return nationality; }
    public String getPosition() { return position; }
    public int getJerseyNumber() { return jerseyNumber; }
    public String getContractType() { return contractType; }
    public double getBaseSalary() { return baseSalary; }
    public boolean isInjured() { return injured; }
    public void setInjured(boolean injured) { this.injured = injured; }
    public void copyFrom(Player p) {
        setName(p.getName());
        setAge(p.getAge());
        setContact(p.getContact());
        nationality = p.nationality;
        position = p.position;
        jerseyNumber = p.jerseyNumber;
        contractType = p.contractType;
        baseSalary = p.baseSalary;
        injured = p.injured;
    }
}

class Coach extends Person {   // Inheritance
    private String specialization;
    private double monthlySalary;
    private String availableDays;     // e.g. MON,TUE,WED
    private LocalTime from;
    private LocalTime to;
    public Coach(String id, String name, int age, String contact, String specialization,
                 double monthlySalary, String availableDays, LocalTime from, LocalTime to) {
        super(id, name, age, contact);
        this.specialization = specialization; this.monthlySalary = monthlySalary;
        this.availableDays = availableDays.toUpperCase(); this.from = from;
        this.to = to;
    }
    // A session lasts 1 hour and must fit inside the coach's time slot
    public boolean worksAt(LocalDate date, LocalTime time) {
        String day = date.getDayOfWeek().name().substring(0, 3);
        int start = time.toSecondOfDay();
        return availableDays.contains(day)
                && start >= from.toSecondOfDay()
                && start + 3600 <= to.toSecondOfDay();
    }
    public String getSpecialization() { return specialization; }
    public double getMonthlySalary() { return monthlySalary; }
    public String getAvailableDays() { return availableDays; }
    public LocalTime getFrom() { return from; }
    public LocalTime getTo() { return to; }
}

class TrainingSession {
    private int id;
    private Player player;   // Association
    private Coach coach;     // Association
    private LocalDate date;
    private LocalTime time;
    private String status = "Booked";
    public TrainingSession(int id, Player player, Coach coach, LocalDate date, LocalTime time) {
        this.id = id; this.player = player; this.coach = coach; this.date = date; this.time = time;
    }
    public int getId() { return id; }
    public Player getPlayer() { return player; }
    public Coach getCoach() { return coach; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public String getStatus() { return status; }
    public void cancel() { status = "Cancelled"; }
    public void reschedule(LocalDate date, LocalTime time) {
        this.date = date; this.time = time;
    }
}

class Fixture {
    private LocalDate date;
    private String opponent;
    private String venue;
    private String result;
    public Fixture(LocalDate date, String opponent, String venue, String result) {
        this.date = date; this.opponent = opponent; this.venue = venue; this.result = result;
    }
    public LocalDate getDate() { return date; }
    public String getOpponent() { return opponent; }
    public String getVenue() { return venue; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
}

class PerformanceRecord {
    private Player player;
    private LocalDate date;
    private int appearances, goals, assists;
    private String injury, notes;
    public PerformanceRecord(Player player, LocalDate date, int appearances, int goals,
                             int assists, String injury, String notes) {
        this.player = player; this.date = date; this.appearances = appearances; this.goals = goals;
        this.assists = assists; this.injury = injury; this.notes = notes;
    }
    public Player getPlayer() { return player; }
    public LocalDate getDate() { return date; }
    public int getAppearances() { return appearances; }
    public int getGoals() { return goals; }
    public int getAssists() { return assists; }
    public String getInjury() { return injury; }
    public String getNotes() { return notes; }
}

class TrainingPlan {
    private Player player;
    private LocalDate date;
    private String drills;
    public TrainingPlan(Player player, LocalDate date, String drills) {
        this.player = player; this.date = date; this.drills = drills;
    }
    public Player getPlayer() { return player; }
    public LocalDate getDate() { return date; }
    public String getDrills() { return drills; }
}

class Payslip {
    private static final double APPEARANCE_FEE = 10000;
    private static final double GOAL_BONUS = 5000;
    private Player player;
    private YearMonth month;
    private int appearances, goals;
    public Payslip(Player player, YearMonth month, int appearances, int goals) {
        this.player = player; this.month = month; this.appearances = appearances; this.goals = goals;
    }
    // Fixed: salary only. Appearance: salary + fee per match.
    // Performance: salary + fee per match + bonus per goal.
    public double calculateWage() {
        double wage = player.getBaseSalary();
        if (!player.getContractType().equals("Fixed")) { wage += appearances * APPEARANCE_FEE; }
        if (player.getContractType().equals("Performance")) { wage += goals * GOAL_BONUS; }
        return wage;
    }
    public YearMonth getMonth() { return month; }
    public Player getPlayer() { return player; }
    public String getDetails() {
        return "PAYSLIP " + month
                + "\nPlayer: " + player
                + "\nContract: " + player.getContractType()
                + "\nBase salary: " + player.getBaseSalary()
                + "\nAppearances: " + appearances
                + "\nGoals: " + goals
                + "\nTotal wage: " + calculateWage() + "\n";
    }
}

class FileManager {
    public static void log(String action) {
        try (PrintWriter out = new PrintWriter(new FileWriter("log.txt", true))) {
            out.println(LocalDateTime.now() + "  " + action);
        } catch (IOException e) { System.out.println("Log error: " + e.getMessage()); }
    }
    public static void write(String path, String text) {
        File file = new File(path);
        if (file.getParentFile() != null) { file.getParentFile().mkdirs(); }
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.print(text);
        } catch (IOException e) { throw new IllegalStateException("Could not save " + path + ": " + e.getMessage()); }
    }
    // Makes text safe to put in one CSV cell
    public static String csv(Object value) { return "\"" + value.toString().replace("\"", "\"\"") + "\""; }
    // Line format: id;name;age;contact;specialization;salary;days;from;to
    public static List<Coach> loadCoaches(String path) {
        List<Coach> list = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) { return list; }
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] p = line.split(";");
                if (p.length == 9) {
                    list.add(new Coach(p[0], p[1], Integer.parseInt(p[2]), p[3], p[4], Double.parseDouble(p[5]), p[6],
                            LocalTime.parse(p[7]), LocalTime.parse(p[8])));
                }
            }
        } catch (IOException | RuntimeException e) { System.out.println("Could not load coaches: " + e.getMessage()); }
        return list;
    }
}

class ClubSystem {
    // Aggregation: these objects are created outside and can exist without the club
    private final List<Player> players = new ArrayList<>();
    private final List<Coach> coaches = new ArrayList<>();
    private final List<TrainingSession> sessions = new ArrayList<>();
    private final List<Fixture> fixtures = new ArrayList<>();
    private final List<PerformanceRecord> records = new ArrayList<>();
    private final List<TrainingPlan> plans = new ArrayList<>();
    private int nextSessionId = 1;
    public ClubSystem() {
        Database db = Database.get();
        if (db.isSeeded()) {
            db.load(this);   // data saved in an earlier run
            for (TrainingSession s : sessions) nextSessionId = Math.max(nextSessionId, s.getId() + 1);
        } else {             // first run: sample data
            coaches.addAll(FileManager.loadCoaches("coaches.txt"));
            addSampleData();
            save();
            db.markSeeded();
        }
    }
    // Writes all lists to the database (called after every button action)
    public void save() { Database.get().save(this); }
    // Starting records, so the tables are not empty
    private void addSampleData() {
        if (coaches.isEmpty()) {   // used when coaches.txt is not found
            addSampleCoach("C01", "Imran Khan", 40, "0300-1111111", "Tactics", 90000, "MON,TUE,WED,THU,FRI", 9, 17);
            addSampleCoach("C02", "Sara Ahmed", 35, "0300-2222222", "Fitness", 80000, "MON,WED,FRI,SAT", 8, 14);
            addSampleCoach("C03", "Bilal Raza", 38, "0300-3333333", "Goalkeeping", 75000, "TUE,THU,SAT", 10, 16);
        }
        players.add(new Player("P01", "Ahmed Ali", 24, "0301-1000001", "Pakistani", "Goalkeeper", 1, "Fixed", 60000, false));
        players.add(new Player("P02", "Usman Tariq", 22, "0301-1000002", "Pakistani", "Defender", 4, "Appearance", 50000, false));
        players.add(new Player("P03", "Hamza Sheikh", 25, "0301-1000003", "Pakistani", "Midfielder", 8, "Performance", 55000, false));
        players.add(new Player("P04", "Zain Malik", 21, "0301-1000004", "Pakistani", "Forward", 9, "Performance", 65000, false));
        players.add(new Player("P05", "Daniyal Shah", 23, "0301-1000005", "Pakistani", "Defender", 5, "Fixed", 45000, false));
        // Sample sessions on coming days
        addSampleSession(0, 0, DayOfWeek.MONDAY, 10);
        addSampleSession(1, 1, DayOfWeek.WEDNESDAY, 9);
        addSampleSession(2, 2, DayOfWeek.TUESDAY, 11);
        LocalDate today = LocalDate.now();
        fixtures.add(new Fixture(today.minusDays(7), "City United", "Home Ground", "2-1"));
        fixtures.add(new Fixture(today.plusDays(7), "Port FC", "Away", ""));
        fixtures.add(new Fixture(today.plusDays(14), "Coastal Stars", "Home Ground", ""));
        records.add(new PerformanceRecord(players.get(0), today, 1, 0, 0, "", "Good saves"));
        records.add(new PerformanceRecord(players.get(2), today, 1, 1, 1, "", "Good passing"));
        records.add(new PerformanceRecord(players.get(3), today, 1, 2, 0, "", "Great finishing"));
    }
    // Adds a session only if the coach list allows it (coaches.txt may be different)
    private void addSampleSession(int p, int c, DayOfWeek day, int hour) {
        if (c >= coaches.size()) return;
        LocalDate date = LocalDate.now().with(java.time.temporal.TemporalAdjusters.next(day));
        if (coaches.get(c).worksAt(date, LocalTime.of(hour, 0))) {
            sessions.add(new TrainingSession(nextSessionId++, players.get(p), coaches.get(c), date, LocalTime.of(hour, 0)));
        }
    }
    private void addSampleCoach(String id, String name, int age, String contact, String spec,
                                double salary, String days, int from, int to) {
        coaches.add(new Coach(id, name, age, contact, spec, salary, days, LocalTime.of(from, 0), LocalTime.of(to, 0)));
    }
    public List<Player> getPlayers() { return players; }
    public List<Coach> getCoaches() { return coaches; }
    public List<TrainingSession> getSessions() { return sessions; }
    public List<Fixture> getFixtures() { return fixtures; }
    public List<PerformanceRecord> getRecords() { return records; }
    public List<TrainingPlan> getPlans() { return plans; }
    public Player findPlayer(String id) {
        for (Player p : players) { if (p.getId().equalsIgnoreCase(id)) return p; }
        return null;
    }
    public Coach findCoach(String id) {
        for (Coach c : coaches) { if (c.getId().equalsIgnoreCase(id)) return c; }
        return null;
    }
    public void addPlayer(Player player) {
        if (findPlayer(player.getId()) != null) { throw new IllegalArgumentException("Player ID already exists"); }
        checkJersey(player);
        players.add(player);
        FileManager.log("Added player " + player);
    }
    public void updatePlayer(Player player) {
        Player old = findPlayer(player.getId());
        if (old == null) throw new IllegalArgumentException("Player not found");
        checkJersey(player);
        old.copyFrom(player);   // same object, so sessions and records stay linked
        FileManager.log("Updated player " + player);
    }
    private void checkJersey(Player player) {
        for (Player p : players) {
            if (!p.getId().equalsIgnoreCase(player.getId()) && p.getJerseyNumber() == player.getJerseyNumber()) {
                throw new IllegalArgumentException("Jersey number already taken");
            }
        }
    }
    public void deletePlayer(String id) {
        Player p = findPlayer(id);
        sessions.removeIf(s -> s.getPlayer() == p);
        records.removeIf(r -> r.getPlayer() == p);
        plans.removeIf(t -> t.getPlayer() == p);
        players.remove(p);
        FileManager.log("Deleted player " + p);
    }
    public void addCoach(Coach coach) {
        if (findCoach(coach.getId()) != null) { throw new IllegalArgumentException("Coach ID already exists"); }
        coaches.add(coach);
        FileManager.log("Added coach " + coach);
    }
    public void deleteCoach(String id) {
        Coach c = findCoach(id);
        sessions.removeIf(s -> s.getCoach() == c);
        coaches.remove(c);
        FileManager.log("Deleted coach " + c);
    }
    private void checkSlot(Player p, Coach c, LocalDate date, LocalTime time, TrainingSession ignore) {
        if (p == null || c == null) { throw new IllegalArgumentException("Add a player and a coach first"); }
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Date and time are in the past");
        }
        if (!c.worksAt(date, time)) { throw new IllegalArgumentException("Coach is not available on this day or time"); }
        for (TrainingSession s : sessions) {
            boolean overlap = s.getDate().equals(date)
                    && Math.abs(s.getTime().toSecondOfDay() - time.toSecondOfDay()) < 3600;
            if (s != ignore && s.getStatus().equals("Booked") && overlap
                    && (s.getCoach() == c || s.getPlayer() == p)) {
                throw new IllegalArgumentException("Coach or player already has a session then");
            }
        }
    }
    public void book(Player p, Coach c, LocalDate date, LocalTime time) {
        checkSlot(p, c, date, time, null);
        sessions.add(new TrainingSession(nextSessionId++, p, c, date, time));
        FileManager.log("Booked session: " + p + " with " + c + " on " + date + " " + time);
    }
    public void reschedule(TrainingSession s, LocalDate date, LocalTime time) {
        if (s.getStatus().equals("Cancelled")) {
            throw new IllegalArgumentException("A cancelled session cannot be rescheduled");
        }
        checkSlot(s.getPlayer(), s.getCoach(), date, time, s);
        s.reschedule(date, time);
        FileManager.log("Rescheduled session " + s.getId() + " to " + date + " " + time);
    }
    public void cancel(TrainingSession s) {
        s.cancel();
        FileManager.log("Cancelled session " + s.getId());
    }
    public void addFixture(Fixture f) {
        fixtures.add(f);
        FileManager.log("Added fixture against " + f.getOpponent());
    }
    public void addRecord(PerformanceRecord r) {
        records.add(r);
        r.getPlayer().setInjured(!r.getInjury().isEmpty());
        FileManager.log("Added performance record for " + r.getPlayer());
    }
    public void addPlan(TrainingPlan t) {
        String path = "trainingplans/" + t.getPlayer().getId() + "_" + t.getDate() + ".txt";
        FileManager.write(path, "Player: " + t.getPlayer() + "\nDate: " + t.getDate()
                + "\nDrills:\n" + t.getDrills() + "\n");
        plans.add(t);
        FileManager.log("Saved training plan " + path);
    }
    public Payslip createPayslip(Player p, YearMonth month) {
        if (p == null) throw new IllegalArgumentException("Add a player first");
        int apps = 0, goals = 0;
        for (PerformanceRecord r : records) {
            if (r.getPlayer() == p && YearMonth.from(r.getDate()).equals(month)) {
                apps += r.getAppearances();
                goals += r.getGoals();
            }
        }
        Payslip slip = new Payslip(p, month, apps, goals);
        FileManager.write("payslips/" + p.getId() + "_" + month + ".txt", slip.getDetails());
        FileManager.log("Created payslip for " + p);
        return slip;
    }
    public void exportCsv() {
        StringBuilder s = new StringBuilder("ID,Player,Coach,Date,Time,Status\n");
        for (TrainingSession t : sessions) {
            s.append(t.getId()).append(',').append(FileManager.csv(t.getPlayer().getName())).append(',')
             .append(FileManager.csv(t.getCoach().getName())).append(',').append(t.getDate()).append(',')
             .append(t.getTime()).append(',').append(t.getStatus()).append('\n');
        }
        FileManager.write("training_schedule.csv", s.toString());
        StringBuilder f = new StringBuilder("Date,Opponent,Venue,Result\n");
        for (Fixture x : fixtures) {
            f.append(x.getDate()).append(',').append(FileManager.csv(x.getOpponent())).append(',')
             .append(FileManager.csv(x.getVenue())).append(',').append(FileManager.csv(x.getResult())).append('\n');
        }
        FileManager.write("fixtures.csv", f.toString());
        FileManager.log("Exported schedule and fixtures");
    }
}
// Common layout for every page: form card on top, searchable table card below

abstract class BasePanel extends JPanel implements Refreshable {
    protected final ClubSystem club;
    protected final DefaultTableModel model;
    protected final JTable table;
    private final JPanel form = new JPanel(new GridBagLayout());
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private int fields = 0;
    public BasePanel(ClubSystem club, String heading, String... columns) {
        this.club = club;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = Theme.table(model);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        // Search bar: filters while typing, and with the buttons
        HintField search = new HintField("Type to search...");
        search.setPreferredSize(new Dimension(300, 38));
        Runnable filter = () -> sorter.setRowFilter(RowFilter.regexFilter(
                "(?i)" + java.util.regex.Pattern.quote(search.getText().trim())));
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter.run(); }
            public void removeUpdate(DocumentEvent e) { filter.run(); }
            public void changedUpdate(DocumentEvent e) { filter.run(); }
        });
        Btn searchButton = Btn.secondary("Search");
        searchButton.addActionListener(e -> filter.run());
        Btn showAll = Btn.secondary("Show All");
        showAll.addActionListener(e -> search.setText(""));
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchBar.setOpaque(false);
        searchBar.add(search);
        searchBar.add(Box.createHorizontalStrut(10));
        searchBar.add(searchButton);
        searchBar.add(Box.createHorizontalStrut(10));
        searchBar.add(showAll);
        // Card 1: form and action buttons
        JLabel title = new JLabel(heading);
        title.setFont(Theme.font(Font.BOLD, 16));
        title.setForeground(Theme.TEXT);
        form.setOpaque(false);
        buttons.setOpaque(false);
        Card formCard = new Card();
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.add(title, BorderLayout.NORTH);
        formCard.add(form, BorderLayout.CENTER);
        formCard.add(buttons, BorderLayout.SOUTH);
        // Card 2: table
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        Card tableCard = new Card();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);
        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }
    // Adds a label and an input to the form (4 per row)
    protected <T extends JComponent> T field(String label, T input) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.PLAIN, 12));
        l.setForeground(Theme.MUTED);
        input.setPreferredSize(new Dimension(180, input instanceof JScrollPane ? input.getPreferredSize().height : 36));
        if (input instanceof JCheckBox) input.setOpaque(false);
        JPanel cell = new JPanel(new BorderLayout(0, 4));
        cell.setOpaque(false);
        cell.add(l, BorderLayout.NORTH);
        cell.add(input, BorderLayout.CENTER);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = fields % 4;
        g.gridy = fields / 4;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTH;
        g.insets = new Insets(0, 0, 12, 16);
        form.add(cell, g);
        fields++;
        return input;
    }
    protected JTextField text(String label) { return field(label, new JTextField()); }
    // Adds a button; input mistakes are shown in a dialog
    protected void button(String name, Runnable action) {
        boolean first = buttons.getComponentCount() == 0;
        Btn b = name.startsWith("Delete") || name.startsWith("Cancel") ? Btn.danger(name)
                : first ? Btn.primary(name) : Btn.secondary(name);
        b.addActionListener(e -> {
            try {
                action.run();
                club.save();
                refresh();
            } catch (NumberFormatException ex) {
                error("Please enter a valid number");
            } catch (java.time.DateTimeException ex) {
                error("Use date YYYY-MM-DD, time HH:MM and month YYYY-MM");
            } catch (IllegalArgumentException | IllegalStateException ex) { error(ex.getMessage()); }
        });
        if (!first) buttons.add(Box.createHorizontalStrut(10));
        buttons.add(b);
    }
    protected String required(JTextField f, String name) {
        String s = f.getText().trim();
        if (s.isEmpty()) throw new IllegalArgumentException(name + " is required");
        return s;
    }
    // Row number in the list behind the table (works while searching or sorting)
    protected int selected() {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a row in the table first");
        return table.convertRowIndexToModel(row);
    }
    protected <T> void fill(JComboBox<T> box, java.util.List<T> items) {
        Object old = box.getSelectedItem();
        box.removeAllItems();
        items.forEach(box::addItem);
        if (items.contains(old)) box.setSelectedItem(old);
    }
    protected boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    protected void info(String message) { JOptionPane.showMessageDialog(this, message); }
    private void error(String message) { JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE); }
    public abstract void refresh();   // Polymorphism
}

class PlayerPanel extends BasePanel {
    private final JTextField id = text("Player ID");
    private final JTextField name = text("Name");
    private final JTextField age = text("Age");
    private final JTextField contact = text("Contact");
    private final JTextField nationality = text("Nationality");
    private final JComboBox<String> position = field("Position",
            new JComboBox<>(new String[]{"Goalkeeper", "Defender", "Midfielder", "Forward"}));
    private final JTextField jersey = text("Jersey No.");
    private final JComboBox<String> contract = field("Contract",
            new JComboBox<>(new String[]{"Fixed", "Appearance", "Performance"}));
    private final JTextField salary = text("Base Salary");
    private final JCheckBox injured = field("Injured", new JCheckBox());
    public PlayerPanel(ClubSystem club) {
        super(club, "Player Details", "ID", "Name", "Age", "Contact", "Nationality", "Position", "Jersey", "Contract", "Salary", "Injured");
        button("Add", () -> { club.addPlayer(read()); info("Player added"); });
        button("Update", () -> { club.updatePlayer(read()); info("Player updated"); });
        button("Delete", () -> {
            String pid = model.getValueAt(selected(), 0).toString();
            if (confirm("Delete this player and their sessions and records?")) club.deletePlayer(pid);
        });
        // Clicking a row fills the form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (table.getSelectedRow() < 0) return;
            Player p = club.findPlayer(model.getValueAt(selected(), 0).toString());
            id.setText(p.getId()); name.setText(p.getName()); age.setText("" + p.getAge()); contact.setText(p.getContact());
            nationality.setText(p.getNationality()); position.setSelectedItem(p.getPosition());
            jersey.setText("" + p.getJerseyNumber()); contract.setSelectedItem(p.getContractType());
            salary.setText("" + p.getBaseSalary()); injured.setSelected(p.isInjured());
        });
    }
    private Player read() {
        int years = Integer.parseInt(required(age, "Age"));
        int number = Integer.parseInt(required(jersey, "Jersey number"));
        double pay = Double.parseDouble(required(salary, "Salary"));
        if (years <= 0 || number <= 0 || pay < 0) { throw new IllegalArgumentException("Numbers must be positive"); }
        return new Player(required(id, "ID"), required(name, "Name"), years,
                contact.getText().trim(), nationality.getText().trim(), (String) position.getSelectedItem(), number,
                (String) contract.getSelectedItem(), pay, injured.isSelected());
    }
    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Player p : club.getPlayers()) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getContact(), p.getNationality(),
                p.getPosition(), p.getJerseyNumber(), p.getContractType(), p.getBaseSalary(),
                p.isInjured() ? "Yes" : "No"});
        }
    }
}

class CoachPanel extends BasePanel {
    private final JTextField id = text("Coach ID");
    private final JTextField name = text("Name");
    private final JTextField age = text("Age");
    private final JTextField contact = text("Contact");
    private final JTextField spec = text("Specialization");
    private final JTextField salary = text("Monthly Salary");
    private final JTextField days = text("Days (MON,TUE)");
    private final JTextField from = text("From (HH:MM)");
    private final JTextField to = text("To (HH:MM)");
    public CoachPanel(ClubSystem club) {
        super(club, "Coach Details", "ID", "Name", "Age", "Contact", "Specialization", "Salary", "Days", "From", "To");
        button("Add", () -> {
            LocalTime start = LocalTime.parse(from.getText().trim());
            LocalTime end = LocalTime.parse(to.getText().trim());
            if (!start.isBefore(end)) throw new IllegalArgumentException("'From' must be before 'To'");
            club.addCoach(new Coach(required(id, "ID"), required(name, "Name"),
                    Integer.parseInt(required(age, "Age")), contact.getText().trim(),
                    required(spec, "Specialization"), Double.parseDouble(required(salary, "Salary")),
                    required(days, "Days"), start, end));
            info("Coach added");
        });
        button("Delete", () -> {
            String cid = model.getValueAt(selected(), 0).toString();
            if (confirm("Delete this coach and their sessions?")) club.deleteCoach(cid);
        });
    }
    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Coach c : club.getCoaches()) {
            model.addRow(new Object[]{c.getId(), c.getName(), c.getAge(), c.getContact(),
                c.getSpecialization(), c.getMonthlySalary(), c.getAvailableDays(), c.getFrom(), c.getTo()});
        }
    }
}

class SessionPanel extends BasePanel {
    private final JComboBox<Player> player = field("Player", new JComboBox<>());
    private final JComboBox<Coach> coach = field("Coach", new JComboBox<>());
    private final JTextField date = text("Date (YYYY-MM-DD)");
    private final JTextField time = text("Time (HH:MM)");
    public SessionPanel(ClubSystem club) {
        super(club, "Book a Training Session", "ID", "Player", "Coach", "Date", "Time", "Status");
        button("Book", () -> {
            club.book((Player) player.getSelectedItem(), (Coach) coach.getSelectedItem(), date(), time());
            info("Session booked");
        });
        button("Reschedule", () -> {
            club.reschedule(club.getSessions().get(selected()), date(), time());
            info("Session rescheduled");
        });
        button("Cancel Session", () -> {
            TrainingSession s = club.getSessions().get(selected());
            if (confirm("Cancel this session?")) club.cancel(s);
        });
        button("Delete", () -> {
            int row = selected();
            if (confirm("Delete this session?")) club.getSessions().remove(row);
        });
        button("Export CSV", () -> { club.exportCsv(); info("CSV files saved"); });
    }
    private LocalDate date() { return LocalDate.parse(date.getText().trim()); }
    private LocalTime time() { return LocalTime.parse(time.getText().trim()); }
    @Override
    public void refresh() {
        fill(player, club.getPlayers());
        fill(coach, club.getCoaches());
        model.setRowCount(0);
        for (TrainingSession s : club.getSessions()) {
            model.addRow(new Object[]{s.getId(), s.getPlayer(), s.getCoach(), s.getDate(), s.getTime(), s.getStatus()});
        }
    }
}

class FixturePanel extends BasePanel {
    private final JTextField date = text("Date (YYYY-MM-DD)");
    private final JTextField opponent = text("Opponent");
    private final JTextField venue = text("Venue");
    private final JTextField result = text("Result");
    public FixturePanel(ClubSystem club) {
        super(club, "Match Fixture", "Date", "Opponent", "Venue", "Result", "Status");
        button("Add", () -> club.addFixture(new Fixture(LocalDate.parse(date.getText().trim()),
                required(opponent, "Opponent"), required(venue, "Venue"), result.getText().trim())));
        button("Update Result", () ->
                club.getFixtures().get(selected()).setResult(required(result, "Result")));
        button("Delete", () -> {
            int row = selected();
            if (confirm("Delete this fixture?")) club.getFixtures().remove(row);
        });
        button("Export CSV", () -> { club.exportCsv(); info("CSV files saved"); });
    }
    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Fixture f : club.getFixtures()) {
            model.addRow(new Object[]{f.getDate(), f.getOpponent(), f.getVenue(), f.getResult(),
                f.getDate().isBefore(LocalDate.now()) ? "Played" : "Upcoming"});
        }
    }
}

class PerformancePanel extends BasePanel {
    private final JComboBox<Player> player = field("Player", new JComboBox<>());
    private final JTextField date = text("Date (YYYY-MM-DD)");
    private final JTextField appearances = text("Appearances");
    private final JTextField goals = text("Goals");
    private final JTextField assists = text("Assists");
    private final JTextField injury = text("Injury (blank = fit)");
    private final JTextArea notes = new JTextArea(3, 15);
    private final JTextArea drills = new JTextArea(3, 15);
    public PerformancePanel(ClubSystem club) {
        super(club, "Performance Record and Training Plan", "Player", "Date", "Apps", "Goals", "Assists", "Injury", "Coach Notes");
        field("Coach Notes", new JScrollPane(notes));
        field("Training Drills", new JScrollPane(drills));
        button("Add Record", () -> {
            int a = Integer.parseInt(required(appearances, "Appearances"));
            int g = Integer.parseInt(required(goals, "Goals"));
            int s = Integer.parseInt(required(assists, "Assists"));
            if (a < 0 || g < 0 || s < 0) throw new IllegalArgumentException("Numbers cannot be negative");
            club.addRecord(new PerformanceRecord(chosen(), date(), a, g, s,
                    injury.getText().trim(), notes.getText().trim()));
            info("Record added");
        });
        button("Delete Record", () -> {
            int row = selected();
            if (confirm("Delete this record?")) club.getRecords().remove(row);
        });
        button("Save Training Plan", () -> {
            if (drills.getText().trim().isEmpty()) throw new IllegalArgumentException("Enter the drills");
            club.addPlan(new TrainingPlan(chosen(), date(), drills.getText().trim()));
            info("Training plan saved");
        });
        button("View Plans", () -> {
            Player p = chosen();
            StringBuilder s = new StringBuilder();
            for (TrainingPlan t : club.getPlans()) {
                if (t.getPlayer() == p) s.append(t.getDate()).append(":\n").append(t.getDrills()).append("\n\n");
            }
            info(s.length() == 0 ? "No training plans" : s.toString());
        });
    }
    private Player chosen() {
        Player p = (Player) player.getSelectedItem();
        if (p == null) throw new IllegalArgumentException("Add a player first");
        return p;
    }
    private LocalDate date() { return LocalDate.parse(date.getText().trim()); }
    @Override
    public void refresh() {
        fill(player, club.getPlayers());
        model.setRowCount(0);
        for (PerformanceRecord r : club.getRecords()) {
            model.addRow(new Object[]{r.getPlayer(), r.getDate(), r.getAppearances(), r.getGoals(),
                r.getAssists(), r.getInjury(), r.getNotes()});
        }
    }
}

class PayrollPanel extends BasePanel {
    private final JComboBox<Player> player = field("Player", new JComboBox<>());
    private final JTextField month = text("Month (YYYY-MM)");
    public PayrollPanel(ClubSystem club) {
        super(club, "Monthly Wage", "Player", "Month", "Contract", "Wage");
        month.setText(YearMonth.now().toString());
        button("Calculate Wage", () -> {
            Payslip slip = club.createPayslip((Player) player.getSelectedItem(), YearMonth.parse(month.getText().trim()));
            addRow(slip);
            info(slip.getDetails());
        });
        button("Delete", () -> {
            int row = selected();
            if (confirm("Remove this payslip from the list?")) model.removeRow(row);
        });
        // Sample payslips for the first three players
        for (int i = 0; i < Math.min(3, club.getPlayers().size()); i++) {
            addRow(club.createPayslip(club.getPlayers().get(i), YearMonth.now()));
        }
    }
    private void addRow(Payslip slip) {
        model.addRow(new Object[]{slip.getPlayer(), slip.getMonth(),
            slip.getPlayer().getContractType(), slip.calculateWage()});
    }
    @Override
    public void refresh() {
        fill(player, club.getPlayers());   // payslip rows stay in the table
    }
}