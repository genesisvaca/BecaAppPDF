package util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;

public class BackgroundImagePanel extends JPanel {

    private final Image image;
    private final float overlayOpacity;
    private final int radius = 22;

    public BackgroundImagePanel(URL imageUrl, float overlayOpacity) {
        this.image = imageUrl != null ? new ImageIcon(imageUrl).getImage() : null;
        this.overlayOpacity = overlayOpacity;
        setOpaque(false);
        setLayout(new BorderLayout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();


        Shape clip = new RoundRectangle2D.Float(
                0, 0, w, h,
                radius, radius
        );
        g2.setClip(clip);

        // Imagen de fondo
        if (image != null) {
            g2.drawImage(image, 0, 0, w, h, this);
        }

        // Overlay oscuro (para legibilidad del texto)
        g2.setColor(new Color(0, 0, 0, Math.round(overlayOpacity * 255)));
        g2.fillRect(0, 0, w, h);

        g2.dispose();
        super.paintComponent(g);
    }
}
