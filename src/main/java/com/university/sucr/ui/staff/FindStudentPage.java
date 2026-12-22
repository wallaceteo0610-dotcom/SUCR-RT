// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.ui.staff;

import com.university.sucr.core.Snapshot;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.Session;
import com.university.sucr.model.StudentInfo;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.*;
import com.university.sucr.ui.panels.Page;
import com.university.sucr.ui.student.CourseManager;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/** Staff look a student up by matric number, then add or drop courses on their behalf (with the same clash protection). */
public class FindStudentPage extends Page {
    private final RegistrationService service;
    private final Consumer<String> notify;
    private final JTextField matric = Fields.textField("", 14);
    private final JLabel profile = new JLabel("Type a matric number and press Find.");
    private final CourseManager manager;
    private final JPanel body = new JPanel(new CardLayout());
    private String found;
    private Snapshot last;

    public FindStudentPage(RegistrationService service, Session session, Consumer<String> notify) {
        this.service = service;
        this.notify = notify;
        add(new PageHeader("Find Student", "Look up a matric number, then add or drop courses manually."), BorderLayout.NORTH);

        Card bar = new Card(new BorderLayout(14, 0)).accent(Theme.SUCCESS).padding(14, 18, 14, 18);
        JPanel in = new JPanel(new BorderLayout(10, 0));
        in.setOpaque(false);
        in.add(Fields.caption("MATRIC NUMBER"), BorderLayout.WEST);
        in.add(matric, BorderLayout.CENTER);
        AppButton find = AppButton.success("Find").icon(Icons.Glyph.SEARCH);
        find.addActionListener(e -> find());
        matric.addActionListener(e -> find());
        profile.setFont(Theme.bold(14));
        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);
        left.add(in, BorderLayout.CENTER);
        left.add(find, BorderLayout.EAST);
        left.setPreferredSize(new Dimension(420, 42));
        bar.add(left, BorderLayout.WEST);
        bar.add(profile, BorderLayout.CENTER);

        manager = new CourseManager(service, session, () -> found, notify, null);
        JLabel hint = new JLabel("No student selected yet.", SwingConstants.CENTER);
        hint.setFont(Theme.font(15));
        hint.setForeground(Theme.TEXT_MUTED);
        body.setOpaque(false);
        body.add(hint, "none");
        body.add(manager, "student");

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(bar, BorderLayout.NORTH);
        center.add(body, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private void find() {
        StudentInfo s = service.findStudent(matric.getText());
        if (s == null) {
            found = null;
            profile.setText("No student with matric number \"" + matric.getText().trim() + "\".");
            profile.setForeground(Theme.DANGER);
            ((CardLayout) body.getLayout()).show(body, "none");
            notify.accept("Student not found.");
            return;
        }
        found = s.id();
        showProfile(s);
        ((CardLayout) body.getLayout()).show(body, "student");
        if (last != null) manager.refresh(last);
        notify.accept("Found " + s.name() + ".");
    }

    private void showProfile(StudentInfo s) {
        profile.setForeground(Theme.TEXT);
        profile.setText(s.name() + "  (" + s.id() + ")  -  " + s.sectionIds().size() + " courses");
    }

    @Override public void refresh(Snapshot snap) {
        last = snap;
        if (found != null) {
            snap.students().stream().filter(x -> x.id().equals(found)).findFirst().ifPresent(this::showProfile);
            manager.refresh(snap);
        }
    }
}
