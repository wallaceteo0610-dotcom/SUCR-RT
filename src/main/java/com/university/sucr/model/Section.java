// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

import java.time.LocalTime;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Mutable class-section record. NOT thread-safe on its own: it is only modified
 * while the shared lock in {@link com.university.sucr.core.SharedData} is held.
 */
public final class Section {
    private final String id;
    private final String courseCode;
    private final String courseName;
    private final String lecturer;
    private final String day;
    private final LocalTime start;
    private final LocalTime end;
    private final int capacity;
    private final Set<String> studentIds = new LinkedHashSet<>();
    private final Set<String> waitlist = new LinkedHashSet<>();
    private boolean cancelled;
    private boolean lecturerUnavailable;

    public Section(String id, String courseCode, String courseName, String lecturer,
                   String day, String start, String end, int capacity) {
        this.id = id;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.lecturer = lecturer;
        this.day = day;
        this.start = LocalTime.parse(start);
        this.end = LocalTime.parse(end);
        this.capacity = capacity;
    }

    public String id() { return id; }
    public String courseCode() { return courseCode; }
    public String courseName() { return courseName; }
    public String lecturer() { return lecturer; }
    public String day() { return day; }
    public LocalTime start() { return start; }
    public LocalTime end() { return end; }
    public String time() { return start + " - " + end; }
    public int capacity() { return capacity; }
    public Set<String> studentIds() { return Collections.unmodifiableSet(studentIds); }
    public int enrolled() { return studentIds.size(); }
    public int seats() { return Math.max(0, capacity - studentIds.size()); }

    public boolean isCancelled() { return cancelled; }
    public boolean isLecturerUnavailable() { return lecturerUnavailable; }
    /** A section can only accept students while it is neither cancelled nor missing its lecturer. */
    public boolean isActive() { return !cancelled && !lecturerUnavailable; }

    public SectionStatus status() {
        if (cancelled) return SectionStatus.CANCELLED;
        if (lecturerUnavailable) return SectionStatus.LECTURER_UNAVAILABLE;
        return seats() == 0 ? SectionStatus.FULL : SectionStatus.OPEN;
    }

    public void markCancelled() { cancelled = true; }
    public void markLecturerUnavailable() { lecturerUnavailable = true; }
    public void addStudent(String studentId) { studentIds.add(studentId); }
    public boolean removeStudent(String studentId) { return studentIds.remove(studentId); }
    public void clearStudents() { studentIds.clear(); }

    // ---- waiting list (first come, first served) ----
    public java.util.List<String> waitlist() { return java.util.List.copyOf(waitlist); }
    public int waitlistSize() { return waitlist.size(); }
    public boolean isWaiting(String studentId) { return waitlist.contains(studentId); }
    /** @return the student's 1-based position, or 0 if they were already waiting. */
    public int addToWaitlist(String studentId) {
        if (!waitlist.add(studentId)) return 0;
        return waitlist.size();
    }
    public boolean removeFromWaitlist(String studentId) { return waitlist.remove(studentId); }
    public void clearWaitlist() { waitlist.clear(); }

    /** True when both sections meet on the same day at overlapping times. */
    public boolean clashesWith(Section other) {
        return day.equals(other.day) && start.isBefore(other.end) && other.start.isBefore(end);
    }
}
