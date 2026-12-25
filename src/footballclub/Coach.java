package footballclub;

import java.time.LocalDate;
import java.time.LocalTime;

public class Coach extends Person {   // Inheritance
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
