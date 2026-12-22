// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.components;

import com.university.sucr.model.SectionStatus;
import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** A small rounded pill, e.g. "Open" in green or "Cancelled" in red. */
public class Badge extends JComponent {
    private String text = "";
    private Color color = Theme.TEXT_MUTED;

    public Badge() { setFont(Theme.bold(11)); }

    public Badge(String text, Color color) {
        this();
        set(text, color);
    }

    public void set(String text, Color color) {
        this.text = text;
        this.color = color;
        revalidate();
        repaint();
    }

    public void set(SectionStatus status) { set(status.label(), Theme.statusColor(status)); }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(pillWidth(text, getFont(), fm), 24);
    }

    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override protected void paintComponent(Graphics g) {
        paintPill((Graphics2D) g, text, color, getFont(), 0, 0, getWidth(), getHeight());
    }

    /** Shared with the table renderer so tables and cards show identical pills. */
    static void paintPill(Graphics2D g, String text, Color color, Font font, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Theme.tint(color, 0.86f));
        g2.fillRoundRect(x, y, w - 1, h - 1, h, h);
        g2.setColor(color);
        g2.fillOval(x + 9, y + h / 2 - 3, 6, 6);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x + 20, y + (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    static int pillWidth(String text, Font font, FontMetrics fm) { return fm.stringWidth(text) + 30; }
}
