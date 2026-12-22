// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** A big gradient shortcut card: icon, title and one-line hint. Lifts and brightens on hover. */
public class ActionTile extends JComponent {
    private final String title, subtitle;
    private final Icons.Glyph glyph;
    private final Color from, to;
    private float hoverAmount;
    private boolean hover;
    private final Timer animator;

    public ActionTile(String title, String subtitle, Icons.Glyph glyph, Color from, Color to, Runnable onClick) {
        this.title = title;
        this.subtitle = subtitle;
        this.glyph = glyph;
        this.from = from;
        this.to = to;
        setPreferredSize(new Dimension(200, 72));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        animator = new Timer(16, e -> {
            float target = hover ? 1f : 0f;
            hoverAmount += (target - hoverAmount) * 0.25f;
            if (Math.abs(target - hoverAmount) < 0.02f) { hoverAmount = target; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; animator.start(); }
            @Override public void mouseExited(MouseEvent e)  { hover = false; animator.start(); }
            @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
        });
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int lift = Math.round(hoverAmount * 3);
        int w = getWidth() - 1, h = getHeight() - 5;

        g2.setColor(new Color(to.getRed(), to.getGreen(), to.getBlue(), Math.round(30 + 40 * hoverAmount)));
        g2.fill(new RoundRectangle2D.Float(4, 8 - lift, w - 8, h, 16, 16));

        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0, 3 - lift, w, h, 16, 16);
        g2.setPaint(new GradientPaint(0, 0, AppButton.mix(from, Color.WHITE, hoverAmount * 0.12f), w, h, to));
        g2.fill(shape);

        int cy = 3 - lift + h / 2;
        g2.setColor(new Color(255, 255, 255, 45));
        g2.fillOval(16, cy - 20, 40, 40);
        Icons.paint(g2, glyph, 25, cy - 11, 22, Color.WHITE);

        g2.setColor(Color.WHITE);
        g2.setFont(Theme.bold(14));
        g2.drawString(title, 68, cy - 2);
        g2.setColor(new Color(255, 255, 255, 205));
        g2.setFont(Theme.font(11));
        g2.drawString(subtitle, 68, cy + 15);

        // arrow slides right on hover
        int ax = w - 26 + Math.round(hoverAmount * 4);
        g2.setColor(new Color(255, 255, 255, 190));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(ax, cy - 5, ax + 5, cy);
        g2.drawLine(ax + 5, cy, ax, cy + 5);
        g2.dispose();
    }
}
