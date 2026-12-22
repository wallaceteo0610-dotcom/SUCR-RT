// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.ui.student;

import com.university.sucr.core.EnrollCheck;
import com.university.sucr.core.EnrollResult;
import com.university.sucr.core.Snapshot;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.Session;
import com.university.sucr.model.StudentInfo;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The add/drop workspace, shared by the student page (own timetable) and the staff "Find student" page
 * (someone else's timetable). A clash is checked BEFORE anything is submitted: the warning dialog names both
 * courses and the overlapping time, and the request is never sent to the worker threads.
 */
public class CourseManager extends JPanel {
    private final RegistrationService service;
    private final Session actor;
    private final Supplier<String> studentId;
    private final Consumer<String> notify;

    private final JTextField search = Fields.textField("", 16);
    private final TileSelector tiles = new TileSelector(2);
    private final JPanel mine = new JPanel();
    private final AppButton addButton = AppButton.primary("Add selected course").icon(Icons.Glyph.PLUS);
    private final AppButton finish;
    private Snapshot last;

    public CourseManager(RegistrationService service, Session actor, Supplier<String> studentId,
                         Consumer<String> notify, Runnable onFinish) {
        super(new GridBagLayout());
        setOpaque(false);
        this.service = service;
        this.actor = actor;
        this.studentId = studentId;
        this.notify = notify;

        Card left = new Card(new BorderLayout(0, 12)).accent(Theme.PRIMARY);
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(Fields.title("Course catalog"), BorderLayout.WEST);
        search.putClientProperty("JTextField.placeholderText", "Search code, name or lecturer");
        search.setToolTipText("Search by course code, name or lecturer");
        top.add(search, BorderLayout.CENTER);
        left.add(top, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(tiles);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        ModernScrollBarUI.apply(sp);
        left.add(sp, BorderLayout.CENTER);
        addButton.addActionListener(e -> add());
        left.add(addButton, BorderLayout.SOUTH);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { render(); }
            public void removeUpdate(DocumentEvent e) { render(); }
            public void changedUpdate(DocumentEvent e) { render(); }
        });

        Card right = new Card(new BorderLayout(0, 12)).accent(Theme.SUCCESS);
        right.add(Fields.title("My courses"), BorderLayout.NORTH);
        mine.setLayout(new BoxLayout(mine, BoxLayout.Y_AXIS));
        mine.setOpaque(false);
        JScrollPane sp2 = new JScrollPane(mine);
        sp2.setBorder(BorderFactory.createEmptyBorder());
        sp2.setOpaque(false);
        sp2.getViewport().setOpaque(false);
        ModernScrollBarUI.apply(sp2);
        right.add(sp2, BorderLayout.CENTER);
        finish = AppButton.success("Finish & generate timetable").icon(Icons.Glyph.CALENDAR);
        if (onFinish != null) { finish.addActionListener(e -> onFinish.run()); right.add(finish, BorderLayout.SOUTH); }

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        gc.gridx = 0; gc.weightx = 0.62; gc.insets = new Insets(0, 0, 0, 8); add(left, gc);
        gc.gridx = 1; gc.weightx = 0.38; gc.insets = new Insets(0, 8, 0, 0); add(right, gc);
    }

    public void refresh(Snapshot s) { last = s; render(); }

    private StudentInfo me() {
        String id = studentId.get();
        if (last == null || id == null) return null;
        return last.students().stream().filter(x -> x.id().equals(id)).findFirst().orElse(null);
    }

    private void render() {
        if (last == null) return;
        StudentInfo me = me();
        String id = studentId.get();
        String q = search.getText().trim().toLowerCase();
        List<TileSelector.Tile> list = new ArrayList<>();
        for (SectionInfo s : last.sections()) {
            if (!q.isEmpty() && !(s.courseCode() + " " + s.courseName() + " " + s.lecturer() + " " + s.id()).toLowerCase().contains(q)) continue;
            String tag = null; Color tagColor = null;
            if (me != null && me.sectionIds().contains(s.id())) { tag = "ADDED"; tagColor = Theme.SUCCESS; }
            else if (me != null && me.waitlistedIds().contains(s.id())) { tag = "WAITING"; tagColor = Theme.TEAL; }
            else if (id != null) {
                EnrollResult r = service.preview(id, s.id()).result();
                switch (r) {
                    case TIMETABLE_CLASH -> { tag = "CLASH"; tagColor = Theme.DANGER; }
                    case SECTION_FULL -> { tag = "FULL"; tagColor = Theme.WARNING; }
                    case SECTION_INACTIVE -> { tag = "CLOSED"; tagColor = Theme.DANGER; }
                    default -> { }
                }
            }
            double frac = s.capacity() == 0 ? 0 : s.enrolled() / (double) s.capacity();
            list.add(new TileSelector.Tile(s.id(), s.id(),
                    s.courseName() + "\n" + s.day().substring(0, 3) + " " + s.time() + "  |  " + s.seats() + " left",
                    tag, tagColor, frac, frac >= 1 ? Theme.WARNING : Theme.PRIMARY));
        }
        tiles.setTiles(list);

        mine.removeAll();
        if (me == null || (me.sectionIds().isEmpty() && me.waitlistedIds().isEmpty()))
            mine.add(Fields.muted("Nothing yet. Pick a course on the left."));
        if (me != null) {
            for (String sid : me.sectionIds()) mine.add(row(find(sid), false));
            for (String sid : me.waitlistedIds()) mine.add(row(find(sid), true));
        }
        mine.revalidate();
        mine.repaint();
    }

    private SectionInfo find(String sid) {
        return last.sections().stream().filter(x -> x.id().equals(sid)).findFirst().orElse(null);
    }

    private JComponent row(SectionInfo s, boolean waiting) {
        JPanel r = new JPanel(new BorderLayout(8, 0));
        r.setOpaque(false);
        r.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        if (s == null) return r;
        JLabel t = new JLabel("<html><b>" + s.id() + "</b>" + (waiting ? " <span style='color:#0E9FB3'>(waiting)</span>" : "")
                + "<br><span style='color:#6B778C'>" + s.day() + " " + s.time() + "</span></html>");
        t.setFont(Theme.font(12));
        AppButton drop = AppButton.danger(waiting ? "Leave" : "Drop").icon(Icons.Glyph.TRASH);
        drop.setPreferredSize(new Dimension(100, 38));
        drop.addActionListener(e -> {
            service.drop(actor, studentId.get(), s.id());
            notify.accept((waiting ? "Leaving queue for " : "Dropping ") + s.id() + "...");
        });
        r.add(t, BorderLayout.CENTER);
        r.add(drop, BorderLayout.EAST);
        return r;
    }

    private void add() {
        String sid = studentId.get(), secId = tiles.selectedId();
        if (sid == null) { notify.accept("Choose a student first."); return; }
        if (secId == null) { notify.accept("Click a course tile first."); return; }
        EnrollCheck c = service.preview(sid, secId);
        if (c.isClash()) {
            // warn and STOP: nothing is sent to the worker threads
            List<SectionInfo> alts = new ArrayList<>();
            for (SectionInfo o : last.sections())
                if (!o.id().equals(secId) && o.courseCode().equals(c.target().courseCode()) && service.preview(sid, o.id()).ok()) alts.add(o);
            notify.accept("Clash! " + c.target().courseCode() + " overlaps " + c.conflict().courseCode() + ". Not added.");
            ClashDialog.show(this, c.target(), c.conflict(), alts);
            return;
        }
        if (c.result() == EnrollResult.ALREADY_REGISTERED) { notify.accept("Already on the list."); return; }
        if (service.register(actor, sid, secId)) notify.accept("Adding " + secId + "...");
    }
}
