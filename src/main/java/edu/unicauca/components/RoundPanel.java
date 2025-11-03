package edu.unicauca.components;

import javax.swing.*;
import java.awt.*;

/**
 *
 * @author laura
 */
public class RoundPanel extends JPanel {

    private int cornerRadius;
    private Color borderColor;
    private int borderThickness;

    public RoundPanel(int radius, Color backgroundColor) {
        this(radius, backgroundColor, new Color(230, 230, 230), 1);
    }

    public RoundPanel(int radius, Color backgroundColor, Color borderColor, int borderThickness) {
        this.cornerRadius = radius;
        this.borderColor = borderColor;
        this.borderThickness = borderThickness;
        setBackground(backgroundColor);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Fondo redondeado
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);

        // Borde redondeado
        if (borderThickness > 0) {
            g2.setStroke(new BasicStroke(borderThickness));
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }

        g2.dispose();
    }
}
