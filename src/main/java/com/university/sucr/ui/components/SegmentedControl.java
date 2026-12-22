// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;

/** A pill-shaped selector: one highlighted choice that slides to the one you click. */
public class SegmentedControl extends JComponent {
    private final String[] labels;
    private int selected;
    private float highlightX;          // animated left edge of the highlight, in pixels
    private IntConsumer listener = i -> {};
    private final Timer animator;

    public SegmentedControl(String... labels) {
        this.labels = labels;
        setFont(Theme.bold(12));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        animator = new Timer(15, e -> {
            float target = segmentWidth() * selected;
            highlightX += (target - highlightX) * 0.3f;
            if (Math.abs(target - highlightX) < 0.6f) { highlightX = target; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int i = (int) (e.getX() / segmentWidth());
                if (i >= 0 && i < SegmentedControl.this.labels.length) select(i, true);
            }
        });
    }

    public SegmentedControl onChange(IntConsumer listener) { this.listener = listener; return this; }
    public int selectedIndex() { return selected; }

    public void setSelectedIndex(int index) { select(index, false); }

    private void select(int index, boolean notify) {
        if (index == selected) return;
        selected = index;
        animator.start();
        if (notify) listener.accept(index);
    }

    private float segmentWidth() { return Math.max(1, getWidth()) / (float) labels.length; }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int widest = 0;
        for (String l : labels) widest = Math.max(widest, fm.stringWidth(l));
        return new Dimension((widest + 34) * labels.length + 8, 40);
    }

    @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 40); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setColor(new Color(0xE9EDF4));
        g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);

        float sw = segmentWidth();
        if (!animator.isRunning()) highlightX = sw * selected;
        g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY.brighter(), 0, h, Theme.PRIMARY_DARK));
        g2.fillRoundRect(Math.round(highlightX) + 3, 3, Math.round(sw) - 6, h - 7, h, h);

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < labels.length; i++) {
            float into = 1f - Math.min(1f, Math.abs(highlightX - sw * i) / sw);   // 1 when highlight is on this label
            g2.setColor(AppButton.mix(Theme.TEXT_MUTED, Color.WHITE, into));
            int tx = Math.round(sw * i + (sw - fm.stringWidth(labels[i])) / 2f);
            g2.drawString(labels[i], tx, (h - fm.getHeight()) / 2 + fm.getAscent() - 1);
        }
        g2.dispose();
    }
}
