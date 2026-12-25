package footballclub;

import java.awt.*;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;

// Paints a flat rounded button in the background color chosen in the GUI Builder
public class FlatButtonUI extends BasicButtonUI {
    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        Color color = b.getBackground();
        if (!b.isEnabled()) color = Theme.BORDER;
        else if (b.getModel().isPressed()) color = mix(color, b.getForeground(), 0.25);
        else if (b.getModel().isRollover()) color = mix(color, b.getForeground(), 0.12);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
        g2.dispose();
        super.paint(g, c);
    }

    private static Color mix(Color a, Color b, double part) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * part),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * part),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * part));
    }
}
