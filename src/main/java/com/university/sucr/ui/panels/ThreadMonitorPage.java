// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.panels;

import com.university.sucr.core.Settings;
import com.university.sucr.core.Snapshot;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.threads.WorkerPool;
import com.university.sucr.threads.WorkerState;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.AppButton;
import com.university.sucr.ui.components.Badge;
import com.university.sucr.ui.components.Card;
import com.university.sucr.ui.components.DataTable;
import com.university.sucr.ui.components.Fields;
import com.university.sucr.ui.components.Fields.Item;
import com.university.sucr.ui.components.Form;
import com.university.sucr.ui.components.Icons;
import com.university.sucr.ui.components.PageHeader;
import com.university.sucr.ui.components.SegmentedControl;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The thread lab: watch the worker pool live, change how slow the simulated I/O is, launch a
 * "seat race" with 10-50 students, and read which class owns each part of the thread code.
 */
public class ThreadMonitorPage extends Page {
    private static final Object[][] SECTIONS = {
            {"0", "WorkerPool", "Fixed pool of 7 named worker threads; every request is a task on it."},
            {"1", "RegistrationProcessor", "Course registration: seat check + enrol as one atomic step; full -> waiting list."},
            {"2", "DropProcessor", "Class dropping / leaving a waiting list; frees a seat and triggers promotion."},
            {"3", "StudentProcessor", "New student profiles with an atomic duplicate-ID check."},
            {"4", "ClassMonitorProcessor", "Detects class cancellation and lecturer-unavailable events."},
            {"5", "RecoveryEngine", "Relocates affected students to a free, clash-free section of the same course."},
            {"6", "WaitlistPromoter", "Gives a freed seat to the first student waiting, in the same lock hold."},
    };
    private static final long[] SPEEDS_MS = {0, 150, 450, 1000};
    private static final int[] RACE_SIZES = {10, 30, 50};

    private final RegistrationService service;
    private final Consumer<String> notify;
    private final Badge active = new Badge("0 active", Theme.PRIMARY);
    private final Badge queued = new Badge("0 queued", Theme.WARNING);
    private final Badge completed = new Badge("0 done", Theme.SUCCESS);
    private final WorkerChip[] chips = new WorkerChip[WorkerPool.SIZE];
    private final JComboBox<Item> raceTarget = Fields.combo();
    private final SegmentedControl raceSize = new SegmentedControl("10", "30", "50");
    private final SegmentedControl speed = new SegmentedControl("Instant", "Fast", "Normal", "Slow");

    public ThreadMonitorPage(RegistrationService service, Consumer<String> notify) {
        this.service = service;
        this.notify = notify;

        add(new PageHeader("Worker Threads", "Watch the pool work, change its speed, and race students for the last seat"), BorderLayout.NORTH);

        JPanel middle = new JPanel(new GridBagLayout());
        middle.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weighty = 1;
        c.gridx = 0; c.weightx = 0.56; c.insets = new Insets(0, 0, 0, 8); middle.add(poolCard(), c);
        c.gridx = 1; c.weightx = 0.44; c.insets = new Insets(0, 8, 0, 0); middle.add(controlCard(), c);

        DataTable table = new DataTable("Section", "Class", "Responsibility");
        table.setRowHeight(30);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setPreferredWidth(560);
        for (Object[] r : SECTIONS) table.tableModel().addRow(r);
        Card code = new Card(new BorderLayout(0, 10)).padding(14, 18, 16, 18);
        code.add(Fields.title("Thread code sections (package: threads)"), BorderLayout.NORTH);
        code.add(table.inScrollPane(), BorderLayout.CENTER);

        JPanel upper = new JPanel(new BorderLayout(0, 14));
        upper.setOpaque(false);
        upper.add(middle, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH; g.gridx = 0; g.weightx = 1;
        g.gridy = 0; g.weighty = 0.68; g.insets = new Insets(0, 0, 14, 0); center.add(upper, g);
        g.gridy = 1; g.weighty = 0.32; g.insets = new Insets(0, 0, 0, 0); center.add(code, g);
        add(center, BorderLayout.CENTER);

        new Timer(200, e -> poll()).start();
        poll();
    }

    private Card poolCard() {
        Card pool = new Card(new BorderLayout(0, 10)).padding(16, 20, 16, 20);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Fields.title("Worker pool"), BorderLayout.WEST);
        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        stats.setOpaque(false);
        stats.add(active);
        stats.add(queued);
        stats.add(completed);
        head.add(stats, BorderLayout.EAST);
        pool.add(head, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(3, 3, 10, 10));
        grid.setOpaque(false);
        for (int i = 0; i < 9; i++) {
            if (i < chips.length) { chips[i] = new WorkerChip(); grid.add(chips[i]); }
            else grid.add(Box.createGlue());
        }
        pool.add(grid, BorderLayout.CENTER);
        return pool;
    }

