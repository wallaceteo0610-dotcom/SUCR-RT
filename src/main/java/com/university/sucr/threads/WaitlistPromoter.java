// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.threads;

import com.university.sucr.core.EnrollResult;
import com.university.sucr.core.EventLog;
import com.university.sucr.core.Notice;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.SharedData;
import com.university.sucr.model.Section;

/**
 * SECTION 6 - WAITING LIST PROMOTION.
 *
 * <p>Like {@link RecoveryEngine}, this is logic that runs on a worker thread <b>while the caller
 * already holds the shared lock</b>. Whenever a seat is freed (a student drops), the first
 * students on the waiting list are enrolled automatically, in the order they joined.
 * A waiting student who would now clash with their timetable is skipped and removed.
 */
public final class WaitlistPromoter {
    private final SharedData data;
    private final EventLog log;
    private final NoticeBus notices;

    public WaitlistPromoter(SharedData data, EventLog log, NoticeBus notices) {
        this.data = data;
        this.log = log;
        this.notices = notices;
    }

    /** Caller must hold {@code data.lock()}. @return how many students were promoted. */
    int promote(Section section) {
        int promoted = 0;
        for (String studentId : section.waitlist()) {
            if (section.seats() <= 0 || !section.isActive()) break;
            section.removeFromWaitlist(studentId);
            EnrollResult result = data.tryEnroll(studentId, section.id());
            if (result.ok()) {
                promoted++;
                log.success("WAITLIST PROMOTION: " + studentId + " got a seat in " + section.id() + ".");
                notices.publish(Notice.of("system", studentId, Notice.Kind.SUCCESS, "A seat opened up!",
                        "You were moved from the waiting list into " + section.id() + "."));
            } else {
                log.warning("Waitlist skipped " + studentId + " for " + section.id() + ": " + result.message() + ".");
                notices.publish(Notice.of("system", studentId, Notice.Kind.WARNING, "Waiting list skipped",
                        "A seat opened in " + section.id() + " but " + result.message() + ", so you were removed from the queue."));
            }
        }
        return promoted;
    }
}
