// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** A sidebar navigation entry with a number badge, hover state and an active marker. */
public class NavButton extends JToggleButton {
    private final Icons.Glyph glyph;
    private boolean hover;

    public NavButton(Icons.Glyph glyph, String text) {
        super(text);
        this.glyph = glyph;
        setFont(Theme.font(14));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setHorizontalAlignment(LEFT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(220, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
        });
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean active = isSelected();

        if (active || hover) {
            g2.setColor(active ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_HOVER);
            g2.fillRoundRect(10, 3, getWidth() - 20, getHeight() - 6, 12, 12);
        }
        if (active) {
            g2.setColor(Theme.SIDEBAR_ACCENT);
            g2.fillRoundRect(10, 12, 4, getHeight() - 24, 4, 4);
        }

        // number badge
        int bx = 26, by = (getHeight() - 24) / 2;
        g2.setColor(active ? Theme.SIDEBAR_ACCENT : new Color(255, 255, 255, 22));
        g2.fillRoundRect(bx, by, 24, 24, 8, 8);
        Icons.paint(g2, glyph, bx + 5, by + 5, 14, active ? Theme.SIDEBAR : Theme.SIDEBAR_TEXT);
        FontMetrics fm;

        g2.setFont(active ? Theme.bold(14) : Theme.font(14));
        g2.setColor(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
        fm = g2.getFontMetrics();
        g2.drawString(getText(), bx + 36, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
