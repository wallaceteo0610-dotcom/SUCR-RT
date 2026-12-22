// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.ui.panels;

import com.university.sucr.core.Snapshot;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.StudentInfo;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.Theme;
import com.university.sucr.core.Settings;
import com.university.sucr.ui.components.ActivityCard;
import com.university.sucr.ui.components.Icons;
import com.university.sucr.ui.components.ToggleSwitch;
import com.university.sucr.ui.components.AppButton;
import com.university.sucr.ui.components.Card;
import com.university.sucr.ui.components.Fields;
import com.university.sucr.ui.components.Fields.Item;
import com.university.sucr.ui.components.Form;
import com.university.sucr.ui.components.PageHeader;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

/** Trigger the real-time events (cancellation, lecturer away) and create new students. */
public class OperationsPage extends Page {
    private static final String[] WORKFLOW = {
            "The event is submitted to a worker thread.",
            "All students in the affected section are found.",
            "Other sections of the same course are searched.",
            "Capacity, status and timetable clashes are checked.",
            "Eligible students are relocated automatically.",
            "The rest stay in the recovery queue and show on the dashboard."
    };

    private final RegistrationService service;
    private final com.university.sucr.model.Session session;
    private final Consumer<String> notify;

    private final JComboBox<Item> section = Fields.combo();
    private final JTextField studentId = Fields.textField("", 12);
    private final JPasswordField studentPassword = new JPasswordField();
    private final JTextField studentName = Fields.textField("", 12);
    private final ActivityCard activity = new ActivityCard("Recovery log");

