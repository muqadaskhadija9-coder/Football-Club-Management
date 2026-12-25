package footballclub;

import java.time.LocalDate;

public class TrainingPlan {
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
