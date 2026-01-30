package util;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class HeroPanel extends JPanel {

    private final Image image;
    private final float overlayAlpha;
    private final Color overlayColor;

    public HeroPanel(URL imageUrl, int preferredH, float overlayAlpha) {
        this.image = (imageUrl != null) ? new ImageIcon(imageUrl).getImage() : null;
        this.overlayAlpha = overlayAlpha;
        this.overlayColor = new Color(0, 0, 0);

        setOpaque(false);
        setPreferredSize(new Dimension(10, preferredH));
        setLayout(new BorderLayout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (image != null) {
            // “cover” (tipo CSS background-size: cover)
            int iw = image.getWidth(null);
            int ih = image.getHeight(null);

            double scale = Math.max(w / (double) iw, h / (double) ih);
            int sw = (int) Math.round(iw * scale);
            int sh = (int) Math.round(ih * scale);

            int x = (w - sw) / 2;
            int y = (h - sh) / 2;

            g2.drawImage(image, x, y, sw, sh, null);
        } else {
            g2.setColor(new Color(0x22304A));
            g2.fillRect(0, 0, w, h);
        }

        // overlay oscuro
        g2.setComposite(AlphaComposite.SrcOver.derive(overlayAlpha));
        g2.setColor(overlayColor);
        g2.fillRect(0, 0, w, h);

        // degradado suave abajo (queda más “web”)
        g2.setComposite(AlphaComposite.SrcOver);
        GradientPaint gp = new GradientPaint(0, h * 0.55f, new Color(0,0,0,0),
                0, h, new Color(0,0,0,160));
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        g2.dispose();
    }
}
