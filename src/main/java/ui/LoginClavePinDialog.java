package ui;

import util.NeoUI;
import util.Validation;

import javax.swing.*;
import java.awt.*;

public class LoginClavePinDialog extends JDialog {

    private boolean authenticated = false;

    private final JTextField dniField = NeoUI.field();
    private final JPasswordField pinField = NeoUI.passwordField();

    public LoginClavePinDialog(JFrame owner) {
        super(owner, "Acceso Cl@ve PIN", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = NeoUI.neoPanel();
        root.setLayout(new BorderLayout(12, 12));

        JLabel title = new JLabel("Acceso mediante Cl@ve PIN");
        title.setFont(NeoUI.fontH2());
        title.setForeground(NeoUI.TEXT);

        JLabel subtitle = NeoUI.muted("Introduce tu DNI/NIE y un PIN de 6 dígitos (simulado).");

        // --- Formulario ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // DNI
        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(NeoUI.muted("DNI/NIE"), gbc);

        dniField.setColumns(24);
        gbc.gridy = 1;
        form.add(dniField, gbc);

        // PIN
        gbc.gridy = 2;
        form.add(NeoUI.muted("PIN (6 dígitos)"), gbc);

        pinField.setColumns(24);
        gbc.gridy = 3;
        form.add(pinField, gbc);

        // Botones
        JButton cancel = NeoUI.secondaryButton("Cancelar");
        JButton ok = NeoUI.primaryButton("Acceder");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(ok);

        cancel.addActionListener(e -> {
            authenticated = false;
            dispose();
        });

        ok.addActionListener(e -> attemptLogin());

        // ENTER = Acceder
        getRootPane().setDefaultButton(ok);

        JPanel top = new JPanel(new GridLayout(0, 1, 6, 6));
        top.setOpaque(false);
        top.add(title);
        top.add(subtitle);

        root.add(top, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(NeoUI.card(root));
        getContentPane().setBackground(NeoUI.BG);

        setSize(520, 440);
        setLocationRelativeTo(owner);

        // Foco directo al DNI
        SwingUtilities.invokeLater(() -> dniField.requestFocusInWindow());
    }

    private void attemptLogin() {
        String dni = dniField.getText();
        String pin = new String(pinField.getPassword());

        boolean okDni = Validation.dniOk(dni);
        boolean okPin = Validation.pinOk(pin);

        NeoUI.markError(dniField, !okDni);
        NeoUI.markError(pinField, !okPin);

        if (!okDni || !okPin) {
            JOptionPane.showMessageDialog(this,
                    "Revisa los datos: el DNI debe tener formato válido y el PIN 6 dígitos.",
                    "Error de acceso",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        authenticated = true;
        dispose();
    }


    public boolean isOk() {
        return authenticated;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }
}
