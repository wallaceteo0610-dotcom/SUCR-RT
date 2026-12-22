// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** A white rounded panel with a hairline border and soft shadow. The basic building block of every page. */
public class Card extends JPanel {
    private Color accent;

    public Card() { this(new BorderLayout()); }

    public Card(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(18, 20, 20, 20));
    }

    /** Draws a coloured strip along the top edge. */
    public Card accent(Color color) {
        this.accent = color;
        repaint();
        return this;
    }

    public Card padding(int top, int left, int bottom, int right) {
        setBorder(new EmptyBorder(top, left, bottom, right));
        return this;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 2, h = getHeight() - 3;
        int r = Theme.RADIUS;

        // soft shadow
        g2.setColor(new Color(16, 32, 64, 10));
        g2.fill(new RoundRectangle2D.Float(1, 2, w, h, r, r));
        g2.setColor(new Color(16, 32, 64, 8));
        g2.fill(new RoundRectangle2D.Float(0, 3, w + 2, h, r + 2, r + 2));

        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(1, 0.5f, w - 1, h, r, r);
        g2.setColor(Theme.SURFACE);
        g2.fill(shape);

        if (accent != null) {
            Shape oldClip = g2.getClip();
            g2.clip(shape);
            g2.setColor(accent);
            g2.fillRect(0, 0, getWidth(), 4);
            g2.setClip(oldClip);
        }
        g2.setColor(Theme.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(shape);
        g2.dispose();
        super.paintComponent(g);
    }
}
