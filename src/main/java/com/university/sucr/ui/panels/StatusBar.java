// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.panels;

import com.university.sucr.service.RegistrationService;
import com.university.sucr.threads.WorkerPool;
import com.university.sucr.ui.Theme;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/** Bottom strip: last action message on the left, thread-pool numbers on the right. */
public class StatusBar extends JPanel {
    private static final String IDLE_MESSAGE = "Ready";

    private final JLabel message = new JLabel(IDLE_MESSAGE);
    private final JLabel pool = new JLabel();
    private final Timer resetTimer;

    public StatusBar(RegistrationService service) {
        super(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER), new EmptyBorder(9, 24, 9, 24)));
        message.setFont(Theme.font(12));
        message.setForeground(Theme.TEXT_MUTED);
        pool.setFont(Theme.font(12));
        pool.setForeground(Theme.TEXT_MUTED);
        add(message, BorderLayout.WEST);
        add(pool, BorderLayout.EAST);

        resetTimer = new Timer(5000, e -> showIdle());
        resetTimer.setRepeats(false);

        new Timer(250, e -> pool.setText(WorkerPool.SIZE + " workers  ·  " + service.activeWorkers() + " active  ·  "
                + service.queuedTasks() + " queued  ·  " + service.completedTasks() + " done")).start();
    }

    public void show(String text) {
        message.setText(text);
        message.setForeground(Theme.PRIMARY_DARK);
        resetTimer.restart();
    }

    private void showIdle() {
        message.setText(IDLE_MESSAGE);
        message.setForeground(Theme.TEXT_MUTED);
    }
}
