package util;

import javax.swing.*;
import java.awt.*;

public class Animations {

    // Fade-in suave (si el SO no lo soporta, simplemente no hace nada)
    public static void fadeIn(Window w, int ms) {
        try {
            w.setOpacity(0f);
        } catch (Exception e) {
            return;
        }

        int steps = 20;
        int delay = Math.max(5, ms / steps);

        Timer t = new Timer(delay, null);
        t.addActionListener(e -> {
            float o = w.getOpacity();
            float next = Math.min(1f, o + (1f / steps));
            w.setOpacity(next);
            if (next >= 1f) t.stop();
        });
        t.start();
    }
}
