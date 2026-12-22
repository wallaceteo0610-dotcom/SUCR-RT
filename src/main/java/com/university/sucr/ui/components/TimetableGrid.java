// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.ui.components;

import com.university.sucr.model.SectionInfo;
import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** A Sunday-Thursday, 8:00-18:00 weekly calendar (Friday and Saturday are holidays). Enrolled classes are solid blocks; waitlisted ones are dashed. */
public class TimetableGrid extends JComponent {
    private static final String[] DAYS = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};
    private static final int FIRST_HOUR = 8, LAST_HOUR = 18;
    private static final Color[] PALETTE = {Theme.PRIMARY, Theme.SUCCESS, Theme.VIOLET, Theme.WARNING, Theme.TEAL, new Color(0xD6457A)};

    private record Block(int day, int startMin, int endMin, String title, String line2, Color color, boolean waiting) {}

    private final List<Block> blocks = new ArrayList<>();

    public TimetableGrid() { setPreferredSize(new Dimension(700, 470)); }

    /** Renders the grid to an image (used by "Download timetable"). */
    public java.awt.image.BufferedImage toImage(int width, int height) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        Dimension old = getSize();
        setSize(width, height);
        paint(g);
        setSize(old);
        g.dispose();
        return img;
    }

    public void clear() { blocks.clear(); repaint(); }

    public void add(SectionInfo sec, boolean waiting) {
        int day = java.util.Arrays.asList(DAYS).indexOf(sec.day());
        String[] t = sec.time().split(" - ");
        if (day < 0 || t.length != 2) return;
        Color color = PALETTE[Math.abs(sec.courseCode().hashCode()) % PALETTE.length];
        blocks.add(new Block(day, minutes(t[0]), minutes(t[1]), sec.id(),
                waiting ? "WAITING" : sec.lecturer(), color, waiting));
        repaint();
    }

    private static int minutes(String hhmm) {
        String[] p = hhmm.trim().split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int left = 56, top = 34;
        int hours = LAST_HOUR - FIRST_HOUR;
        float colW = (w - left) / (float) DAYS.length;
        float rowH = (h - top - 12) / (float) hours;

        g2.setFont(Theme.bold(12));
        FontMetrics fm = g2.getFontMetrics();
        for (int d = 0; d < DAYS.length; d++) {
            g2.setColor(Theme.TEXT_MUTED);
            String name = DAYS[d];
            g2.drawString(name, left + d * colW + (colW - fm.stringWidth(name)) / 2, 21);
        }
        g2.setFont(Theme.font(11));
        fm = g2.getFontMetrics();
        for (int i = 0; i <= hours; i++) {
            int y = Math.round(top + i * rowH);
            g2.setColor(i == 0 ? Theme.BORDER : new Color(0xEEF1F6));
            g2.drawLine(left, y, w - 1, y);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(String.format("%02d:00", FIRST_HOUR + i), 8, y + 4);
        }
        for (int d = 0; d <= DAYS.length; d++) {
            int x = Math.round(left + d * colW);
            g2.setColor(new Color(0xEEF1F6));
            g2.drawLine(x, top, x, Math.round(top + hours * rowH));
        }

        for (Block b : blocks) {
            float y1 = top + (b.startMin / 60f - FIRST_HOUR) * rowH;
            float y2 = top + (b.endMin / 60f - FIRST_HOUR) * rowH;
            RoundRectangle2D.Float r = new RoundRectangle2D.Float(left + b.day * colW + 4, y1 + 2, colW - 8, y2 - y1 - 4, 12, 12);
            if (b.waiting) {
                g2.setColor(Theme.tint(b.color, 0.88f));
                g2.fill(r);
                g2.setColor(b.color);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
                g2.draw(r);
                g2.setColor(Theme.tint(b.color, 0f));
            } else {
                g2.setPaint(new GradientPaint(0, y1, b.color.brighter(), 0, y2, b.color.darker()));
                g2.fill(r);
            }
            g2.setStroke(new BasicStroke(1f));
            Color text = b.waiting ? b.color.darker() : Color.WHITE;
            g2.setColor(text);
            g2.setFont(Theme.bold(13));
            g2.drawString(b.title, r.x + 12, r.y + 22);
            g2.setFont(Theme.font(11));
            g2.drawString(b.line2, r.x + 12, r.y + 39);
            String time = String.format("%02d:%02d - %02d:%02d", b.startMin / 60, b.startMin % 60, b.endMin / 60, b.endMin % 60);
            g2.drawString(time, r.x + 12, r.y + 54);
        }
        g2.dispose();
    }
}
