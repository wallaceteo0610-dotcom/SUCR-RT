// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.threads;

import com.university.sucr.core.EventLog;
import com.university.sucr.core.Notice;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.SharedData;

/**
 * SECTION 2 - CLASS DROPPING.
 *
 * <p>Removes a student from a section (or from its waiting list). When a real seat is freed,
 * the {@link WaitlistPromoter} immediately offers it to the first person waiting, inside the
 * same lock hold, so nobody can grab the seat in between.
 */
public final class DropProcessor extends TaskProcessor {
    private final WaitlistPromoter promoter;

    public DropProcessor(SharedData data, EventLog log, NoticeBus notices, WorkerPool pool,
                         WaitlistPromoter promoter, Runnable onChange) {
        super(data, log, notices, pool, onChange);
        this.promoter = promoter;
    }

    public void submit(String actor, String studentId, String sectionId) {
        execute("Drop " + studentId + " \u2190 " + sectionId, () -> {
            if (data.unenroll(studentId, sectionId)) {
                log.info("Drop completed: " + studentId + " removed from " + sectionId + ".");
                notices.publish(Notice.of(actor, studentId, Notice.Kind.INFO, "Course dropped",
                        sectionId + " has been removed from your list."));
                promoter.promote(data.section(sectionId));
            } else if (data.leaveWaitlist(studentId, sectionId)) {
                log.info("Waiting list: " + studentId + " left the queue for " + sectionId + ".");
                notices.publish(Notice.of(actor, studentId, Notice.Kind.INFO, "Left the queue",
                        "You are no longer waiting for " + sectionId + "."));
            } else {
                log.warning("Drop rejected: " + studentId + " is not registered in " + sectionId + ".");
                notices.publish(Notice.of(actor, studentId, Notice.Kind.WARNING, "Nothing to drop",
                        "You are not registered in " + sectionId + "."));
            }
        });
    }
}
