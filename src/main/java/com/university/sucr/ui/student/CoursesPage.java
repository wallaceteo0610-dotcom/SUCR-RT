// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.ui.student;

import com.university.sucr.core.Snapshot;
import com.university.sucr.model.Session;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.components.PageHeader;
import com.university.sucr.ui.panels.Page;

import java.awt.*;
import java.util.function.Consumer;

/** Student add/drop screen. A student can only ever touch their own timetable. */
public class CoursesPage extends Page {
    private final CourseManager manager;

    public CoursesPage(RegistrationService service, Session session, Consumer<String> notify, Runnable onFinish) {
        add(new PageHeader("Add / Drop Courses", "Pick a course, press add. Clashes are caught before they happen."), BorderLayout.NORTH);
        manager = new CourseManager(service, session, session::id, notify, onFinish);
        add(manager, BorderLayout.CENTER);
    }

    @Override public void refresh(Snapshot s) { manager.refresh(s); }
}
