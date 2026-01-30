package ui;

import model.SolicitudBeca;
import util.NeoProgressBar;
import util.NeoUI;
import util.ProgressCalculator;
import util.Validation;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class DatosFinancierosFrame extends JFrame {

    private final SolicitudBeca solicitud;
    private final JFrame backFrame;

    private final JProgressBar progress = new NeoProgressBar(0, 100);
    private final JLabel percent = NeoUI.muted("80%");
    private final ProgressCalculator animator = new ProgressCalculator(progress, percent);

    // MADRE
    private final JTextField nombreMadre = NeoUI.field();
    private final JTextField dniMadre = NeoUI.field();

    // PADRE
    private final JTextField nombrePadre = NeoUI.field();
    private final JTextField dniPadre = NeoUI.field();

    // UNIDAD FAMILIAR
    private final JTextField rentaUF = NeoUI.field();
    private final JTextField miembrosUF = NeoUI.field();

    public DatosFinancierosFrame(SolicitudBeca solicitud, JFrame backFrame) {
        super("Solicitud Beca - Datos Financieros");
        this.solicitud = solicitud;
        this.backFrame = backFrame;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);

        JPanel root = NeoUI.neoPanel();
        root.setLayout(new BorderLayout(16, 16));

        // ===== HEADER =====
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Datos financieros");
        title.setFont(NeoUI.fontTitle());
        title.setForeground(NeoUI.TEXT);

        JPanel prog = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        prog.setOpaque(false);

        progress.setValue(80);
        percent.setText("80%");

        prog.add(NeoUI.muted("Progreso:"));
        prog.add(progress);
        prog.add(percent);

        header.add(title, BorderLayout.WEST);
        header.add(prog, BorderLayout.EAST);

        // ===== FORM =====
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 6, 10, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Dimension compact = new Dimension(320, 40);
        nombreMadre.setPreferredSize(compact);
        dniMadre.setPreferredSize(compact);
        nombrePadre.setPreferredSize(compact);
        dniPadre.setPreferredSize(compact);
        rentaUF.setPreferredSize(compact);
        miembrosUF.setPreferredSize(compact);

        int row = 0;

        // ---- MADRE ----
        addSectionTitle(form, gbc, row++, "Datos de la madre");
        addRow(form, gbc, row++, "Nombre madre", nombreMadre);
        addRow(form, gbc, row++, "DNI madre", dniMadre);

        // ---- PADRE ----
        addSectionTitle(form, gbc, row++, "Datos del padre");
        addRow(form, gbc, row++, "Nombre padre", nombrePadre);
        addRow(form, gbc, row++, "DNI padre", dniPadre);

        // ---- UNIDAD FAMILIAR ----
        addSectionTitle(form, gbc, row++, "Unidad familiar");
        addRow(form, gbc, row++, "Renta total unidad familiar (€)", rentaUF);
        addRow(form, gbc, row++, "Nº componentes unidad familiar", miembrosUF);

        // ===== BOTONES =====
        JButton back = NeoUI.secondaryButton("Atrás");
        JButton next = NeoUI.primaryButton("Siguiente");

        back.addActionListener(e -> {
            persistToModel();
            backFrame.setVisible(true);
            setVisible(false);
        });

        next.addActionListener(e -> {
            persistToModel();
            if (!validateAll()) return;

            JFrame inicio = findInicioFrame();
            new ResumenConfirmacionFrame(solicitud, this, inicio).setVisible(true);
            setVisible(false);
        });

        getRootPane().setDefaultButton(next);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(back);
        actions.add(next);

        root.add(header, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setViewportBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        root.add(scroll, BorderLayout.CENTER);

        root.add(actions, BorderLayout.SOUTH);

        setContentPane(NeoUI.card(root));
        getContentPane().setBackground(NeoUI.BG);

        loadFromModel();
        attachProgressListeners();
        updateProgressAnimated();
    }

    // ===== Helpers =====

    private void addSectionTitle(JPanel form, GridBagConstraints gbc, int row, String text) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        JLabel label = NeoUI.sectionTitle(text);
        form.add(label, gbc);
        gbc.gridwidth = 1;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        form.add(NeoUI.label(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        form.add(field, gbc);
    }

    private void attachProgressListeners() {
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateProgressAnimated(); }
            public void removeUpdate(DocumentEvent e) { updateProgressAnimated(); }
            public void changedUpdate(DocumentEvent e) { updateProgressAnimated(); }
        };

        nombreMadre.getDocument().addDocumentListener(dl);
        dniMadre.getDocument().addDocumentListener(dl);
        nombrePadre.getDocument().addDocumentListener(dl);
        dniPadre.getDocument().addDocumentListener(dl);
        rentaUF.getDocument().addDocumentListener(dl);
        miembrosUF.getDocument().addDocumentListener(dl);
    }

    private int calcProgress() {
        int total = 6;
        int filled = 0;

        if (Validation.notBlank(nombreMadre.getText()) || Validation.notBlank(nombrePadre.getText())) filled++;
        if (Validation.dniOk(dniMadre.getText()) || Validation.dniOk(dniPadre.getText())) filled++;
        if (Validation.notBlank(nombrePadre.getText()) || Validation.notBlank(nombreMadre.getText())) filled++;
        if (Validation.dniOk(dniPadre.getText()) || Validation.dniOk(dniMadre.getText())) filled++;
        if (Validation.numberPositive(rentaUF.getText())) filled++;
        if (Validation.intAtLeast(miembrosUF.getText(), 1)) filled++;

        return 55 + (int) Math.round((filled / (double) total) * 25.0);
    }

    private void updateProgressAnimated() {
        animator.animateTo(calcProgress());
    }

    private boolean validateAll() {
        boolean okAdulto =
                (Validation.notBlank(nombreMadre.getText()) && Validation.dniOk(dniMadre.getText())) ||
                        (Validation.notBlank(nombrePadre.getText()) && Validation.dniOk(dniPadre.getText()));

        boolean okRenta = Validation.numberPositive(rentaUF.getText());
        boolean okMiembros = Validation.intAtLeast(miembrosUF.getText(), 1);

        if (!okAdulto || !okRenta || !okMiembros) {
            JOptionPane.showMessageDialog(this,
                    "Debes indicar al menos un progenitor con DNI válido y los datos económicos.",
                    "Validación",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void persistToModel() {
        var f = solicitud.getFinancieros();

        String nombre = !nombreMadre.getText().isBlank()
                ? nombreMadre.getText().trim()
                : nombrePadre.getText().trim();

        String dni = !dniMadre.getText().isBlank()
                ? dniMadre.getText().trim()
                : dniPadre.getText().trim();

        f.setNombreTutor(nombre);
        f.setDniTutor(dni);
        f.setRentaTotalUF(rentaUF.getText().trim());
        f.setNumComponentesUF(miembrosUF.getText().trim());
    }

    private void loadFromModel() {
        // opcional: no recargamos padre/madre separados
    }

    private JFrame findInicioFrame() {
        for (Frame fr : Frame.getFrames()) {
            if (fr instanceof JFrame jf && "Portal de Becas - Estado".equals(jf.getTitle())) {
                return jf;
            }
        }
        return null;
    }
}