    public OperationsPage(RegistrationService service, com.university.sucr.model.Session session, Consumer<String> notify) {
        this.service = service;
        this.session = session;
        studentPassword.setFont(Theme.font(13));
        studentPassword.setBorder(new com.university.sucr.ui.components.RoundedBorder(Theme.BORDER, 10, 9, 12));
        this.notify = notify;

        add(new PageHeader("Real-Time Operations", "Simulate events that break a timetable and watch it recover"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.add(eventCard());
        row.add(studentCard());
        center.add(row, BorderLayout.NORTH);
        JPanel lower = new JPanel(new GridBagLayout());
        lower.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        gc.gridx = 0; gc.weightx = 0.45; gc.insets = new Insets(0, 0, 0, 8); lower.add(workflowCard(), gc);
        gc.gridx = 1; gc.weightx = 0.55; gc.insets = new Insets(0, 8, 0, 0); lower.add(activity, gc);
        center.add(lower, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private Card eventCard() {
        Card card = new Card(new BorderLayout(0, 16)).accent(Theme.DANGER);
        card.add(heading("Simulate a real-time event", "Students in the section are moved automatically where possible."), BorderLayout.NORTH);

        AppButton cancel = AppButton.danger("Cancel class & recover").icon(Icons.Glyph.ALERT);
        cancel.addActionListener(e -> {
            String id = Fields.selectedId(section);
            if (id == null) { notify.accept("No active section to act on."); return; }
            service.cancelClass(session, id);
            notify.accept("Cancellation of " + id + " submitted — recovery running.");
        });
        AppButton lecturer = AppButton.warning("Lecturer unavailable").icon(Icons.Glyph.FLAG);
        lecturer.addActionListener(e -> {
            String id = Fields.selectedId(section);
            if (id == null) { notify.accept("No active section to act on."); return; }
            service.lecturerUnavailable(session, id);
            notify.accept("Lecturer-unavailable event for " + id + " submitted — recovery running.");
        });
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(lecturer);

        card.add(top(new Form().field("Class section", section).content(autoRecoveryRow()).action(buttons)), BorderLayout.CENTER);
        return card;
    }

    /** Switch that turns automatic relocation on or off while the system runs. */
    private JPanel autoRecoveryRow() {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 1));
        text.setOpaque(false);
        JLabel t = new JLabel("Automatic relocation");
        t.setFont(Theme.bold(13));
        text.add(t);
        text.add(Fields.muted("Off = affected students stay in the recovery queue"));
        row.add(text, BorderLayout.CENTER);
        row.add(new ToggleSwitch(Settings.autoRecovery()).onChange(Settings::autoRecovery), BorderLayout.EAST);
        return row;
    }

    private Card studentCard() {
        Card card = new Card(new BorderLayout(0, 16)).accent(Theme.PRIMARY);
        card.add(heading("Process new student registration", "Creates a student profile that can then register for classes."), BorderLayout.NORTH);
        AppButton create = AppButton.primary("Create student account").icon(Icons.Glyph.PLUS);
        create.addActionListener(e -> {
            String id = studentId.getText().trim(), name = studentName.getText().trim();
            String error = service.addStudent(session, id, name, new String(studentPassword.getPassword()));
            if (error != null) { notify.accept(error); return; }
            notify.accept("New student " + id + " submitted.");
            studentName.setText("");
            studentPassword.setText("");
        });
        JPanel fields = new JPanel(new GridLayout(1, 2, 12, 0));
        fields.setOpaque(false);
        fields.add(new Form().field("Matric number", studentId));
        fields.add(new Form().field("Student name", studentName));
        card.add(top(new Form().content(fields).field("Starting password (min 6 characters)", studentPassword).action(create)), BorderLayout.CENTER);
        return card;
    }

    private Card workflowCard() {
        Card card = new Card(new BorderLayout(0, 14));
        card.add(Fields.title("Automatic recovery workflow"), BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(WORKFLOW.length, 1, 0, 8));
        grid.setOpaque(false);
        for (int i = 0; i < WORKFLOW.length; i++) grid.add(step(i + 1, WORKFLOW[i]));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(grid, BorderLayout.NORTH);
        card.add(top, BorderLayout.CENTER);
        JLabel note = Fields.muted("<html>One lock guards the shared data, so two requests can never claim the same final seat.</html>");
        card.add(note, BorderLayout.SOUTH);
        return card;
    }

    private static JPanel step(int n, String text) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        JLabel badge = new JLabel(String.valueOf(n), SwingConstants.CENTER) {
            private static final long serialVersionUID = 1L;
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SELECTION);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(Theme.bold(13));
        badge.setForeground(Theme.PRIMARY_DARK);
        badge.setPreferredSize(new Dimension(28, 28));
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(badge, BorderLayout.NORTH);
        JLabel label = new JLabel("<html>" + text + "</html>");
        label.setFont(Theme.font(13));
        p.add(left, BorderLayout.WEST);
        p.add(label, BorderLayout.CENTER);
        return p;
    }

    private static JPanel heading(String title, String hint) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 3));
        p.setOpaque(false);
        p.add(Fields.title(title));
        p.add(Fields.muted(hint));
        return p;
    }

    @Override public void refresh(Snapshot s) {
        activity.show(s.events());
        List<Item> items = s.sections().stream()
                .filter(sec -> sec.status() != com.university.sucr.model.SectionStatus.CANCELLED
                        && sec.status() != com.university.sucr.model.SectionStatus.LECTURER_UNAVAILABLE)
                .map(sec -> new Item(sec.id(), sec.id() + " — " + sec.lecturer() + " · " + sec.day().substring(0, 3)
                        + " " + sec.time() + " (" + sec.enrolled() + " enrolled)"))
                .toList();
        Fields.refill(section, items);

        // keep the suggested ID free: if it was just taken, move to the next number
        String typed = studentId.getText().trim();
        if (s.students().stream().map(StudentInfo::id).anyMatch(typed::equals)) {
            int max = s.students().stream().map(StudentInfo::id)
                    .filter(id -> id.matches("S\\d+")).mapToInt(id -> Integer.parseInt(id.substring(1))).max().orElse(1000);
            studentId.setText("S" + (max + 1));
        }
    }
}
