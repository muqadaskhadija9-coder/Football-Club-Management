package footballclub;

import java.awt.*;
import javax.swing.JPanel;

// Blue to green background of the login form
public class GradientPanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR, getWidth(), getHeight(), new Color(0x14663A)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
