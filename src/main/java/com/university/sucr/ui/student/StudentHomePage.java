// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.student;

import com.university.sucr.core.Notice;
import com.university.sucr.core.Snapshot;
import com.university.sucr.model.SchoolWeek;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.Session;
import com.university.sucr.model.StudentInfo;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.*;
import com.university.sucr.ui.panels.Page;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;

/** Student landing page: funny greeting, today's status, next class and the inbox of notifications. */
public class StudentHomePage extends Page {
    private static final String[] GREETINGS = {
            "Ready to conquer the semester?", "Coffee first, then courses.",
            "May your timetable be clash-free.", "Professor Hoot says: pick wisely."};

    private final RegistrationService service;
    private final Session session;
    private final MetricCard courses = new MetricCard("MY COURSES", "registered", Theme.PRIMARY);
    private final MetricCard waiting = new MetricCard("WAITING", "on a waiting list", Theme.TEAL);
    private final MetricCard hours = new MetricCard("HOURS / WEEK", "in class", Theme.WARNING);
    private final JLabel today = new JLabel();
    private final JLabel next = new JLabel();
    private final JPanel inbox = new JPanel();

    public StudentHomePage(RegistrationService service, Session session, Runnable toCourses, Runnable toTimetable) {
        this.service = service;
        this.session = session;
        String first = session.name().split(" ")[session.name().split(" ").length - 1];
        String hi = "Hello, " + first + "!";
        JPanel head = new JPanel(new BorderLayout(0, 14));
        head.setOpaque(false);
        head.add(new PageHeader(hi, GREETINGS[new Random().nextInt(GREETINGS.length)]), BorderLayout.NORTH);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 12, 0));
        metrics.setOpaque(false);
        metrics.add(courses); metrics.add(waiting); metrics.add(hours);

        Card status = new Card(new GridLayout(2, 1, 0, 6)).accent(Theme.VIOLET);
        today.setFont(Theme.bold(15));
        next.setFont(Theme.font(13));
        next.setForeground(Theme.TEXT_MUTED);
        status.add(today);
        status.add(next);

        AppButton add = AppButton.primary("Add / Drop courses").icon(Icons.Glyph.PLUS);
        add.addActionListener(e -> toCourses.run());
        AppButton tt = AppButton.secondary("My timetable").icon(Icons.Glyph.CALENDAR);
        tt.addActionListener(e -> toTimetable.run());
        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(add); buttons.add(tt);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        status.setPreferredSize(new Dimension(100, 92));
        status.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        stack.add(metrics); stack.add(Box.createVerticalStrut(12));
        stack.add(status); stack.add(Box.createVerticalStrut(12)); stack.add(buttons);
        head.add(stack, BorderLayout.CENTER);
        add(head, BorderLayout.NORTH);

        inbox.setLayout(new BoxLayout(inbox, BoxLayout.Y_AXIS));
        inbox.setOpaque(false);
        Card box = new Card(new BorderLayout(0, 10));
        box.add(Fields.title("Inbox"), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(inbox);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        ModernScrollBarUI.apply(sp);
        box.add(sp, BorderLayout.CENTER);
        add(box, BorderLayout.CENTER);
    }

    @Override public void refresh(Snapshot s) {
        StudentInfo me = s.students().stream().filter(x -> x.id().equals(session.id())).findFirst().orElse(null);
        List<SectionInfo> mine = me == null ? List.of() : s.sections().stream().filter(x -> me.sectionIds().contains(x.id())).toList();
        courses.setValue(mine.size());
        waiting.setValue(me == null ? 0 : me.waitlistedIds().size());
        int mins = mine.stream().mapToInt(x -> x.endMinutes() - x.startMinutes()).sum();
        hours.setValue(Math.round(mins / 60f));

        String day = SchoolWeek.todayName();
        today.setText(SchoolWeek.isHoliday(day) ? "Today is " + day + ": holiday! Go touch some grass."
                : "Today is " + day + ": school day. Bring a pen.");
        SectionInfo nxt = null;
        int idx = SchoolWeek.DAYS.indexOf(day);
        for (SectionInfo x : mine) {
            int d = SchoolWeek.DAYS.indexOf(x.day());
            int dist = ((d - Math.max(idx, 0)) + 5) % 5;
            if (nxt == null || dist < ((SchoolWeek.DAYS.indexOf(nxt.day()) - Math.max(idx, 0)) + 5) % 5
                    || (dist == ((SchoolWeek.DAYS.indexOf(nxt.day()) - Math.max(idx, 0)) + 5) % 5 && x.startMinutes() < nxt.startMinutes())) nxt = x;
        }
        next.setText(nxt == null ? "No classes yet. Add some in Add / Drop Courses."
                : "Next class: " + nxt.courseCode() + " " + nxt.courseName() + " (" + nxt.day() + " " + nxt.time() + ")");

        inbox.removeAll();
        List<Notice> items = service.notices().inbox(session.id());
        if (items.isEmpty()) inbox.add(Fields.muted("No news is good news."));
        for (Notice n : items.stream().limit(30).toList()) inbox.add(row(n));
        inbox.revalidate();
        inbox.repaint();
    }

    private JComponent row(Notice n) {
        Color c = switch (n.kind()) {
            case SUCCESS -> Theme.SUCCESS; case INFO -> Theme.PRIMARY; case WARNING -> Theme.WARNING;
            case CLASH, ERROR -> Theme.DANGER; };
        JPanel r = new JPanel(new BorderLayout(10, 0));
        r.setOpaque(false);
        r.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        Badge b = new Badge(n.kind().name(), c);
        JPanel west = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        west.setOpaque(false);
        west.setPreferredSize(new Dimension(82, 30));
        west.add(b);
        JLabel t = new JLabel("<html><b>" + esc(n.title()) + "</b> &nbsp;<span style='color:#6B778C'>" + n.time() + "</span><br>"
                + "<span style='color:#6B778C'>" + esc(n.message()) + "</span></html>");
        t.setFont(Theme.font(12));
        r.add(west, BorderLayout.WEST);
        r.add(t, BorderLayout.CENTER);
        return r;
    }

    private static String esc(String s) { return s.replace("&", "&amp;").replace("<", "&lt;"); }
}
