// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.threads;

import com.university.sucr.core.CourseValidator;
import com.university.sucr.core.EventLog;
import com.university.sucr.core.Notice;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.SharedData;
import com.university.sucr.model.CourseDraft;
import com.university.sucr.model.Section;

/**
 * SECTION 7 - COURSE CATALOGUE UPLOAD.
 *
 * <p>Staff add new course sections. The passkey was already checked by the service; here the
 * draft is validated again and inserted atomically, so two staff members uploading the same
 * section, or one lecturer being double-booked, cannot both succeed.
 */
public final class CatalogProcessor extends TaskProcessor {

    public CatalogProcessor(SharedData data, EventLog log, NoticeBus notices, WorkerPool pool, Runnable onChange) {
        super(data, log, notices, pool, onChange);
    }

    public void submit(String staffId, CourseDraft d) {
        String code = d.code().trim().toUpperCase();
        String section = d.section().trim().toUpperCase();
        String id = code + "-" + section;
        execute("Upload " + id, () -> {
            String error = CourseValidator.validate(d);
            if (error == null) {
                error = data.tryAddSection(new Section(id, code, d.name().trim(), d.lecturer().trim(), d.day().trim(),
                        d.start().trim(), d.end().trim(), Integer.parseInt(d.capacity().trim())));
            }
            if (error == null) {
                log.success("COURSE UPLOADED: " + id + " by " + staffId + ".");
                notices.publish(Notice.of(staffId, staffId, Notice.Kind.SUCCESS, "Course published",
                        id + " (" + d.name().trim() + ") is now open for registration."));
            } else {
                log.warning("Course upload rejected (" + id + "): " + error);
                notices.publish(Notice.of(staffId, staffId, Notice.Kind.ERROR, "Upload rejected", error));
            }
        });
    }
}
