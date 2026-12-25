package footballclub;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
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
