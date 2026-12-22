// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** A slim rounded bar showing how full something is (0.0 - 1.0). */
public class ProgressBar extends JComponent {
    private double fraction;
    private Color color = Theme.PRIMARY;

    public ProgressBar() { setPreferredSize(new Dimension(100, 8)); }

    public void set(double fraction, Color color) {
        this.fraction = Math.max(0, Math.min(1, fraction));
        this.color = color;
        repaint();
    }

    @Override public Dimension getMinimumSize() { return new Dimension(40, 8); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int h = 8, y = (getHeight() - h) / 2, w = getWidth();
        g2.setColor(new Color(0xE9EDF4));
        g2.fillRoundRect(0, y, w, h, h, h);
        int filled = (int) Math.round(w * fraction);
        if (filled > 0) {
            g2.setColor(color);
            g2.fillRoundRect(0, y, Math.max(filled, h), h, h, h);
        }
        g2.dispose();
    }
}