    private Card controlCard() {
        Card card = new Card(new BorderLayout(0, 10)).accent(Theme.VIOLET).padding(16, 20, 16, 20);
        card.add(Fields.title("Thread lab"), BorderLayout.NORTH);

        speed.setSelectedIndex(2);
        speed.onChange(i -> {
            Settings.ioDelayMs(SPEEDS_MS[i]);
            notify.accept("Simulated I/O delay set to " + SPEEDS_MS[i] + " ms.");
        });

        AppButton launch = AppButton.primary("Launch seat race").icon(Icons.Glyph.PLAY);
        launch.addActionListener(e -> {
            String target = Fields.selectedId(raceTarget);
            if (target == null) { notify.accept("No class available to race for."); return; }
            int n = RACE_SIZES[raceSize.selectedIndex()];
            service.race(target, n);
            notify.accept(n + " students are racing for " + target + ".");
        });
        AppButton reset = AppButton.secondary("Reset data").icon(Icons.Glyph.REFRESH);
        reset.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Remove all changes and reload the sample data?",
                    "Reset demo data", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok == JOptionPane.OK_OPTION) { service.reset(); notify.accept("Demo data reset."); }
        });
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(launch);
        buttons.add(reset);

        card.add(top(new Form()
                .field("Processing speed (simulated I/O)", speed)
                .field("Racing students", raceSize)
                .field("Race for class", raceTarget)
                .action(buttons)), BorderLayout.CENTER);
        return card;
    }

    private void poll() {
        List<WorkerState> workers = service.workers();
        for (int i = 0; i < chips.length && i < workers.size(); i++) chips[i].show(workers.get(i));
        active.set(service.activeWorkers() + " active", service.activeWorkers() > 0 ? Theme.PRIMARY : Theme.TEXT_MUTED);
        queued.set(service.queuedTasks() + " queued", service.queuedTasks() > 0 ? Theme.WARNING : Theme.TEXT_MUTED);
        completed.set(service.completedTasks() + " done", Theme.SUCCESS);
    }

    /** Pool numbers are polled by the timer; a data refresh only updates the race-target list. */
    @Override public void refresh(Snapshot s) {
        List<Item> items = s.sections().stream().filter(SectionInfo::acceptsWaitlist)
                .map(sec -> new Item(sec.id(), sec.id() + " — " + sec.seats() + " of " + sec.capacity() + " seats free"))
                .toList();
        Fields.refill(raceTarget, items);
    }

    private static class WorkerChip extends JComponent {
        private String name = "";
        private String task;

        WorkerChip() { setPreferredSize(new Dimension(150, 58)); }

        void show(WorkerState s) {
            if (s.name().equals(name) && Objects.equals(s.task(), task)) return;
            name = s.name();
            task = s.task();
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean busy = task != null;
            Color accent = busy ? Theme.PRIMARY : Theme.SUCCESS;
            g2.setColor(busy ? Theme.tint(Theme.PRIMARY, 0.9f) : Theme.ROW_ALT);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(busy ? Theme.tint(Theme.PRIMARY, 0.6f) : Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            g2.setColor(accent);
            g2.fillOval(14, getHeight() / 2 - 14, 10, 10);
            g2.setFont(Theme.bold(13));
            g2.setColor(Theme.TEXT);
            g2.drawString(name.replace("SUCR-", ""), 32, getHeight() / 2 - 4);

            g2.setFont(Theme.font(11));
            g2.setColor(busy ? Theme.PRIMARY_DARK : Theme.TEXT_MUTED);
            String text = busy ? task : "Idle";
            FontMetrics fm = g2.getFontMetrics();
            while (fm.stringWidth(text) > getWidth() - 26 && text.length() > 4) text = text.substring(0, text.length() - 2);
            g2.drawString(text, 14, getHeight() / 2 + 16);
            g2.dispose();
        }
    }
}
