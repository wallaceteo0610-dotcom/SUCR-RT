// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.student;

import com.university.sucr.model.Session;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.AppShell;
import com.university.sucr.ui.components.Icons.Glyph;
import com.university.sucr.ui.panels.Page;
import com.university.sucr.ui.panels.StatusBar;

/** Builds the student portal: Home, Add/Drop Courses, My Timetable. */
public final class StudentApp {
    private StudentApp() {}

    public static AppShell build(RegistrationService service, Session session, StatusBar status, Runnable onLogout) {
        AppShell[] shell = new AppShell[1];
        StudentTimetablePage timetable = new StudentTimetablePage(session, status::show);
        Page[] pages = {
                new StudentHomePage(service, session, () -> shell[0].navigate(1), () -> shell[0].navigate(2)),
                new CoursesPage(service, session, status::show, () -> { shell[0].navigate(2); timetable.generate(); }),
                timetable};
        shell[0] = new AppShell(service, session, status,
                new String[]{"Home", "Add / Drop Courses", "My Timetable"},
                new Glyph[]{Glyph.GRID, Glyph.PLUS, Glyph.CALENDAR}, pages, onLogout);
        return shell[0];
    }
}
