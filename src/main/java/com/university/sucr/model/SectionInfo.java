// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

/** Immutable copy of a {@link Section}, safe to hand to the UI thread. */
public record SectionInfo(String id, String courseCode, String courseName, String lecturer,
                          String day, String time, int capacity, int enrolled, int seats, int waitlist,
                          SectionStatus status, int startMinutes, int endMinutes) {

    public static SectionInfo from(Section s) {
        return new SectionInfo(s.id(), s.courseCode(), s.courseName(), s.lecturer(), s.day(), s.time(),
                s.capacity(), s.enrolled(), s.seats(), s.waitlistSize(), s.status(),
                s.start().getHour() * 60 + s.start().getMinute(), s.end().getHour() * 60 + s.end().getMinute());
    }

    public boolean clashesWith(SectionInfo o) {
        return day.equals(o.day) && startMinutes < o.endMinutes && o.startMinutes < endMinutes;
    }

    /** The exact overlapping window, e.g. "10:00 - 11:00", or "" if none. */
    public String overlapWith(SectionInfo o) {
        if (!clashesWith(o)) return "";
        return fmt(Math.max(startMinutes, o.startMinutes)) + " - " + fmt(Math.min(endMinutes, o.endMinutes));
    }

    public static String fmt(int minutes) { return String.format("%02d:%02d", minutes / 60, minutes % 60); }


    public boolean acceptsStudents() {
        return status == SectionStatus.OPEN;
    }

    /** Full sections still take waiting-list requests; cancelled ones do not. */
    public boolean acceptsWaitlist() {
        return status == SectionStatus.OPEN || status == SectionStatus.FULL;
    }
}
