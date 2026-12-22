// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.threads;

import com.university.sucr.core.EventLog;
import com.university.sucr.core.Notice;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.SharedData;
import com.university.sucr.model.Student;

/**
 * SECTION 3 - NEW STUDENT PROFILES.
 *
 * <p>Creates a student account with a matric number and a password (stored only as a salted hash).
 * The duplicate-ID check and the insert are one atomic step.
 */
public final class StudentProcessor extends TaskProcessor {

    public StudentProcessor(SharedData data, EventLog log, NoticeBus notices, WorkerPool pool, Runnable onChange) {
        super(data, log, notices, pool, onChange);
    }

    /** @return an error message if the input is unusable (nothing is queued), or null if queued. */
    public String submit(String actor, String rawId, String rawName, String password) {
        String id = rawId == null ? "" : rawId.trim();
        String name = rawName == null ? "" : rawName.trim();
        if (!id.matches("[0-9]{5,10}")) return "Matric number must be 5-10 digits.";
        if (name.length() < 2 || name.length() > 60) return "Name must be 2-60 characters.";
        if (password == null || password.length() < 6) return "Password must be at least 6 characters.";
        execute("New student " + id, () -> {
            if (!data.addStudent(new Student(id, name, password))) {
                log.warning("New student rejected: ID " + id + " already exists.");
                notices.publish(Notice.of(actor, actor, Notice.Kind.ERROR, "Student not created",
                        "Matric number " + id + " already exists."));
            } else {
                log.success("New student created: " + name + " (" + id + ").");
                notices.publish(Notice.of(actor, actor, Notice.Kind.SUCCESS, "Student created",
                        name + " (" + id + ") can now sign in."));
            }
        });
        return null;
    }
}
