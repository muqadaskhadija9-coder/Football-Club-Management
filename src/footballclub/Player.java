package footballclub;

public class Player extends Person {   // Inheritance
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
