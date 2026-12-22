// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.auth;

import com.university.sucr.model.Role;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.Icons;
import com.university.sucr.ui.components.Mascot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;
import java.util.function.Consumer;

/** The first screen: animated backdrop, mascot, a rotating joke and the two big "who are you?" cards. */
public class WelcomePanel extends JPanel {
    private static final String[] TAGLINES = {
            "Grab your seats before your friends do.",
            "Sunday to Thursday we study. Friday and Saturday we recover.",
            "Clash-free timetables, or your money back. (It's free.)",
            "Seven worker threads, zero excuses.",
            "Add. Drop. Repeat. Gently.",
            "Your future self thanks you for avoiding the 8am class."};

    private final Consumer<Role> onChoose;
    private final long start = System.nanoTime();
    private final Random rnd = new Random(7);
    private final float[][] bubbles = new float[26][5];   // x, y, r, speed, phase
    private final float[][] stars = new float[40][3];
    private Role hovered;
    private float studentLift, staffLift;
    private Rectangle studentRect = new Rectangle(), staffRect = new Rectangle();

    public WelcomePanel(Consumer<Role> onChoose) {
        this.onChoose = onChoose;
        setCursor(Cursor.getDefaultCursor());
        for (float[] b : bubbles) { b[0] = rnd.nextFloat(); b[1] = rnd.nextFloat(); b[2] = 8 + rnd.nextFloat() * 30; b[3] = 0.01f + rnd.nextFloat() * 0.03f; b[4] = rnd.nextFloat() * 6; }
        for (float[] s : stars) { s[0] = rnd.nextFloat(); s[1] = rnd.nextFloat() * 0.6f; s[2] = rnd.nextFloat() * 6; }
        addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                hovered = studentRect.contains(e.getPoint()) ? Role.STUDENT : staffRect.contains(e.getPoint()) ? Role.STAFF : null;
                setCursor(hovered == null ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (studentRect.contains(e.getPoint())) onChoose.accept(Role.STUDENT);
                else if (staffRect.contains(e.getPoint())) onChoose.accept(Role.STAFF);
            }
            @Override public void mouseExited(MouseEvent e) { hovered = null; }
        });
        new Timer(30, e -> {
            studentLift += ((hovered == Role.STUDENT ? 1f : 0f) - studentLift) * 0.25f;
            staffLift += ((hovered == Role.STAFF ? 1f : 0f) - staffLift) * 0.25f;
            repaint();
        }).start();
    }

    private double time() { return (System.nanoTime() - start) / 1e9; }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        double t = time();

        // animated gradient: the colour stops drift slowly
        float drift = (float) (Math.sin(t * 0.3) * 0.5 + 0.5);
        g2.setPaint(new GradientPaint(0, 0, mix(new Color(0x2A0F6B), new Color(0x4A1FA8), drift),
                w, h, mix(new Color(0xFF4F9A), new Color(0xFF8A4C), drift)));
        g2.fillRect(0, 0, w, h);
        g2.setPaint(new GradientPaint(0, h * 0.45f, new Color(20, 8, 60, 0), 0, h, new Color(20, 8, 60, 170)));
        g2.fillRect(0, 0, w, h);

        for (float[] s : stars) {
            float tw = (float) (Math.sin(t * 2 + s[2]) * 0.5 + 0.5);
            g2.setColor(new Color(255, 255, 255, 60 + (int) (150 * tw)));
            int r = 2 + (int) (2 * tw);
            g2.fillOval((int) (s[0] * w), (int) (s[1] * h), r, r);
        }
        for (float[] b : bubbles) {
            float y = ((b[1] - (float) t * b[3]) % 1f + 1f) % 1f;
            float x = b[0] + (float) Math.sin(t * 0.7 + b[4]) * 0.02f;
            g2.setColor(new Color(255, 255, 255, 26));
            g2.fill(new Ellipse2D.Float(x * w - b[2], y * h - b[2], b[2] * 2, b[2] * 2));
            g2.setColor(new Color(255, 255, 255, 50));
            g2.draw(new Ellipse2D.Float(x * w - b[2], y * h - b[2], b[2] * 2, b[2] * 2));
        }

        // title
        g2.setFont(Theme.bold(Math.min(68, w / 14f)));
        FontMetrics fm = g2.getFontMetrics();
        String title = "SUCR-RT";
        int ty = Math.max(90, h / 9) + 20;
        int tx = (w - fm.stringWidth(title)) / 2;
        g2.setColor(new Color(0, 0, 0, 70));
        g2.drawString(title, tx + 3, ty + 4);
        g2.setPaint(new GradientPaint(tx, ty - 50, Color.WHITE, tx, ty, new Color(0xFFE08A)));
        g2.drawString(title, tx, ty);

        g2.setFont(Theme.bold(16));
        fm = g2.getFontMetrics();
        String sub = "Smart University Course Registration & Real-Time Timetable Recovery";
        g2.setColor(new Color(255, 255, 255, 220));
        g2.drawString(sub, (w - fm.stringWidth(sub)) / 2, ty + 32);

        // rotating tagline with fade
        double cycle = 3.6;
        int idx = (int) (t / cycle) % TAGLINES.length;
        double ph = (t % cycle) / cycle;
        float alpha = (float) Math.min(1, Math.min(ph * 8, (1 - ph) * 8));
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, alpha)));
        g2.setFont(Theme.font(17));
        fm = g2.getFontMetrics();
        g2.setColor(new Color(0xFFE08A));
        g2.drawString(TAGLINES[idx], (w - fm.stringWidth(TAGLINES[idx])) / 2, ty + 66 - (int) ((1 - alpha) * 6));
        g2.setComposite(AlphaComposite.SrcOver);

        // choice cards
        int cardW = Math.min(360, (w - 140) / 2), cardH = 300;
        int gap = 96;
        int cx = w / 2;
        int cardsTop = ty + 110 + Math.max(0, (h - 760) / 3);
        studentRect = new Rectangle(cx - gap / 2 - cardW, cardsTop, cardW, cardH);
        staffRect = new Rectangle(cx + gap / 2, cardsTop, cardW, cardH);
        card(g2, studentRect, studentLift, t, Role.STUDENT);
        card(g2, staffRect, staffLift, t, Role.STAFF);

        // mascot between cards
        Mascot.paint(g2, cx, cardsTop + cardH / 2.0 + 14, 104, t, new Color(0xFFB703), true);
        g2.setFont(Theme.bold(12));
        fm = g2.getFontMetrics();
        String who = "Who are you?";
        g2.setColor(new Color(255, 255, 255, 230));
        g2.drawString(who, cx - fm.stringWidth(who) / 2, cardsTop + cardH / 2 - 70);

        // week ribbon
        int ry = Math.min(h - 70, cardsTop + cardH + 34);
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        int chip = 78, cgap = 10, total = days.length * chip + (days.length - 1) * cgap;
        int rx = (w - total) / 2;
        for (int i = 0; i < days.length; i++) {
            boolean school = i < 5;
            int x = rx + i * (chip + cgap);
            g2.setColor(school ? new Color(255, 255, 255, 235) : new Color(255, 255, 255, 70));
            g2.fill(new RoundRectangle2D.Float(x, ry, chip, 44, 16, 16));
            g2.setFont(Theme.bold(14));
            fm = g2.getFontMetrics();
            g2.setColor(school ? new Color(0x4A1FA8) : Color.WHITE);
            g2.drawString(days[i], x + (chip - fm.stringWidth(days[i])) / 2, ry + 19);
            g2.setFont(Theme.font(10));
            fm = g2.getFontMetrics();
            String tag = school ? "class" : "holiday";
            g2.drawString(tag, x + (chip - fm.stringWidth(tag)) / 2, ry + 35);
        }
        g2.dispose();
    }

    private void card(Graphics2D g2, Rectangle r, float lift, double t, Role role) {
        boolean student = role == Role.STUDENT;
        Color a = student ? new Color(0xFFD23F) : new Color(0x22D3EE);
        Color b = student ? new Color(0xFF6B9D) : new Color(0x3B82F6);
        int y = r.y - Math.round(lift * 12);
        g2.setColor(new Color(0, 0, 0, 40 + (int) (lift * 30)));
        g2.fill(new RoundRectangle2D.Float(r.x + 4, y + 12, r.width, r.height, 30, 30));
        if (lift > 0.05f) {
            g2.setColor(new Color(a.getRed(), a.getGreen(), a.getBlue(), (int) (90 * lift)));
            g2.setStroke(new BasicStroke(8));
            g2.draw(new RoundRectangle2D.Float(r.x - 2, y - 2, r.width + 4, r.height + 4, 34, 34));
            g2.setStroke(new BasicStroke(1));
        }
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(r.x, y, r.width, r.height, 30, 30);
        g2.setPaint(new GradientPaint(r.x, y, Color.WHITE, r.x, y + r.height, new Color(0xF3EEFF)));
        g2.fill(shape);
        Shape old = g2.getClip();
        g2.clip(shape);
        g2.setPaint(new GradientPaint(r.x, y, a, r.x + r.width, y, b));
        g2.fillRect(r.x, y, r.width, 96);
        g2.setClip(old);

        // icon disc
        int dx = r.x + r.width / 2, dy = y + 96;
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Float(dx - 44, dy - 44, 88, 88));
        g2.setPaint(new GradientPaint(dx - 36, dy - 36, a, dx + 36, dy + 36, b));
        g2.fill(new Ellipse2D.Float(dx - 36, dy - 36, 72, 72));
        if (student) {
            // graduation cap
            Path2D p = new Path2D.Float();
            p.moveTo(dx - 26, dy - 4); p.lineTo(dx, dy - 18); p.lineTo(dx + 26, dy - 4); p.lineTo(dx, dy + 10); p.closePath();
            g2.setColor(Color.WHITE); g2.fill(p);
            g2.fill(new RoundRectangle2D.Float(dx - 14, dy + 4, 28, 16, 8, 8));
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(dx + 24, dy - 4, dx + 24, dy + 14);
            g2.setStroke(new BasicStroke(1));
        } else {
            Icons.paint(g2, Icons.Glyph.CALENDAR, dx - 20, dy - 22, 40, Color.WHITE);
            Icons.paint(g2, Icons.Glyph.CHECK, dx - 7, dy - 6, 14, Color.WHITE);
        }

        String title = student ? "I'm a Student" : "I'm Staff";
        String l1 = student ? "Add & drop courses, dodge clashes," : "Publish courses, find any student,";
        String l2 = student ? "get a shiny Sunday–Thursday timetable." : "fix timetables, keep the system safe.";
        g2.setFont(Theme.bold(26));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(0x2A0F6B));
        g2.drawString(title, dx - fm.stringWidth(title) / 2, y + 182);
        g2.setFont(Theme.font(13));
        fm = g2.getFontMetrics();
        g2.setColor(new Color(0x5B5675));
        g2.drawString(l1, dx - fm.stringWidth(l1) / 2, y + 208);
        g2.drawString(l2, dx - fm.stringWidth(l2) / 2, y + 226);

        // CTA pill
        int pw = 170, ph = 38, px = dx - pw / 2, py = y + 248;
        g2.setPaint(new GradientPaint(px, py, a, px + pw, py, b));
        g2.fill(new RoundRectangle2D.Float(px, py, pw, ph, ph, ph));
        g2.setFont(Theme.bold(14));
        fm = g2.getFontMetrics();
        String cta = student ? "Enter with matric no." : "Enter with staff ID";
        g2.setColor(student ? new Color(0x3A1670) : Color.WHITE);
        g2.drawString(cta, dx - fm.stringWidth(cta) / 2, py + 24);
    }

    private static Color mix(Color a, Color b, float t) {
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }
}
