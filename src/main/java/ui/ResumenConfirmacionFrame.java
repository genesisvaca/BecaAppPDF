package ui;

import model.SolicitudBeca;
import util.*;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;
import util.PdfBecaWriter;


public class ResumenConfirmacionFrame extends JFrame {

    private final SolicitudBeca solicitud;
    private final JFrame backFrame;
    private final JFrame inicioFrame;

    private final JProgressBar progress = new NeoProgressBar(0, 100);
    private final JLabel percent = new JLabel("100%");
    private final ProgressCalculator animator = new ProgressCalculator(progress, percent);

    private static final double UMBRAL_RENTA = 15000.0;

    public ResumenConfirmacionFrame(SolicitudBeca solicitud, JFrame backFrame, JFrame inicioFrame) {
        super("Solicitud Beca - Resumen y Confirmación");
        this.solicitud = solicitud;
        this.backFrame = backFrame;
        this.inicioFrame = inicioFrame;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);

        JPanel root = NeoUI.neoPanel();
        root.setLayout(new BorderLayout(16, 16));

        // ===== HERO (imagen + overlay) =====
        URL img = getClass().getResource("../img/estudiantes_becas-ayudas_cabecera.jpg");
        if (img == null) {
            System.out.println("⚠️ No se encontró la imagen en /img/estudiantes_becas-ayudas_cabecera.jpg");
        }

        HeroPanel hero = new HeroPanel(img, 180, 0.48f);

        JPanel heroContent = new JPanel();
        heroContent.setOpaque(false);
        heroContent.setBorder(BorderFactory.createEmptyBorder(22, 24, 16, 24));
        heroContent.setLayout(new BoxLayout(heroContent, BoxLayout.Y_AXIS));

        heroContent.add(NeoUI.heroTitle("Resumen"));
        heroContent.add(Box.createVerticalStrut(6));
        heroContent.add(NeoUI.heroSubtitle("Revisa tus datos antes de confirmar y guardar la solicitud."));

        JPanel heroTopRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        heroTopRight.setOpaque(false);

        progress.setValue(100);
        progress.setPreferredSize(new Dimension(260, 10));

        JLabel progresoLbl = new JLabel("Progreso:");
        progresoLbl.setFont(NeoUI.fontSmall());
        progresoLbl.setForeground(Color.WHITE);

        percent.setFont(NeoUI.fontSmall());
        percent.setForeground(Color.WHITE);
        percent.setText("100%");

        heroTopRight.add(progresoLbl);
        heroTopRight.add(progress);
        heroTopRight.add(percent);
        heroTopRight.add(Box.createHorizontalStrut(10));
        heroTopRight.add(buildSelloMinisterio());

        JPanel heroRow = new JPanel(new BorderLayout());
        heroRow.setOpaque(false);
        heroRow.add(heroContent, BorderLayout.WEST);
        heroRow.add(heroTopRight, BorderLayout.EAST);

        hero.add(heroRow, BorderLayout.CENTER);

        // ===== RESUMEN (secciones) =====
        JPanel summary = new JPanel();
        summary.setOpaque(false);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        buildSummary(summary);

