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

public class DatosAcademicosFrame extends JFrame {

    private final SolicitudBeca solicitud;
    private final JFrame backFrame;

    private final JProgressBar progress = new NeoProgressBar(0, 100);
    private final JLabel percent = NeoUI.muted("55%");
    private final ProgressCalculator animator = new ProgressCalculator(progress, percent);

    private final JTextField centro = NeoUI.field();
    private final JTextField titulacion = NeoUI.field();
    private final JComboBox<String> anio = new JComboBox<>(new String[]{"", "2026", "2027", "2028","2029"});

    public DatosAcademicosFrame(SolicitudBeca solicitud, JFrame backFrame) {
        super("Solicitud Beca - Datos Académicos");
        this.solicitud = solicitud;
        this.backFrame = backFrame;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 520);
        setLocationRelativeTo(null);

        JPanel root = NeoUI.neoPanel();
        root.setLayout(new BorderLayout(16, 16));

        // Header + progreso
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Datos académicos");
        title.setFont(NeoUI.fontTitle());
        title.setForeground(NeoUI.TEXT);

        JPanel prog = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        prog.setOpaque(false);

        // Partimos de 35% (paso anterior) y al entrar mostramos 55% como referencia inicial
        progress.setValue(55);
        progress.setPreferredSize(new Dimension(220, 12));
        percent.setText(progress.getValue() + "%"); // importante: que no quede en 0%

        prog.add(NeoUI.muted("Progreso:"));
        prog.add(progress);
        prog.add(percent);

        header.add(title, BorderLayout.WEST);
        header.add(prog, BorderLayout.EAST);

        // Form compacto con GridBag (evita “campos gigantes”)
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 6, 10, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Ajustes visuales para que no se vean enormes
        Dimension compact = new Dimension(280, 38);
        centro.setPreferredSize(compact);
        titulacion.setPreferredSize(compact);

        anio.setFont(NeoUI.fontBase());
        anio.setPreferredSize(new Dimension(280, 38));

        // Fila 0
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        form.add(NeoUI.label("Centro de estudios"), gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.75;
        form.add(centro, gbc);

        // Fila 1
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        form.add(NeoUI.label("Titulación"), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.75;
        form.add(titulacion, gbc);

        // Fila 2
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.25;
        form.add(NeoUI.label("Fecha prevista de graduación"), gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.75;
        form.add(anio, gbc);

        // Para que el formulario no “estire” los campos verticalmente
        gbc.gridx = 0; gbc.gridy = 3; gbc.weighty = 1; gbc.fill = GridBagConstraints.BOTH;
        form.add(Box.createVerticalGlue(), gbc);

        // Botones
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

            new DatosFinancierosFrame(solicitud, this).setVisible(true);
            setVisible(false);
        });

        getRootPane().setDefaultButton(next);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(back);
        actions.add(next);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(NeoUI.card(root));
        getContentPane().setBackground(NeoUI.BG);

        loadFromModel();
        attachProgressListeners();
        updateProgressAnimated();
    }

    private void attachProgressListeners() {
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateProgressAnimated(); }
            public void removeUpdate(DocumentEvent e) { updateProgressAnimated(); }
            public void changedUpdate(DocumentEvent e) { updateProgressAnimated(); }
        };
        centro.getDocument().addDocumentListener(dl);
        titulacion.getDocument().addDocumentListener(dl);
        anio.addActionListener(e -> updateProgressAnimated());
    }

    private int calcProgress() {
        // Progreso total: 35% base + hasta 20% extra (llega a 55%)
        int total = 3;
        int filled = 0;

        if (Validation.notBlank(centro.getText())) filled++;
        if (Validation.notBlank(titulacion.getText())) filled++;
        if (Validation.notBlank((String) anio.getSelectedItem())) filled++;

        double ratio = (double) filled / total;
        int extra = (int) Math.round(ratio * 20.0);

        return 35 + extra;
    }

    private void updateProgressAnimated() {
        animator.animateTo(calcProgress());
    }

    private boolean validateAll() {
        boolean okCentro = Validation.notBlank(centro.getText());
        boolean okTit = Validation.notBlank(titulacion.getText());
        boolean okAnio = Validation.notBlank((String) anio.getSelectedItem());

        NeoUI.markError(centro, !okCentro);
        NeoUI.markError(titulacion, !okTit);

        if (!okAnio) {
            anio.setBorder(BorderFactory.createLineBorder(NeoUI.ERROR, 2, true));
        } else {
            anio.setBorder(UIManager.getBorder("ComboBox.border"));
        }

        boolean ok = okCentro && okTit && okAnio;
        if (!ok) {
            JOptionPane.showMessageDialog(this,
                    "Completa los campos académicos antes de continuar.",
                    "Validación",
                    JOptionPane.ERROR_MESSAGE);
        }
        return ok;
    }

    private void persistToModel() {
        var a = solicitud.getAcademicos();
        a.setCentro(centro.getText().trim());
        a.setTitulacion(titulacion.getText().trim());
        a.setAnio((String) anio.getSelectedItem());
    }

    private void loadFromModel() {
        var a = solicitud.getAcademicos();
        centro.setText(a.getCentro());
        titulacion.setText(a.getTitulacion());
        anio.setSelectedItem(a.getAnio() == null ? "" : a.getAnio());
    }
}
