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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DatosPersonalesFrame extends JFrame {

    private final SolicitudBeca solicitud;
    private final JFrame backFrame;

    private final JProgressBar progress = new NeoProgressBar(0, 100);
    private final JLabel percent = NeoUI.muted("0%");
    private final ProgressCalculator animator = new ProgressCalculator(progress, percent);

    private final JTextField nombre = NeoUI.field();
    private final JTextField apellidos = NeoUI.field();
    private final JTextField dni = NeoUI.field();
    private final JTextField direccion = NeoUI.field();
    private final JTextField correo = NeoUI.field();
    private final JTextField telefono = NeoUI.field();
    private final JTextField fecha = NeoUI.field(); // dd/MM/yyyy

    public DatosPersonalesFrame(SolicitudBeca solicitud, JFrame backFrame) {
        super("Solicitud Beca - Datos Personales");
        this.solicitud = solicitud;
        this.backFrame = backFrame;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        JPanel root = NeoUI.neoPanel();
        root.setLayout(new BorderLayout(16, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Datos personales");
        title.setFont(NeoUI.fontTitle());
        title.setForeground(NeoUI.TEXT);

        JPanel prog = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        prog.setOpaque(false);
        progress.setPreferredSize(new Dimension(260, 10));

        prog.add(NeoUI.muted("Progreso:"));
        prog.add(progress);
        prog.add(percent);

        header.add(title, BorderLayout.WEST);
        header.add(prog, BorderLayout.EAST);

        // --- FORM (GridBag bien controlado, sin "glue" que tape filas) ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 6, 10, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Aseguramos que todos los campos tengan altura estable
        Dimension compact = new Dimension(360, 40);
        nombre.setPreferredSize(compact);
        apellidos.setPreferredSize(compact);
        dni.setPreferredSize(compact);
        direccion.setPreferredSize(compact);
        correo.setPreferredSize(compact);
        telefono.setPreferredSize(compact);
        fecha.setPreferredSize(compact);

        addRow(form, gbc, 0, "Nombre", nombre);
        addRow(form, gbc, 1, "Apellidos", apellidos);
        addRow(form, gbc, 2, "DNI", dni);
        addRow(form, gbc, 3, "Dirección", direccion);
        addRow(form, gbc, 4, "Correo electrónico", correo);
        addRow(form, gbc, 5, "Teléfono", telefono);
        addRow(form, gbc, 6, "Fecha nacimiento (dd/MM/yyyy)", fecha);

        // Fila final “relleno” (no tapa nada)
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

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

            new DatosAcademicosFrame(solicitud, this).setVisible(true);
            setVisible(false);
        });

        getRootPane().setDefaultButton(next);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(back);
        actions.add(next);

        root.add(header, BorderLayout.NORTH);
        root.add(actions, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setViewportBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));


        root.add(scroll, BorderLayout.CENTER);


        setContentPane(NeoUI.card(root));
        getContentPane().setBackground(NeoUI.BG);

        loadFromModel();

        int initial = calcProgress();
        progress.setValue(initial);
        percent.setText(initial + "%");

        attachProgressListeners();
        updateProgressAnimated();
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.32;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(NeoUI.label(label), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 0.68;
        form.add(field, gbc);
    }

    private void attachProgressListeners() {
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateProgressAnimated(); }
            public void removeUpdate(DocumentEvent e) { updateProgressAnimated(); }
            public void changedUpdate(DocumentEvent e) { updateProgressAnimated(); }
        };

        nombre.getDocument().addDocumentListener(dl);
        apellidos.getDocument().addDocumentListener(dl);
        dni.getDocument().addDocumentListener(dl);
        direccion.getDocument().addDocumentListener(dl);
        correo.getDocument().addDocumentListener(dl);
        telefono.getDocument().addDocumentListener(dl);
        fecha.getDocument().addDocumentListener(dl);
    }

    private int calcProgress() {
        int total = 7;
        int filled = 0;

        if (Validation.notBlank(nombre.getText())) filled++;
        if (Validation.notBlank(apellidos.getText())) filled++;
        if (Validation.dniOk(dni.getText())) filled++;
        if (Validation.notBlank(direccion.getText())) filled++;
        if (Validation.emailOk(correo.getText())) filled++;
        if (Validation.telOk(telefono.getText())) filled++;
        if (dateOk(fecha.getText())) filled++;

        double ratio = (double) filled / total;
        return (int) Math.round(ratio * 35.0);
    }

    private void updateProgressAnimated() {
        animator.animateTo(calcProgress());
    }

    private boolean dateOk(String v) {
        try {
            LocalDate.parse(v.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean validateAll() {
        boolean okNombre = Validation.notBlank(nombre.getText());
        boolean okAp = Validation.notBlank(apellidos.getText());
        boolean okDni = Validation.dniOk(dni.getText());
        boolean okDir = Validation.notBlank(direccion.getText());
        boolean okEmail = Validation.emailOk(correo.getText());
        boolean okTel = Validation.telOk(telefono.getText());
        boolean okFecha = dateOk(fecha.getText());

        NeoUI.markError(nombre, !okNombre);
        NeoUI.markError(apellidos, !okAp);
        NeoUI.markError(dni, !okDni);
        NeoUI.markError(direccion, !okDir);
        NeoUI.markError(correo, !okEmail);
        NeoUI.markError(telefono, !okTel);
        NeoUI.markError(fecha, !okFecha);

        boolean ok = okNombre && okAp && okDni && okDir && okEmail && okTel && okFecha;

        if (!ok) {
            JOptionPane.showMessageDialog(this,
                    "Revisa los campos marcados en rojo.",
                    "Validación",
                    JOptionPane.ERROR_MESSAGE);
        }
        return ok;
    }

    private void persistToModel() {
        var p = solicitud.getPersonales();
        p.setNombre(nombre.getText().trim());
        p.setApellidos(apellidos.getText().trim());
        p.setDni(dni.getText().trim());
        p.setDireccion(direccion.getText().trim());
        p.setCorreo(correo.getText().trim());
        p.setTelefono(telefono.getText().trim());

        try {
            p.setFechaNacimiento(LocalDate.parse(fecha.getText().trim(),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        } catch (Exception e) {
            p.setFechaNacimiento(null);
        }
    }

    private void loadFromModel() {
        var p = solicitud.getPersonales();
        nombre.setText(p.getNombre());
        apellidos.setText(p.getApellidos());
        dni.setText(p.getDni());
        direccion.setText(p.getDireccion());
        correo.setText(p.getCorreo());
        telefono.setText(p.getTelefono());

        if (p.getFechaNacimiento() != null) {
            fecha.setText(p.getFechaNacimiento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }
}
