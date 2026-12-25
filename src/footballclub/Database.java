package footballclub;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;

// All database code is in this class. Data is stored in the MS Access file club.accdb
// (JDBC driver: UCanAccess). The file is created automatically if it does not exist.
public class Database {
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
