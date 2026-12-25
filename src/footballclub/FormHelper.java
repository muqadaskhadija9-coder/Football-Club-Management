package footballclub;

import java.awt.Component;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

// Small methods used by the button code of all the forms
public class FormHelper {
    // Runs a button action, saves and reloads the page. Input mistakes are shown in a dialog.
    public static <P extends Component & Refreshable> void run(P page, ClubSystem club, Runnable action) {
        try {
            action.run();
            club.save();
            page.refresh();
        } catch (NumberFormatException ex) {
            error(page, "Please enter a valid number");
        } catch (java.time.DateTimeException ex) {
            error(page, "Use date YYYY-MM-DD, time HH:MM and month YYYY-MM");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error(page, ex.getMessage());
        }
    }

    public static String required(JTextField f, String name) {
        String s = f.getText().trim();
        if (s.isEmpty()) throw new IllegalArgumentException(name + " is required");
        return s;
    }

    // Row number in the list behind the table (works while searching or sorting)
    public static int selected(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a row in the table first");
        return table.convertRowIndexToModel(row);
    }

    // Makes the table sortable and filters it while the user types
    public static void installSearch(JTable table, JTextField search) {
        table.setRowSorter(new TableRowSorter<>((DefaultTableModel) table.getModel()));
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { search(table, search); }
            public void removeUpdate(DocumentEvent e) { search(table, search); }
            public void changedUpdate(DocumentEvent e) { search(table, search); }
        });
    }

    public static void search(JTable table, JTextField search) {
        ((TableRowSorter<?>) table.getRowSorter()).setRowFilter(
                RowFilter.regexFilter("(?i)" + Pattern.quote(search.getText().trim())));
    }

    // Reloads a combo box but keeps the selected item
    public static <T> void fill(JComboBox<T> box, List<T> items) {
        Object old = box.getSelectedItem();
        box.removeAllItems();
        items.forEach(box::addItem);
        if (items.contains(old)) box.setSelectedItem(old);
    }

    public static boolean confirm(Component page, String message) {
        return JOptionPane.showConfirmDialog(page, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void info(Component page, String message) { JOptionPane.showMessageDialog(page, message); }

    public static void error(Component page, String message) {
        JOptionPane.showMessageDialog(page, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
