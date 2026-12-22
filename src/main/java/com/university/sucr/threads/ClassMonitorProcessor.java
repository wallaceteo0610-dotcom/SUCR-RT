// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.threads;

import com.university.sucr.core.EventLog;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.SharedData;
import com.university.sucr.model.Section;

/**
 * SECTION 4 - REAL-TIME CLASS MONITORING.
 *
 * <p>Detects the two events that break a timetable - a cancelled class and an unavailable
 * lecturer - flags the section, and hands the affected students to the
 * {@link RecoveryEngine}. Flagging and recovery happen in the same lock hold, so no new
 * student can sneak into the section half-way through.
 */
public final class ClassMonitorProcessor extends TaskProcessor {
    private final RecoveryEngine recovery;

    public ClassMonitorProcessor(SharedData data, EventLog log, NoticeBus notices, WorkerPool pool,
                                 RecoveryEngine recovery, Runnable onChange) {
        super(data, log, notices, pool, onChange);
        this.recovery = recovery;
    }

    public void cancelClass(String sectionId) {
        execute("Cancel " + sectionId, () -> {
            Section s = data.section(sectionId);
            if (s == null) {
                log.warning("Cancellation failed: section " + sectionId + " not found.");
            } else if (s.isCancelled()) {
                log.info("Section " + sectionId + " is already cancelled.");
            } else {
                s.markCancelled();
                log.alert("CANCELLATION DETECTED: " + sectionId + " (" + s.courseCode() + ").");
                recovery.recover(s, "class cancellation");
            }
        });
    }

    public void lecturerUnavailable(String sectionId) {
        execute("Lecturer away " + sectionId, () -> {
            Section s = data.section(sectionId);
            if (s == null) {
                log.warning("Lecturer update failed: section " + sectionId + " not found.");
            } else if (s.isLecturerUnavailable()) {
                log.info("Lecturer for " + sectionId + " is already marked unavailable.");
            } else {
                s.markLecturerUnavailable();
                log.alert("LECTURER UNAVAILABLE: " + s.lecturer() + " for " + sectionId + ".");
                recovery.recover(s, "lecturer unavailable");
            }
        });
    }
}
