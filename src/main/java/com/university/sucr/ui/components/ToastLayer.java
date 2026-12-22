// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.components;

import com.university.sucr.core.Notice;
import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Slide-in notifications in the top-right corner. Installed as the frame's glass pane; it lets every
 * mouse click through except those that land on a toast (a click dismisses it).
 */
public class ToastLayer extends JComponent {
    private static final int W = 360, GAP = 10, MARGIN = 18;

    private static final class Toast {
        final Notice notice; final long born = System.currentTimeMillis(); final long life; boolean dead;
        final java.util.List<String> lines = new ArrayList<>();
        Toast(Notice n) { notice = n; life = n.kind() == Notice.Kind.CLASH ? 9000 : 5500; }
    }

    private final List<Toast> toasts = new ArrayList<>();
    private final Timer timer = new Timer(16, e -> tick());

    public ToastLayer() {
        setOpaque(false);
        setVisible(true);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int y = MARGIN;
                for (Toast t : toasts) {
                    int h = height(t);
                    if (new Rectangle(getWidth() - W - MARGIN, y, W, h).contains(e.getPoint())) { t.dead = true; break; }
                    y += h + GAP;
                }
            }
        });
    }

    /** Safe to call from any thread. */
    public void show(Notice n) {
        SwingUtilities.invokeLater(() -> {
            toasts.add(new Toast(n));
            while (toasts.size() > 4) toasts.remove(0);
            if (!timer.isRunning()) timer.start();
            repaint();
        });
    }

    @Override public boolean contains(int x, int y) {
        int yy = MARGIN;
        for (Toast t : toasts) {
            int h = height(t);
            if (new Rectangle(getWidth() - W - MARGIN, yy, W, h).contains(x, y)) return true;
            yy += h + GAP;
        }
        return false;
    }

    private void tick() {
        long now = System.currentTimeMillis();
        toasts.removeIf(t -> t.dead || now - t.born > t.life);
        if (toasts.isEmpty()) timer.stop();
        repaint();
    }

    private static Color colorOf(Notice.Kind k) {
        return switch (k) {
            case SUCCESS -> new Color(0x179C69);
            case INFO -> new Color(0x2F6FED);
            case WARNING -> new Color(0xE0941A);
            case CLASH, ERROR -> new Color(0xD64545);
        };
    }

    private int height(Toast t) {
        FontMetrics fm = getFontMetrics(Theme.font(12));
        wrap(t, fm);
        return 52 + t.lines.size() * (fm.getHeight() + 1);
    }

    private void wrap(Toast t, FontMetrics fm) {
        t.lines.clear();
        StringBuilder line = new StringBuilder();
        for (String word : t.notice.message().split(" ")) {
            if (fm.stringWidth(line + " " + word) > W - 70 && line.length() > 0) { t.lines.add(line.toString()); line.setLength(0); }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) t.lines.add(line.toString());
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        long now = System.currentTimeMillis();
        int y = MARGIN;
        for (Toast t : toasts) {
            int h = height(t);
            double in = Math.min(1, (now - t.born) / 260.0);
            double out = Math.min(1, Math.max(0, (t.born + t.life - now) / 300.0));
            double ease = 1 - Math.pow(1 - in, 3);
            int x = getWidth() - W - MARGIN + (int) ((1 - ease) * (W + MARGIN));
            float alpha = (float) Math.min(ease, out);
            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0.01f, alpha)));
            Color c = colorOf(t.notice.kind());
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fill(new RoundRectangle2D.Float(x + 2, y + 5, W, h, 16, 16));
            g2.setColor(Color.WHITE);
            RoundRectangle2D.Float card = new RoundRectangle2D.Float(x, y, W, h, 16, 16);
            g2.fill(card);
            g2.setColor(c);
            g2.setClip(card);
            g2.fillRect(x, y, 6, h);
            g2.setClip(null);
            g2.setColor(Theme.tint(c, 0.85f));
            g2.fillOval(x + 20, y + 16, 28, 28);
            Icons.Glyph gl = switch (t.notice.kind()) {
                case SUCCESS -> Icons.Glyph.CHECK; case INFO -> Icons.Glyph.FLAG;
                case WARNING, CLASH, ERROR -> Icons.Glyph.ALERT; };
            Icons.paint(g2, gl, x + 26, y + 22, 16, c);
            g2.setFont(Theme.bold(14));
            g2.setColor(new Color(0x1B2536));
            g2.drawString(t.notice.title(), x + 60, y + 25);
            g2.setFont(Theme.font(12));
            g2.setColor(new Color(0x6B778C));
            FontMetrics fm = g2.getFontMetrics();
            int ly = y + 44;
            for (String l : t.lines) { g2.drawString(l, x + 60, ly); ly += fm.getHeight() + 1; }
            y += h + GAP;
        }
        g2.dispose();
    }
}
