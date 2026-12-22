// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/** An on/off switch whose knob slides and whose track fades from grey to green. */
public class ToggleSwitch extends JComponent {
    private boolean on;
    private float position;            // 0 = off, 1 = on (animated)
    private Consumer<Boolean> listener = b -> {};
    private final Timer animator;

    public ToggleSwitch(boolean initial) {
        this.on = initial;
        this.position = initial ? 1f : 0f;
        setPreferredSize(new Dimension(52, 30));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        animator = new Timer(15, e -> {
            float target = on ? 1f : 0f;
            position += (target - position) * 0.3f;
            if (Math.abs(target - position) < 0.03f) { position = target; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                on = !on;
                animator.start();
                listener.accept(on);
            }
        });
    }

    public ToggleSwitch onChange(Consumer<Boolean> listener) { this.listener = listener; return this; }
    public boolean isOn() { return on; }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 2, h = getHeight() - 2;
        g2.setColor(AppButton.mix(new Color(0xC3CBD9), Theme.SUCCESS, position));
        g2.fillRoundRect(1, 1, w, h, h, h);
        int knob = h - 6;
        int x = 4 + Math.round((w - knob - 6) * position);
        g2.setColor(new Color(0, 0, 0, 35));
        g2.fillOval(x, 5, knob, knob);
        g2.setColor(Color.WHITE);
        g2.fillOval(x, 4, knob, knob);
        g2.dispose();
    }
}
