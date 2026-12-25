package footballclub;

import java.time.LocalDate;

public class PerformanceRecord {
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
