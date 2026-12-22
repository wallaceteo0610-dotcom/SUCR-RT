// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.panels;

import com.university.sucr.core.Snapshot;
import com.university.sucr.core.Stats;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.SectionStatus;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.Pages;
import com.university.sucr.ui.components.ActionTile;
import com.university.sucr.ui.components.ActivityLogView;
import com.university.sucr.ui.components.Icons;
import com.university.sucr.ui.components.Badge;
import com.university.sucr.ui.components.Card;
import com.university.sucr.ui.components.Fields;
import com.university.sucr.ui.components.MetricCard;
import com.university.sucr.ui.components.PageHeader;
import com.university.sucr.ui.components.ProgressBar;

import javax.swing.*;
import java.awt.*;
import java.util.function.IntConsumer;

/** Overview: headline numbers, how full each section is, and the live activity feed. */
public class DashboardPage extends Page {
    private final MetricCard students = new MetricCard("STUDENTS", "registered profiles", Theme.PRIMARY);
    private final MetricCard registrations = new MetricCard("REGISTRATIONS", "active enrolments", Theme.SUCCESS);
    private final MetricCard seats = new MetricCard("AVAILABLE SEATS", "across active classes", Theme.VIOLET);
    private final MetricCard cancelled = new MetricCard("CANCELLED", "class sections", Theme.DANGER);
    private final MetricCard noClass = new MetricCard("NO CLASS", "without a class", Theme.WARNING);
    private final MetricCard waitlisted = new MetricCard("WAITLISTED", "waiting for a seat", Theme.TEAL);

    private final JPanel loadList = new JPanel(new GridBagLayout());
    private final ActivityLogView log = new ActivityLogView();

    public DashboardPage(IntConsumer navigate) {
        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(new PageHeader("Dashboard", "Live view of registrations and timetable recovery"), BorderLayout.NORTH);
        JPanel metrics = new JPanel(new GridLayout(1, 6, 12, 0));
        metrics.setOpaque(false);
        for (MetricCard m : new MetricCard[]{students, registrations, seats, waitlisted, cancelled, noClass}) metrics.add(m);

        JPanel actions = new JPanel(new GridLayout(1, 4, 14, 0));
        actions.setOpaque(false);
        actions.add(new ActionTile("Upload a course", "passkey protected", Icons.Glyph.PLUS,
                Theme.PRIMARY, new Color(0x5B8DEF), () -> navigate.accept(Pages.CATALOG)));
        actions.add(new ActionTile("Find a student", "manual add / drop", Icons.Glyph.SEARCH,
                Theme.SUCCESS, new Color(0x2FBF8A), () -> navigate.accept(Pages.FIND_STUDENT)));
        actions.add(new ActionTile("Simulate an event", "cancel / lecturer away", Icons.Glyph.BOLT,
                Theme.DANGER, new Color(0xF0735F), () -> navigate.accept(Pages.OPERATIONS)));
        actions.add(new ActionTile("Run a seat race", "stress the threads", Icons.Glyph.PLAY,
                Theme.VIOLET, new Color(0xA48BFF), () -> navigate.accept(Pages.THREADS)));

        JPanel mid = new JPanel(new BorderLayout(0, 14));
        mid.setOpaque(false);
        mid.add(metrics, BorderLayout.NORTH);
        mid.add(actions, BorderLayout.CENTER);
        top.add(mid, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        loadList.setOpaque(false);
        Card load = new Card(new BorderLayout(0, 12));
        load.add(Fields.title("Section load"), BorderLayout.NORTH);
        JScrollPane loadScroll = new JScrollPane(loadList);
        loadScroll.setBorder(BorderFactory.createEmptyBorder());
        loadScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        loadScroll.setOpaque(false);
        loadScroll.getViewport().setOpaque(false);
        load.add(loadScroll, BorderLayout.CENTER);

        Card activity = new Card(new BorderLayout(0, 12));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Fields.title("Live system activity"), BorderLayout.WEST);
        head.add(Fields.muted("newest first · W# = worker thread"), BorderLayout.EAST);
        activity.add(head, BorderLayout.NORTH);
        activity.add(log, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weighty = 1;
        c.gridx = 0; c.weightx = 0.45; c.insets = new Insets(0, 0, 0, 7); center.add(load, c);
        c.gridx = 1; c.weightx = 0.55; c.insets = new Insets(0, 7, 0, 0); center.add(activity, c);
        add(center, BorderLayout.CENTER);
    }

    @Override public void refresh(Snapshot s) {
        Stats st = s.stats();
        students.setValue(st.students());
        registrations.setValue(st.registrations());
        seats.setValue(st.availableSeats());
        cancelled.setValue(st.cancelled());
        noClass.setValue(st.studentsWithoutClasses());
        waitlisted.setValue(st.waitlisted());

        loadList.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.anchor = GridBagConstraints.NORTHWEST;
        int row = 0;
        for (SectionInfo sec : s.sections()) {
            c.gridy = row++;
            c.insets = new Insets(row == 1 ? 0 : 12, 0, 0, 0);
            loadList.add(loadRow(sec), c);
        }
        c.gridy = row; c.weighty = 1; c.fill = GridBagConstraints.BOTH;
        loadList.add(Box.createGlue(), c);
        loadList.revalidate();
        loadList.repaint();

        log.show(s.events());
    }

    private static JPanel loadRow(SectionInfo sec) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JPanel line1 = new JPanel(new BorderLayout());
        line1.setOpaque(false);
        JLabel id = new JLabel(sec.id());
        id.setFont(Theme.bold(13));
        JLabel meta = Fields.muted("   " + sec.day().substring(0, 3) + " " + sec.time());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(id);
        left.add(meta);
        line1.add(left, BorderLayout.WEST);
        String badgeText = sec.status() == SectionStatus.LECTURER_UNAVAILABLE ? "No lecturer" : sec.status().label();
        line1.add(new Badge(badgeText, Theme.statusColor(sec.status())), BorderLayout.EAST);

        JPanel line2 = new JPanel(new BorderLayout(10, 0));
        line2.setOpaque(false);
        ProgressBar bar = new ProgressBar();
        double fraction = sec.capacity() == 0 ? 0 : (double) sec.enrolled() / sec.capacity();
        Color barColor = switch (sec.status()) {
            case CANCELLED, LECTURER_UNAVAILABLE -> Theme.tint(Theme.statusColor(sec.status()), 0.5f);
            case FULL -> Theme.WARNING;
            case OPEN -> Theme.PRIMARY;
        };
        bar.set(fraction, barColor);
        JLabel count = Fields.muted(sec.enrolled() + " / " + sec.capacity()
                + (sec.waitlist() > 0 ? "  · " + sec.waitlist() + " waiting" : ""));
        count.setPreferredSize(new Dimension(118, 16));
        count.setHorizontalAlignment(SwingConstants.RIGHT);
        line2.add(bar, BorderLayout.CENTER);
        line2.add(count, BorderLayout.EAST);

        p.add(line1, BorderLayout.NORTH);
        p.add(line2, BorderLayout.CENTER);
        return p;
    }
}
