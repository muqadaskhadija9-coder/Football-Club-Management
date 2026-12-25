package footballclub;

import java.time.LocalDate;
import java.time.LocalTime;

public class TrainingSession {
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
