package util;

import javax.swing.*;

public class ProgressCalculator {

    private final JProgressBar bar;
    private final JLabel label;
    private Timer timer;

    public ProgressCalculator(JProgressBar bar, JLabel label) {
        this.bar = bar;
        this.label = label;
    }

    public void animateTo(int target) {
        final int clampedTarget = Math.max(0, Math.min(100, target));

        if (timer != null && timer.isRunning()) timer.stop();

        final int start = bar.getValue();
        final int step = (clampedTarget >= start) ? 1 : -1;

        // Aseguramos que el texto esté bien incluso antes de animar
        label.setText(start + "%");

        timer = new Timer(10, e -> {
            int v = bar.getValue();

            if (v == clampedTarget) {
                ((Timer) e.getSource()).stop();
                label.setText(clampedTarget + "%");
                return;
            }

            int next = v + step;
            bar.setValue(next);
            label.setText(next + "%");
        });

        timer.start();
    }
}
