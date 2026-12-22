// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.threads;

import com.university.sucr.core.EnrollCheck;
import com.university.sucr.core.EnrollResult;
import com.university.sucr.core.EventLog;
import com.university.sucr.core.Notice;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.SharedData;
import com.university.sucr.model.Student;

/**
 * SECTION 1 - COURSE REGISTRATION.
 *
 * <p>Many students can click "register" at once. The check and the enrolment happen together
 * inside the lock (see {@link SharedData#enroll}), so two requests can never take the same last
 * seat and a clashing class is never processed. A clash produces a notice naming both courses and
 * the overlapping time. If the section is simply full, the student joins its waiting list.
 */
public final class RegistrationProcessor extends TaskProcessor {

    public RegistrationProcessor(SharedData data, EventLog log, NoticeBus notices, WorkerPool pool, Runnable onChange) {
        super(data, log, notices, pool, onChange);
    }

    /** @param actor who pressed the button (a student ID, a staff ID, or "system") */
    public void submit(String actor, String studentId, String sectionId) {
        execute("Register " + studentId + " \u2192 " + sectionId, () -> {
            EnrollCheck c = data.enroll(studentId, sectionId);
            EnrollResult result = c.result();
            if (result.ok()) {
                Student st = data.student(studentId);
                log.success("Registered " + st.name() + " in " + sectionId + ".");
                notices.publish(Notice.of(actor, studentId, Notice.Kind.SUCCESS, "Course added",
                        sectionId + " (" + c.target().courseName() + ") is now on your list."));
            } else if (c.isClash()) {
                log.warning("CLASH BLOCKED: " + studentId + " \u2192 " + sectionId + " overlaps " + c.conflict().id()
                        + " (" + c.target().day() + " " + c.target().overlapWith(c.conflict()) + ").");
                notices.publish(Notice.clash(actor, studentId, c.target(), c.conflict()));
            } else if (result == EnrollResult.SECTION_FULL) {
                int position = data.joinWaitlist(studentId, sectionId);
                if (position > 0) {
                    log.info("WAITLISTED: " + studentId + " is #" + position + " in line for " + sectionId + ".");
                    notices.publish(Notice.of(actor, studentId, Notice.Kind.INFO, "You're on the waiting list",
                            sectionId + " is full. You are #" + position + " in line and will be added automatically if a seat opens."));
                } else if (position == 0) {
                    log.warning(studentId + " is already on the waiting list for " + sectionId + ".");
                    notices.publish(Notice.of(actor, studentId, Notice.Kind.WARNING, "Already waiting",
                            "You are already in the queue for " + sectionId + "."));
                } else {
                    reject(actor, studentId, sectionId, result);
                }
            } else {
                reject(actor, studentId, sectionId, result);
            }
        });
    }

    private void reject(String actor, String studentId, String sectionId, EnrollResult result) {
        log.warning("Registration rejected for " + studentId + " \u2192 " + sectionId + ": " + result.message() + ".");
        notices.publish(Notice.of(actor, studentId, Notice.Kind.WARNING, "Could not add " + sectionId,
                capitalise(result.message()) + "."));
    }

    private static String capitalise(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
}
