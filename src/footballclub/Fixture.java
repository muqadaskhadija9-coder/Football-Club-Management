package footballclub;

import java.time.LocalDate;

public class Fixture {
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
