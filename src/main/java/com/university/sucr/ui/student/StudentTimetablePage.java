// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.ui.student;

import com.university.sucr.core.Snapshot;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.Session;
import com.university.sucr.model.StudentInfo;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.*;
import com.university.sucr.ui.panels.Page;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/** "Generate my timetable": a short animation with jokes, then a Sunday-Thursday grid (Fri/Sat shown as holiday). */
public class StudentTimetablePage extends Page {
    private static final String[] QUIPS = {
            "Untangling your Sundays...", "Hiding Friday and Saturday for you...", "Checking for clashes... none. Nice.",
            "Colouring your classes...", "Asking Professor Hoot for approval..."};

    private final Session session;
    private final Consumer<String> notify;
    private final CardLayout cards = new CardLayout();
    private final JPanel stage = new JPanel(cards);
    private final TimetableGrid grid = new TimetableGrid();
    private final JLabel summary = new JLabel();
    private final JLabel quip = new JLabel(" ", SwingConstants.CENTER);
    private final JProgressBar bar = new JProgressBar(0, 100);
    private boolean generated;
    private Snapshot last;
    private Timer anim;

    public StudentTimetablePage(Session session, Consumer<String> notify) {
        this.session = session;
        this.notify = notify;
        add(new PageHeader("My Timetable", "Classes run Sunday to Thursday. Friday and Saturday are holidays."), BorderLayout.NORTH);

        // idle
        Card idle = new Card(new GridBagLayout());
        JPanel box = new JPanel(new GridLayout(3, 1, 0, 10));
        box.setOpaque(false);
        JLabel l = new JLabel("Done with add / drop?", SwingConstants.CENTER);
        l.setFont(Theme.bold(22));
        AppButton go = AppButton.primary("Generate my timetable").icon(Icons.Glyph.CALENDAR);
        go.addActionListener(e -> generate());
        box.add(l);
        box.add(Fields.muted("I'll build your weekly schedule from your registered courses."));
        box.add(go);
        idle.add(box);

        // loading
        Card loading = new Card(new GridBagLayout());
        JPanel lb = new JPanel(new GridLayout(2, 1, 0, 16));
        lb.setOpaque(false);
        quip.setFont(Theme.bold(18));
        bar.setPreferredSize(new Dimension(360, 12));
        lb.add(quip);
        lb.add(bar);
        loading.add(lb);

        // result
        Card result = new Card(new BorderLayout(0, 12)).accent(Theme.PRIMARY);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        summary.setFont(Theme.bold(14));
        head.add(summary, BorderLayout.WEST);
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tools.setOpaque(false);
        AppButton again = AppButton.secondary("Regenerate").icon(Icons.Glyph.REFRESH);
        again.addActionListener(e -> generate());
        AppButton dl = AppButton.primary("Download PNG").icon(Icons.Glyph.DOWNLOAD);
        dl.addActionListener(e -> download());
        tools.add(again);
        tools.add(dl);
        head.add(tools, BorderLayout.EAST);
        result.add(head, BorderLayout.NORTH);
        result.add(grid, BorderLayout.CENTER);
        JLabel hol = new JLabel("Friday & Saturday: HOLIDAY. No classes. Sleep in.", SwingConstants.CENTER);
        hol.setFont(Theme.bold(13));
        hol.setOpaque(true);
        hol.setBackground(Theme.tint(Theme.WARNING, 0.85f));
        hol.setForeground(new Color(0x8A5A00));
        hol.setBorder(BorderFactory.createEmptyBorder(9, 0, 9, 0));
        result.add(hol, BorderLayout.SOUTH);

        stage.setOpaque(false);
        stage.add(idle, "idle");
        stage.add(loading, "loading");
        stage.add(result, "result");
        add(stage, BorderLayout.CENTER);
    }

    /** Called by the "Finish" button on the add/drop page. */
    public void generate() {
        if (anim != null) anim.stop();
        cards.show(stage, "loading");
        int[] tick = {0};
        anim = new Timer(40, e -> {
            tick[0]++;
            bar.setValue(Math.min(100, tick[0] * 100 / 50));
            quip.setText(QUIPS[Math.min(QUIPS.length - 1, tick[0] * QUIPS.length / 50)]);
            if (tick[0] >= 50) {
                ((Timer) e.getSource()).stop();
                generated = true;
                fill();
                cards.show(stage, "result");
                notify.accept("Timetable ready!");
            }
        });
        anim.start();
    }

    @Override public void refresh(Snapshot s) { last = s; if (generated) fill(); }

    private void fill() {
        if (last == null) return;
        StudentInfo me = last.students().stream().filter(x -> x.id().equals(session.id())).findFirst().orElse(null);
        grid.clear();
        if (me == null) return;
        int mins = 0, n = 0;
        for (SectionInfo s : last.sections()) {
            if (me.sectionIds().contains(s.id())) { grid.add(s, false); mins += s.endMinutes() - s.startMinutes(); n++; }
            else if (me.waitlistedIds().contains(s.id())) grid.add(s, true);
        }
        summary.setText(n + " course" + (n == 1 ? "" : "s") + "  |  " + Math.round(mins / 60f) + " hours a week"
                + (me.waitlistedIds().isEmpty() ? "" : "  |  " + me.waitlistedIds().size() + " waiting (dashed)"));
    }

    private void download() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("timetable-" + session.id() + ".png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            ImageIO.write(grid.toImage(1100, 640), "png", fc.getSelectedFile());
            notify.accept("Saved " + fc.getSelectedFile().getName());
        } catch (IOException ex) {
            notify.accept("Could not save the image: " + ex.getMessage());
        }
    }
}
