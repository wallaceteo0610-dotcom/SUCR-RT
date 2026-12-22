// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.ui.components;

import javax.swing.border.AbstractBorder;
import java.awt.*;

/** A 1px rounded outline with inner padding, used on text fields. */
public class RoundedBorder extends AbstractBorder {
    private final Color color;
    private final int radius;
    private final Insets padding;

    public RoundedBorder(Color color, int radius, int vertical, int horizontal) {
        this.color = color;
        this.radius = radius;
        this.padding = new Insets(vertical, horizontal, vertical, horizontal);
    }

    @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
        g2.dispose();
    }

    @Override public Insets getBorderInsets(Component c) { return (Insets) padding.clone(); }
    @Override public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(padding.top, padding.left, padding.bottom, padding.right);
        return insets;
    }
}
