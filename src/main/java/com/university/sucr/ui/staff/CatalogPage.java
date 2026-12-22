// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.ui.staff;

import com.university.sucr.core.Snapshot;
import com.university.sucr.model.CourseDraft;
import com.university.sucr.model.SchoolWeek;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.Session;
import com.university.sucr.service.AuthException;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.*;
import com.university.sucr.ui.panels.Page;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Staff course catalogue: publish a new course section by course code. Before anything is uploaded the
 * staff member must type their passkey (their own staff ID). Friday and Saturday cannot be chosen.
 */
public class CatalogPage extends Page {
    private final RegistrationService service;
    private final Session session;
    private final Consumer<String> notify;

    private final JTextField code = Fields.textField("", 10);
    private final JTextField name = Fields.textField("", 10);
    private final JTextField section = Fields.textField("A", 4);
    private final JTextField lecturer = Fields.textField("", 10);
    private final JComboBox<Fields.Item> day = Fields.combo();
    private final JTextField start = Fields.textField("09:00", 5);
    private final JTextField end = Fields.textField("11:00", 5);
    private final JTextField capacity = Fields.textField("30", 4);
    private final JPasswordField passkey = new JPasswordField();
    private final JLabel feedback = new JLabel(" ");
    private final JTextField search = Fields.textField("", 14);
    private final DataTable table = new DataTable("Course", "Section", "Name", "Lecturer", "Day", "Time", "Seats", "Status");
    private Snapshot last;

    public CatalogPage(RegistrationService service, Session session, Consumer<String> notify) {
        this.service = service;
        this.session = session;
        this.notify = notify;
        add(new PageHeader("Course Catalog", "Publish courses by course code. A passkey protects every upload."), BorderLayout.NORTH);

        for (String d : SchoolWeek.DAYS) day.addItem(new Fields.Item(d, d));
        passkey.setFont(Theme.font(13));
        passkey.setBorder(new RoundedBorder(Theme.BORDER, 10, 9, 12));
        passkey.putClientProperty("JTextField.placeholderText", "Your staff ID");
        feedback.setFont(Theme.bold(12));

        Card form = new Card(new BorderLayout(0, 10)).accent(Theme.PRIMARY);
        form.add(Fields.title("Upload a course"), BorderLayout.NORTH);
        JPanel r1 = pair(new Form().field("Course code", code), new Form().field("Section", section));
        JPanel r2 = pair(new Form().field("Start (HH:mm)", start), new Form().field("End (HH:mm)", end));
        JPanel r3 = pair(new Form().field("Capacity", capacity), new Form().field("Day (Sun to Thu)", day));
        AppButton upload = AppButton.primary("Verify passkey & upload").icon(Icons.Glyph.PLUS);
        upload.addActionListener(e -> upload());
        Form f = new Form().content(r1).field("Course name", name).field("Lecturer", lecturer).content(r3).content(r2)
                .field("Passkey (your staff ID)", passkey).content(feedback).action(upload);
        form.add(top(f), BorderLayout.CENTER);

        Card list = new Card(new BorderLayout(0, 10));
        JPanel lt = new JPanel(new BorderLayout(10, 0));
        lt.setOpaque(false);
        lt.add(Fields.title("All courses"), BorderLayout.WEST);
        search.setToolTipText("Filter by course code, name or lecturer");
        lt.add(search, BorderLayout.CENTER);
        list.add(lt, BorderLayout.NORTH);
        int[] widths = {64, 58, 170, 100, 96, 110, 56, 66};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        list.add(table.inScrollPane(), BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { render(); }
            public void removeUpdate(DocumentEvent e) { render(); }
            public void changedUpdate(DocumentEvent e) { render(); }
        });

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        gc.gridx = 0; gc.weightx = 0.36; gc.insets = new Insets(0, 0, 0, 8); row.add(form, gc);
        gc.gridx = 1; gc.weightx = 0.64; gc.insets = new Insets(0, 8, 0, 0); row.add(list, gc);
        add(row, BorderLayout.CENTER);
    }

    private static JPanel pair(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setOpaque(false);
        p.add(a); p.add(b);
        return p;
    }

    private void upload() {
        CourseDraft d = new CourseDraft(code.getText().trim().toUpperCase(), name.getText(), section.getText(),
                lecturer.getText(), Fields.selectedId(day), start.getText(), end.getText(), capacity.getText());
        String key = new String(passkey.getPassword());
        passkey.setText("");                     // never leave the passkey sitting in the box
        try {
            String error = service.uploadCourse(session, key, d);
            if (error != null) { bad(error); return; }
            feedback.setForeground(Theme.SUCCESS);
            feedback.setText("Passkey accepted. Uploading " + d.code().toUpperCase() + "-" + d.section().toUpperCase() + "...");
            notify.accept("Course upload submitted.");
            code.setText(""); name.setText("");
        } catch (AuthException ex) {
            switch (ex.reason()) {
                case EMPTY -> bad("Enter your passkey (your staff ID) first.");
                case LOCKED -> bad("Too many wrong passkeys. Locked for " + ex.lockedSeconds() + "s.");
                default -> bad("Wrong passkey. Upload blocked. (" + ex.attemptsLeft() + " tries left)");
            }
        }
    }

    private void bad(String m) {
        feedback.setForeground(Theme.DANGER);
        feedback.setText("<html>" + m.replace("<", "&lt;") + "</html>");
        notify.accept("Upload not done.");
    }

    @Override public void refresh(Snapshot s) { last = s; render(); }

    private void render() {
        if (last == null) return;
        String q = search.getText().trim().toLowerCase();
        List<Object[]> rows = new ArrayList<>();
        for (SectionInfo s : last.sections()) {
            if (!q.isEmpty() && !(s.courseCode() + " " + s.courseName() + " " + s.lecturer()).toLowerCase().contains(q)) continue;
            rows.add(new Object[]{s.courseCode(), s.id().substring(s.id().indexOf('-') + 1), s.courseName(), s.lecturer(),
                    s.day(), s.time(), s.enrolled() + "/" + s.capacity(), s.status().label()});
        }
        table.setRows(rows);
    }
}
