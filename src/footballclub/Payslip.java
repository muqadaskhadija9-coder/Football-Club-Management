package footballclub;

import java.time.YearMonth;

public class Payslip {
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
