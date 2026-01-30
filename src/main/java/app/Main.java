package app;

import model.SolicitudBeca;
import ui.InicioFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}

            SolicitudBeca solicitud = new SolicitudBeca();
            InicioFrame inicio = new InicioFrame(solicitud);
            inicio.setVisible(true);
        });
    }
}
