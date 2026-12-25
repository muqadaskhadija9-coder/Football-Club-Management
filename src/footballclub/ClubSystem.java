package footballclub;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class ClubSystem {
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
