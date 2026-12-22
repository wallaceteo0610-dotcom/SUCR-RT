// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.core;

import com.university.sucr.model.SectionInfo;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** A message for one person (shown as a toast and kept in their inbox). */
public record Notice(LocalTime time, String actor, String recipient, Kind kind, String title, String message,
                     SectionInfo target, SectionInfo conflict) {
    public enum Kind { SUCCESS, INFO, WARNING, CLASH, ERROR }

    public static Notice of(String actor, String recipient, Kind kind, String title, String message) {
        return new Notice(LocalTime.now().truncatedTo(ChronoUnit.SECONDS), actor, recipient, kind, title, message, null, null);
    }

    public static Notice clash(String actor, String recipient, SectionInfo target, SectionInfo conflict) {
        return new Notice(LocalTime.now().truncatedTo(ChronoUnit.SECONDS), actor, recipient, Kind.CLASH,
                "Timetable clash",
                target.courseCode() + " (" + target.id() + ") clashes with " + conflict.courseCode()
                        + " (" + conflict.id() + ") on " + target.day() + ", overlap " + target.overlapWith(conflict) + ".",
                target, conflict);
    }

    public boolean concerns(String userId) { return userId != null && (userId.equals(recipient) || userId.equals(actor)); }
}
