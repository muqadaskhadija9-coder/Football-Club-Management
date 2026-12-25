package footballclub;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// Runtime look shared by every form. Colors, fonts and texts are set in the GUI Builder;
// this class only adds what the designer cannot do (rounded buttons, striped tables, logo).
public class Theme {
    public static final Color SIDEBAR = new Color(0x0F1F3D);
    public static final Color ACCENT = new Color(0x1F8A4C);
    public static final Color SECONDARY = new Color(0x2F4B7C);
    public static final Color BG = new Color(0xF3F5F9);
    public static final Color BORDER = new Color(0xDCE1EA);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color STRIPE = new Color(0xF8FAFC);
    public static final Color HEADER = new Color(0xEEF2F7);
    public static final Color SELECT = new Color(0xD7F0E1);

    public static Font font(int style, int size) { return new Font("Segoe UI", style, size); }

    // Call once, before any window is created
    public static void install() {
        UIManager.put("defaultFont", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("control", BG);
        UIManager.put("nimbusBase", SECONDARY);
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusSelectionBackground", ACCENT);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) UIManager.setLookAndFeel(info.getClassName());
            }
        } catch (Exception e) {
            // the normal look is used
        }
    }

    // Styles every button and table inside a form. Call it after initComponents().
    public static void apply(Container form) {
        for (Component c : form.getComponents()) {
            if (c instanceof JButton) {
                styleButton((JButton) c);
            } else if (c instanceof JTable) {
                styleTable((JTable) c);
            } else if (c instanceof JScrollPane) {
                ((JScrollPane) c).getViewport().setBackground(Color.WHITE);
                apply((Container) c);
            } else if (c instanceof JPanel || c instanceof JViewport || c instanceof JRootPane || c instanceof JLayeredPane) {
                apply((Container) c);
            }
        }
    }

    private static void styleButton(JButton b) {
        b.setUI(new FlatButtonUI());
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (!b.isPreferredSizeSet()) b.setPreferredSize(new Dimension(b.getPreferredSize().width, 38));
    }

    // Striped rows, a light header and a green selection
    private static void styleTable(JTable t) {
        t.setRowHeight(32);
        t.setFont(font(Font.PLAIN, 13));
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(BORDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, sel, false, row, col);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setForeground(TEXT);
                setBackground(sel ? SELECT : (row % 2 == 0 ? Color.WHITE : STRIPE));
                return this;
            }
        });
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 36));
        h.setDefaultRenderer((tbl, value, sel, focus, row, col) -> {
            JLabel l = new JLabel(value == null ? "" : value.toString());
            l.setOpaque(true);
            l.setBackground(HEADER);
            l.setForeground(TEXT);
            l.setFont(font(Font.BOLD, 12));
            l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            return l;
        });
    }

    // Round "FC" badge used as the app logo
    public static BufferedImage logo(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        int d = size - 1;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillOval(0, 0, d, d);
        g.setColor(ACCENT);
        g.fillOval(d / 14, d / 14, d - d / 7, d - d / 7);
        g.setColor(Color.WHITE);
        g.setFont(font(Font.BOLD, d * 2 / 5));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("FC", (d - fm.stringWidth("FC")) / 2, (d + fm.getAscent() - fm.getDescent()) / 2);
        g.dispose();
        return img;
    }
}
