package util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class NeoUI {

    // Paleta limpia tipo “institucional moderno”
    public static final Color BG = new Color(0xF3F6FB);
    public static final Color SURFACE = new Color(0xFFFFFF);
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color MUTED = new Color(0x64748B);

    // Acento azul (muy estilo web informativa moderna)
    public static final Color ACCENT = new Color(0x2563EB);
    public static final Color ACCENT_HOVER = new Color(0x1D4ED8);
    public static final Color ACCENT_PRESSED = new Color(0x1E40AF);

    public static final Color OUTLINE = new Color(0xD6DEEA);
    public static final Color ERROR = new Color(0xDC2626);

    public static Font fontTitle() { return new Font("SansSerif", Font.BOLD, 20); }
    public static Font fontH2()    { return new Font("SansSerif", Font.BOLD, 16); }
    public static Font fontBase()  { return new Font("SansSerif", Font.PLAIN, 13); }
    public static Font fontSmall() { return new Font("SansSerif", Font.PLAIN, 12); }

    public static JPanel neoPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        return p;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(fontBase());
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel heroTitle(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 24));
        return l;
    }

    public static JLabel heroSubtitle(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(255, 255, 255, 210));
        l.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return l;
    }


    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(fontSmall());
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        l.setForeground(TEXT);
        l.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));
        return l;
    }

    public static JTextField field() {
        JTextField tf = new JTextField();

        tf.setFont(fontBase());
        tf.setBackground(new Color(0xF8FAFC));
        tf.setForeground(TEXT);
        tf.setCaretColor(TEXT);

        // Solo borde (sin padding interno aquí)
        tf.setBorder(new RoundedBorder(OUTLINE, 14));

        // El padding interno lo controla el propio JTextField (no se corta con escalado)
        tf.setMargin(new Insets(8, 12, 8, 12));

        // Tamaño estable
        tf.setPreferredSize(new Dimension(280, 40));
        tf.setMinimumSize(new Dimension(180, 40));

        return tf;
    }



    // --- BOTONES (mejorados) ---
    public static JButton primaryButton(String text) {
        NeoButton b = new NeoButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(Color.WHITE);

        b.setBg(ACCENT);
        b.setBgHover(ACCENT_HOVER);
        b.setBgPressed(ACCENT_PRESSED);
        b.setBorderColor(ACCENT_PRESSED);

        b.setPadding(new Insets(12, 18, 12, 18));
        return b;
    }

    public static JButton secondaryButton(String text) {
        NeoButton b = new NeoButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(TEXT);

        b.setBg(new Color(0xF8FAFC));
        b.setBgHover(new Color(0xEEF2FF));
        b.setBgPressed(new Color(0xE0E7FF));
        b.setBorderColor(OUTLINE);

        b.setPadding(new Insets(12, 18, 12, 18));
        return b;
    }

    // Tarjeta con sombras suaves (neomórfico ligero)
    public static JPanel card(Container content) {
        JPanel card = new NeoCardPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.setBackground(SURFACE);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    static class NeoCardPanel extends JPanel {
        NeoCardPanel() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int arc = 22;
            int x = 10, y = 10, w = getWidth() - 20, h = getHeight() - 20;

            // sombra suave (abajo derecha)
            g2.setColor(new Color(0, 0, 0, 18));
            g2.fillRoundRect(x + 3, y + 3, w, h, arc, arc);

            // brillo (arriba izquierda)
            g2.setColor(new Color(255, 255, 255, 210));
            g2.fillRoundRect(x - 2, y - 2, w, h, arc, arc);

            // superficie
            g2.setColor(SURFACE);
            g2.fillRoundRect(x, y, w, h, arc, arc);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);

            // Dibujamos "hacia dentro" para que el trazo no se recorte con el antialiasing
            int inset = 1;
            int arc = Math.max(0, radius - 2);

            g2.drawRoundRect(
                    x + inset,
                    y + inset,
                    w - 1 - (inset * 2),
                    h - 1 - (inset * 2),
                    arc,
                    arc
            );

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            // Un pelín más de aire para que el borde tenga margen real
            return new Insets(8, 10, 8, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = 10;
            insets.right = 10;
            insets.top = 8;
            insets.bottom = 8;
            return insets;
        }
    }


    // Marcado de error en campos (incluye JPasswordField)
    public static void markError(JComponent comp, boolean error) {
        Color border = error ? ERROR : OUTLINE;

        comp.setBorder(new RoundedBorder(border, 14));

        if (comp instanceof JTextField tf) {
            tf.setMargin(new Insets(8, 12, 8, 12));
        }
        if (comp instanceof JPasswordField pf) {
            pf.setMargin(new Insets(8, 12, 8, 12));
        }
    }


    // ---- Botón custom con hover/pressed/disabled ----
    static class NeoButton extends JButton {
        private Color bg = new Color(0xF8FAFC);
        private Color bgHover = new Color(0xEEF2FF);
        private Color bgPressed = new Color(0xE0E7FF);
        private Color borderColor = OUTLINE;
        private Insets padding = new Insets(12, 18, 12, 18);

        private boolean hover = false;
        private boolean pressed = false;

        NeoButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; pressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e){ pressed = false; repaint(); }
            });
        }

        void setBg(Color c) { bg = c; }
        void setBgHover(Color c) { bgHover = c; }
        void setBgPressed(Color c) { bgPressed = c; }
        void setBorderColor(Color c) { borderColor = c; }
        void setPadding(Insets p) { padding = p; }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + padding.left + padding.right, d.height + padding.top + padding.bottom);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int arc = 16;
            int w = getWidth();
            int h = getHeight();

            Color fill = bg;
            if (!isEnabled()) {
                fill = new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 120);
            } else if (pressed) {
                fill = bgPressed;
            } else if (hover) {
                fill = bgHover;
            }

            // sombreado sutil para que no se vea “plano”
            g2.setColor(new Color(0, 0, 0, 16));
            g2.fillRoundRect(2, 3, w - 4, h - 5, arc, arc);

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 2, arc, arc);

            g2.setColor(new Color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(), 140));
            g2.drawRoundRect(0, 0, w - 1, h - 2, arc, arc);

            g2.dispose();
            super.paintComponent(g);
        }
    }
    public static <T> JComboBox<T> comboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setFont(fontBase());
        cb.setBackground(new Color(0xF8FAFC));
        cb.setForeground(TEXT);
        cb.setFocusable(false);

        cb.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(OUTLINE, 14),
                new EmptyBorder(8, 10, 8, 10)
        ));

        cb.setPreferredSize(new Dimension(280, 38));

        // Evita el highlight azul feo al seleccionar
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel l = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, false);

                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                l.setFont(fontBase());
                l.setBackground(isSelected ? new Color(0xEEF2FF) : Color.WHITE);
                l.setForeground(TEXT);
                return l;
            }
        });

        return cb;
    }
    public static JPasswordField passwordField() {
        JPasswordField pf = new JPasswordField();

        pf.setFont(fontBase());
        pf.setBackground(new Color(0xF8FAFC));
        pf.setForeground(TEXT);
        pf.setCaretColor(TEXT);

        pf.setBorder(new RoundedBorder(OUTLINE, 14));
        pf.setMargin(new Insets(8, 12, 8, 12));

        pf.setPreferredSize(new Dimension(280, 40));
        pf.setMinimumSize(new Dimension(180, 40));

        return pf;
    }


}
