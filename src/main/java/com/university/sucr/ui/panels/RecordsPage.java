// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.panels;

import com.university.sucr.core.Snapshot;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.SectionStatus;
import com.university.sucr.model.StudentInfo;
import com.university.sucr.ui.components.AppButton;
import com.university.sucr.ui.components.Card;
import com.university.sucr.ui.components.DataTable;
import com.university.sucr.ui.components.Fields;
import com.university.sucr.ui.components.Icons;
import com.university.sucr.ui.components.PageHeader;
import com.university.sucr.ui.components.SegmentedControl;
import com.university.sucr.ui.components.StatusCellRenderer;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Full tables of students and class sections, with a status filter and CSV export. */
public class RecordsPage extends Page {
    private static final int STATUS_COLUMN = 9;
    private static final String[] FILTER_LABELS = {"All", "Open", "Full", "Cancelled", "No lecturer"};
    private static final SectionStatus[] FILTER_STATUS = {null, SectionStatus.OPEN, SectionStatus.FULL,
            SectionStatus.CANCELLED, SectionStatus.LECTURER_UNAVAILABLE};

    private final Consumer<String> notify;
    private final DataTable studentTable = new DataTable("Student ID", "Student name", "Registered sections", "Waiting for");
    private final DataTable classTable = new DataTable("Section", "Course", "Course name", "Lecturer", "Day", "Time",
            "Enrolled", "Seats free", "Waitlist", "Status");
    private final TableRowSorter<javax.swing.table.TableModel> sorter;
    private Snapshot latest;

    public RecordsPage(Consumer<String> notify) {
        this.notify = notify;
        add(new PageHeader("Students & Classes", "Current records, updated as worker threads finish"), BorderLayout.NORTH);

        studentTable.setRowHeight(34);
        classTable.setRowHeight(34);
        classTable.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(new StatusCellRenderer());
        int[] widths = {80, 64, 180, 90, 96, 126, 76, 86, 76, 190};
        for (int i = 0; i < widths.length; i++) {
            classTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            classTable.getColumnModel().getColumn(i).setMinWidth(widths[i] - 20);
        }
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        sorter = new TableRowSorter<>(classTable.getModel());
        sorter.setSortable(STATUS_COLUMN, false);
        classTable.setRowSorter(sorter);

        SegmentedControl filter = new SegmentedControl(FILTER_LABELS).onChange(this::applyFilter);
        AppButton export = AppButton.secondary("Export CSV").icon(Icons.Glyph.DOWNLOAD);
        export.addActionListener(e -> exportCsv());

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tools.setOpaque(false);
        tools.add(filter);
        tools.add(export);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 16));
        center.setOpaque(false);
        center.add(tableCard("Students", studentTable, null));
        center.add(tableCard("Class sections", classTable, tools));
        add(center, BorderLayout.CENTER);
    }

    private static Card tableCard(String title, DataTable table, JComponent tools) {
        Card card = new Card(new BorderLayout(0, 10)).padding(14, 18, 18, 18);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Fields.title(title), BorderLayout.WEST);
        if (tools != null) head.add(tools, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        card.add(table.inScrollPane(), BorderLayout.CENTER);
        return card;
    }

    private void applyFilter(int index) {
        SectionStatus wanted = FILTER_STATUS[index];
        sorter.setRowFilter(wanted == null ? null : RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(wanted.label()) + "$", STATUS_COLUMN));
    }

    @Override public void refresh(Snapshot s) {
        latest = s;
        List<Object[]> students = new ArrayList<>();
        for (StudentInfo st : s.students())
            students.add(new Object[]{st.id(), st.name(),
                    st.sectionIds().isEmpty() ? "—" : String.join(", ", st.sectionIds()),
                    st.waitlistedIds().isEmpty() ? "—" : String.join(", ", st.waitlistedIds())});
        studentTable.setRows(students);

        List<Object[]> classes = new ArrayList<>();
        for (SectionInfo c : s.sections())
            classes.add(new Object[]{c.id(), c.courseCode(), c.courseName(), c.lecturer(), c.day(), c.time(),
                    c.enrolled() + " / " + c.capacity(), c.acceptsWaitlist() ? String.valueOf(c.seats()) : "—",
                    c.waitlist() == 0 ? "—" : String.valueOf(c.waitlist()), c.status()});
        classTable.setRows(classes);
    }

    // ---- CSV export --------------------------------------------------------------

    private void exportCsv() {
        if (latest == null) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a folder for students.csv and classes.csv");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path dir = chooser.getSelectedFile().toPath();
        try {
            List<String> students = new ArrayList<>(List.of("student_id,name,registered_sections,waiting_for"));
            for (StudentInfo st : latest.students())
                students.add(csv(st.id(), st.name(), String.join(" ", st.sectionIds()), String.join(" ", st.waitlistedIds())));
            List<String> classes = new ArrayList<>(List.of("section,course,course_name,lecturer,day,time,enrolled,capacity,waitlist,status"));
            for (SectionInfo c : latest.sections())
                classes.add(csv(c.id(), c.courseCode(), c.courseName(), c.lecturer(), c.day(), c.time(),
                        String.valueOf(c.enrolled()), String.valueOf(c.capacity()), String.valueOf(c.waitlist()), c.status().label()));
            Files.write(dir.resolve("students.csv"), students, StandardCharsets.UTF_8);
            Files.write(dir.resolve("classes.csv"), classes, StandardCharsets.UTF_8);
            notify.accept("Exported students.csv and classes.csv to " + dir);
        } catch (IOException ex) {
            notify.accept("Export failed: " + ex.getMessage());
        }
    }

    private static String csv(String... cells) {
        return java.util.Arrays.stream(cells).map(c -> "\"" + c.replace("\"", "\"\"") + "\"").collect(Collectors.joining(","));
    }
}
