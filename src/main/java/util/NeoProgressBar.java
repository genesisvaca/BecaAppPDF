package util;

import javax.swing.*;
import java.awt.*;

public class NeoProgressBar extends JProgressBar {

    public NeoProgressBar(int min, int max) {
        super(min, max);
        setOpaque(false);
        setBorderPainted(false);
        setStringPainted(false);
        setPreferredSize(new Dimension(260, 10)); // finita tipo web
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int arc = h; // redondeo total

        // Track (fondo)
        g2.setColor(new Color(0xE7EDF6));
        g2.fillRoundRect(0, 0, w, h, arc, arc);

        // Fill
        int range = getMaximum() - getMinimum();
        double pct = range == 0 ? 0 : (getValue() - getMinimum()) / (double) range;
        int fillW = (int) Math.round(w * pct);

        if (fillW > 0) {
            g2.setColor(NeoUI.ACCENT);
            g2.fillRoundRect(0, 0, fillW, h, arc, arc);

            // brillo suave arriba (detalle "web")
            g2.setColor(new Color(255, 255, 255, 110));
            g2.fillRoundRect(0, 0, fillW, Math.max(2, h / 2), arc, arc);
        }

        g2.dispose();
    }
}
