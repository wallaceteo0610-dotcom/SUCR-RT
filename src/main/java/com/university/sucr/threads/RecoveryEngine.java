// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.threads;

import com.university.sucr.core.EventLog;
import com.university.sucr.core.Notice;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.Settings;
import com.university.sucr.core.SharedData;
import com.university.sucr.model.Section;
import com.university.sucr.model.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * SECTION 5 - AUTOMATIC TIMETABLE RECOVERY.
 *
 * <p>Not a thread of its own: it is the logic that {@link ClassMonitorProcessor} runs on its
 * worker thread, <b>while already holding the shared lock</b>. For each affected student it
 * looks for another section of the same course that is active, has a free seat and does not
 * clash with the student's timetable. Students with no such section are left in the
 * recovery queue.
 */
public final class RecoveryEngine {
    private final SharedData data;
    private final EventLog log;
    private final NoticeBus notices;

    public RecoveryEngine(SharedData data, EventLog log, NoticeBus notices) {
        this.data = data;
        this.log = log;
        this.notices = notices;
    }

    /** Caller must hold {@code data.lock()}. */
    void recover(Section affected, String reason) {
        int waiting = affected.waitlistSize();
        if (waiting > 0) {
            for (String w : affected.waitlist())
                notices.publish(Notice.of("system", w, Notice.Kind.WARNING, "Waiting list closed",
                        affected.id() + " was " + reason + ", so its waiting list was closed."));
            affected.clearWaitlist();
            log.warning("Waiting list of " + affected.id() + " closed: " + waiting + " waiting student(s) released.");
        }
        List<String> affectedIds = new ArrayList<>(affected.studentIds());
        affected.clearStudents();
        for (String id : affectedIds) {
            Student st = data.student(id);
            if (st != null) st.removeSection(affected.id());
        }

        int moved = 0;
        boolean auto = Settings.autoRecovery();
        if (!auto && !affectedIds.isEmpty()) {
            log.warning("AUTO-RECOVERY IS OFF: " + affectedIds.size() + " student(s) of " + affected.id()
                    + " were not relocated and need manual action.");
        }
        for (String id : affectedIds) {
            Student st = data.student(id);
            if (st != null && !auto) {
                notices.publish(Notice.of("system", id, Notice.Kind.ERROR, "Class cancelled",
                        affected.id() + " was " + reason + ". Please add another " + affected.courseCode() + " section."));
            }
            if (st == null || !auto) continue;
            Section alternative = findAlternative(st, affected);
            if (alternative != null) {
                alternative.addStudent(id);
                st.addSection(alternative.id());
                moved++;
                log.success("AUTO-RELOCATION: " + id + " moved from " + affected.id()
                        + " to " + alternative.id() + ".");
                notices.publish(Notice.of("system", id, Notice.Kind.INFO, "Class changed",
                        affected.id() + " was " + reason + ". You were moved to " + alternative.id()
                        + " (" + alternative.day() + " " + alternative.time() + ")."));
            } else {
                log.warning("RECOVERY QUEUE: " + id + " has no suitable alternative for "
                        + affected.courseCode() + ".");
                notices.publish(Notice.of("system", id, Notice.Kind.ERROR, "Class cancelled",
                        affected.id() + " was " + reason + " and no other " + affected.courseCode()
                                + " section fits your timetable. Please add another course."));
            }
        }
        log.info("Recovery completed for " + affected.id() + ": " + moved + "/" + affectedIds.size()
                + " relocated (" + reason + ").");
    }

    /** Best fit: the eligible section with the fewest free seats, to keep other sections open. */
    private Section findAlternative(Student st, Section old) {
        return data.liveSections().stream()
                .filter(s -> !s.id().equals(old.id()) && s.courseCode().equals(old.courseCode()))
                .filter(s -> s.isActive() && s.seats() > 0)
                .filter(s -> !data.clashes(st, s))
                .min(Comparator.comparingInt(Section::seats))
                .orElse(null);
    }
}
