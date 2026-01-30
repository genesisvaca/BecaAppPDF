package ui;

import model.SolicitudBeca;
import util.BackgroundImagePanel;
import util.NeoUI;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class InicioFrame extends JFrame {

    private final SolicitudBeca solicitud;

    public InicioFrame(SolicitudBeca solicitud) {
        super("Portal de Becas - Estado");
        this.solicitud = solicitud;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 680);
        setLocationRelativeTo(null);

        // Root exterior
        JPanel root = NeoUI.neoPanel();
        root.setLayout(new BorderLayout(0, 10));

        URL bgUrl = getClass().getResource("../img/estudiantes_becas-ayudas_cabecera.jpg");

        if (bgUrl == null) {
            System.out.println("⚠️ No se encontró la imagen en /img/estudiantes_becas-ayudas_cabecera.jpg");
        }


        // Fondo con overlay
        BackgroundImagePanel bg = new BackgroundImagePanel(bgUrl, 0.55f);
        bg.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        bg.setLayout(new BorderLayout(16, 16));

        // Contenido de inicio
        JPanel content = NeoUI.neoPanel();
        content.setOpaque(false);
        content.setLayout(new BorderLayout(16, 16));

        // ===== Header texto =====
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel h1 = new JLabel("Portal de Becas - Estado (España)");
        h1.setFont(new Font("SansSerif", Font.BOLD, 26));
        h1.setForeground(Color.WHITE);

        JLabel h2 = new JLabel("Tramitación online para la beca de apoyo económico en DAM");
        h2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        h2.setForeground(new Color(255, 255, 255, 210));

        header.add(h1);
        header.add(Box.createVerticalStrut(6));
        header.add(h2);

        content.add(header, BorderLayout.NORTH);

        // ===== Cards =====
        JPanel cards = new JPanel(new GridLayout(1, 2, 18, 0));
        cards.setOpaque(false);

        cards.add(NeoUI.card(buildCardBecaContent()));
        cards.add(NeoUI.card(buildCardQuienContent()));

        content.add(cards, BorderLayout.CENTER);

        // ===== Acciones (texto encima del botón, abajo a la derecha) =====
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));

        JLabel note = new JLabel("Para continuar, se solicitará acceso mediante Cl@ve PIN.");
        note.setFont(new Font("SansSerif", Font.PLAIN, 12));
        note.setForeground(new Color(255, 255, 255, 220));
        note.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JButton tramitar = NeoUI.primaryButton("TRAMITAR SOLICITUD");
        tramitar.setFont(new Font("SansSerif", Font.BOLD, 14));
        tramitar.setAlignmentX(Component.RIGHT_ALIGNMENT);
        tramitar.addActionListener(e -> {
            LoginClavePinDialog dlg = new LoginClavePinDialog(this);
            dlg.setVisible(true);

            if (dlg.isOk()) {
                new DatosPersonalesFrame(solicitud, this).setVisible(true);
                setVisible(false);
            }
        });

        actions.add(note);
        actions.add(Box.createVerticalStrut(8));
        actions.add(tramitar);

        JPanel actionsWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionsWrap.setOpaque(false);
        actionsWrap.add(actions);

        content.add(actionsWrap, BorderLayout.SOUTH);

        // Montaje final del fondo
        bg.add(content, BorderLayout.CENTER);
        root.add(bg, BorderLayout.CENTER);

        // ===== Footer institucional (como antes, fuera de la imagen) =====
        JLabel legal = new JLabel("© Administración del Estado · Portal de Becas · Versión educativa (Beta)");
        legal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        legal.setForeground(NeoUI.MUTED);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        footer.setOpaque(false);
        footer.add(legal);

        root.add(footer, BorderLayout.SOUTH);

        setContentPane(NeoUI.card(root));
        getContentPane().setBackground(NeoUI.BG);
    }

    private JPanel buildCardBecaContent() {
        JPanel card = NeoUI.neoPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel t = new JLabel("¿En qué consiste la beca?");
        t.setFont(new Font("SansSerif", Font.BOLD, 16));
        t.setForeground(NeoUI.TEXT);

        JLabel p = new JLabel("<html>Ayuda económica destinada a estudiantes de FP de Grado Superior (DAM) " +
                "para facilitar la continuidad de los estudios.</html>");
        p.setFont(new Font("SansSerif", Font.PLAIN, 13));
        p.setForeground(NeoUI.TEXT);

        JLabel subt = new JLabel("Requisitos principales");
        subt.setFont(new Font("SansSerif", Font.BOLD, 14));
        subt.setForeground(NeoUI.TEXT);

        JLabel bullets = new JLabel("<html>• Estar matriculado/a en DAM.<br>" +
                "• Cumplir el umbral económico establecido.<br>" +
                "• Indicar unidad familiar y renta total anual.</html>");
        bullets.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bullets.setForeground(NeoUI.TEXT);

        card.add(t);
        card.add(Box.createVerticalStrut(10));
        card.add(p);
        card.add(Box.createVerticalStrut(14));
        card.add(subt);
        card.add(Box.createVerticalStrut(8));
        card.add(bullets);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private JPanel buildCardQuienContent() {
        JPanel card = NeoUI.neoPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel t = new JLabel("¿Quién puede presentarse?");
        t.setFont(new Font("SansSerif", Font.BOLD, 16));
        t.setForeground(NeoUI.TEXT);

        JLabel bullets = new JLabel("<html>• Estudiantes de FP Grado Superior (DAM) en España.<br><br>" +
                "• Solicitantes con documentación válida (DNI/NIE).<br><br>" +
                "• Acceso mediante Cl@ve PIN para iniciar el trámite.</html>");
        bullets.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bullets.setForeground(NeoUI.TEXT);

        card.add(t);
        card.add(Box.createVerticalStrut(10));
        card.add(bullets);
        card.add(Box.createVerticalGlue());

        return card;
    }
}