        JScrollPane sumScroll = new JScrollPane(summary);
        sumScroll.setBorder(BorderFactory.createLineBorder(new Color(0xD6DEEA)));
        sumScroll.setOpaque(false);
        sumScroll.getViewport().setOpaque(false);
        sumScroll.getVerticalScrollBar().setUnitIncrement(16);
        sumScroll.setViewportBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        // ===== RESULTADO =====
        boolean apto = isApto();
        JLabel resultado = new JLabel(apto
                ? "Resultado: APTO (cumple umbral " + formatEuro(UMBRAL_RENTA) + ")"
                : "Resultado: NO APTO (supera umbral " + formatEuro(UMBRAL_RENTA) + ")"
        );
        resultado.setFont(new Font("SansSerif", Font.BOLD, 16));
        resultado.setForeground(apto ? new Color(0x1F7A3A) : new Color(0xB00020));
        resultado.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));

        JPanel resultWrap = new JPanel(new BorderLayout());
        resultWrap.setOpaque(false);
        resultWrap.add(resultado, BorderLayout.WEST);

        // ===== BOTONES =====
        JButton back = NeoUI.secondaryButton("Atrás");
        JButton toInicio = NeoUI.secondaryButton("Volver a Inicio");
        JButton nueva = NeoUI.secondaryButton("Nueva solicitud");
        JButton confirm = NeoUI.primaryButton("Confirmar y Guardar");
        JButton pdf = NeoUI.secondaryButton("Generar PDF");


        back.addActionListener(e -> {
            if (backFrame != null) backFrame.setVisible(true);
            setVisible(false);
        });

        toInicio.addActionListener(e -> {
            if (inicioFrame != null) {
                inicioFrame.setVisible(true);
                setVisible(false);
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se ha encontrado la ventana de inicio.",
                        "Aviso",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        nueva.addActionListener(e -> {
            int opt = JOptionPane.showConfirmDialog(this,
                    "Se reiniciará la solicitud actual. ¿Continuar?",
                    "Nueva solicitud",
                    JOptionPane.YES_NO_OPTION);

            if (opt != JOptionPane.YES_OPTION) return;

            if (inicioFrame != null) {
                inicioFrame.setVisible(true);
                setVisible(false);
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se ha encontrado la ventana de inicio.\n" +
                                "Vuelve a ejecutar la aplicación para iniciar una nueva solicitud.",
                        "Aviso",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        confirm.addActionListener(e -> saveXml());
        pdf.addActionListener(e -> generarPdf());
        getRootPane().setDefaultButton(confirm);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(back);
        actions.add(toInicio);
        actions.add(nueva);
        actions.add(confirm);
        actions.add(pdf);
        actions.add(confirm);


        JPanel centerWrap = new JPanel(new BorderLayout(0, 10));
        centerWrap.setOpaque(false);
        centerWrap.add(sumScroll, BorderLayout.CENTER);
        centerWrap.add(resultWrap, BorderLayout.SOUTH);

        root.add(hero, BorderLayout.NORTH);
        root.add(centerWrap, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(NeoUI.card(root));
        getContentPane().setBackground(NeoUI.BG);

        animator.animateTo(100);
    }

    private void buildSummary(JPanel summary) {

        summary.add(sectionCard("DATOS PERSONALES", new String[][]{
                {"Nombre", solicitud.getPersonales().getNombre()},
                {"Apellidos", solicitud.getPersonales().getApellidos()},
                {"DNI", solicitud.getPersonales().getDni()},
                {"Dirección", solicitud.getPersonales().getDireccion()},
                {"Correo", solicitud.getPersonales().getCorreo()},
                {"Teléfono", solicitud.getPersonales().getTelefono()},
                {"Fecha nacimiento",
                        solicitud.getPersonales().getFechaNacimiento() != null
                                ? solicitud.getPersonales().getFechaNacimiento().toString()
                                : "—"}
        }));

        summary.add(Box.createVerticalStrut(16));

        summary.add(sectionCard("DATOS ACADÉMICOS", new String[][]{
                {"Centro de estudios", solicitud.getAcademicos().getCentro()},
                {"Titulación", solicitud.getAcademicos().getTitulacion()},
                {"Año", solicitud.getAcademicos().getAnio()}
        }));

        summary.add(Box.createVerticalStrut(16));

        summary.add(sectionCard("DATOS FINANCIEROS", new String[][]{
                {"Renta total U.F.", safe(solicitud.getFinancieros().getRentaTotalUF()) + " €"},
                {"Nº componentes U.F.", safe(solicitud.getFinancieros().getNumComponentesUF())}
        }));
    }

    private JPanel sectionCard(String title, String[][] rows) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DEEA)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 13));
        t.setForeground(NeoUI.TEXT);
        t.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        card.add(t, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        for (String[] r : rows) {

            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0;
            JLabel label = NeoUI.muted(r[0] + ":");
            label.setPreferredSize(new Dimension(160, 20));
            grid.add(label, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            JLabel value = new JLabel(safe(r[1]));
            value.setFont(NeoUI.fontBase());
            value.setForeground(NeoUI.TEXT);
            grid.add(value, gbc);

            row++;
        }

        card.add(grid, BorderLayout.CENTER);
        return card;
    }


    private boolean isApto() {
        double renta = parseEuro(solicitud.getFinancieros().getRentaTotalUF());
        return renta <= UMBRAL_RENTA;
    }

    private void saveXml() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar solicitud en XML");
        chooser.setSelectedFile(new File("solicitud_beca.xml"));

        int opt = chooser.showSaveDialog(this);
        if (opt != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();

        try {
            XmlWriter.saveSolicitud(solicitud, file);

            JOptionPane.showMessageDialog(this,
                    "Solicitud guardada correctamente.\n\n" + file.getAbsolutePath(),
                    "XML generado",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el XML.\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "—" : s;
    }

    private double parseEuro(String s) {
        if (s == null) return 0;
        try {
            String clean = s.replace("€", "").trim().replace(".", "").replace(",", ".");
            return Double.parseDouble(clean);
        } catch (Exception e) {
            return 0;
        }
    }

    private String formatEuro(double v) {
        if (v == (long) v) return String.format("%d€", (long) v);
        return String.format("%.2f€", v);
    }
    private JComponent buildSelloMinisterio() {
        JLabel sello = new JLabel("MINISTERIO DE EDUCACIÓN");
        sello.setFont(new Font("SansSerif", Font.BOLD, 11));
        sello.setForeground(Color.WHITE);

        JPanel pill = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        pill.setOpaque(false);
        pill.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 120), 1, true),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));

        // Fondo semi-transparente para que se lea sobre la imagen
        JPanel bg = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int arc = 18;
                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        bg.setOpaque(false);
        bg.setLayout(new BorderLayout());
        pill.add(sello);
        bg.add(pill, BorderLayout.CENTER);

        return bg;
    }
    private void generarPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar justificante en PDF");
        chooser.setSelectedFile(new File("justificante_solicitud_beca.pdf"));

        int opt = chooser.showSaveDialog(this);
        if (opt != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();

        try {
            PdfBecaWriter.generarJustificante(solicitud, file);

            // Mensaje tal cual pide el enunciado del examen
            JOptionPane.showMessageDialog(this,
                    "Se ha descargado el justificante de solicitud de beca.\n\n" +
                            file.getAbsolutePath(),
                    "PDF generado",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo generar el PDF.\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


}
