// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.core;

import com.university.sucr.model.Section;
import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.Staff;
import com.university.sucr.model.Student;
import com.university.sucr.model.StudentInfo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * THE shared resource. All students, sections and enrolments live here and are
 * guarded by a single lock.
 *
 * <p>Every public method synchronizes on {@link #lock()}. The lock is reentrant, so a
 * worker thread that needs several steps to be atomic (check seat -> enrol, or the whole
 * recovery) simply wraps them in {@code synchronized (data.lock()) { ... }}.
 */
public final class SharedData {
    private final Object lock = new Object();
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Section> sections = new LinkedHashMap<>();
    private final Map<String, Staff> staff = new LinkedHashMap<>();

    public Object lock() { return lock; }

    // ---- structure ---------------------------------------------------------------

    public boolean addStudent(Student student) {
        synchronized (lock) {
            return students.putIfAbsent(student.id(), student) == null;
        }
    }

    public void addSection(Section section) {
        synchronized (lock) { sections.put(section.id(), section); }
    }

    public Student student(String id) { synchronized (lock) { return students.get(id); } }
    public Section section(String id) { synchronized (lock) { return sections.get(id); } }
    public boolean hasStudent(String id) { synchronized (lock) { return students.containsKey(id); } }

    /** Live objects: only read or modify them while holding {@link #lock()}. */
    public List<Section> liveSections() { synchronized (lock) { return new ArrayList<>(sections.values()); } }

    // ---- enrolment ---------------------------------------------------------------

    /** Looks at what would happen, without changing anything. */
    public EnrollCheck check(String studentId, String sectionId) {
        synchronized (lock) { return evaluate(studentId, sectionId); }
    }

    /** Atomically validates and performs an enrolment. The seat check and the enrol cannot be split. */
    public EnrollCheck enroll(String studentId, String sectionId) {
        synchronized (lock) {
            EnrollCheck c = evaluate(studentId, sectionId);
            if (c.ok()) {
                students.get(studentId).addSection(sectionId);
                sections.get(sectionId).addStudent(studentId);
            }
            return c;
        }
    }

    public EnrollResult tryEnroll(String studentId, String sectionId) { return enroll(studentId, sectionId).result(); }

    /** Order matters: a clash is reported before "full", so nobody is offered a waiting list for a class they cannot attend. */
    private EnrollCheck evaluate(String studentId, String sectionId) {
        Student st = students.get(studentId);
        Section target = sections.get(sectionId);
        if (st == null) return new EnrollCheck(EnrollResult.UNKNOWN_STUDENT, null, null);
        if (target == null) return new EnrollCheck(EnrollResult.UNKNOWN_SECTION, null, null);
        SectionInfo info = SectionInfo.from(target);
        if (!target.isActive()) return new EnrollCheck(EnrollResult.SECTION_INACTIVE, info, null);
        if (st.isEnrolledIn(sectionId)) return new EnrollCheck(EnrollResult.ALREADY_REGISTERED, info, null);
        Section conflict = firstClash(st, target);
        if (conflict != null) return new EnrollCheck(EnrollResult.TIMETABLE_CLASH, info, SectionInfo.from(conflict));
        if (target.seats() <= 0) return new EnrollCheck(EnrollResult.SECTION_FULL, info, null);
        return new EnrollCheck(EnrollResult.OK, info, null);
    }

    private Section firstClash(Student st, Section target) {
        for (String existingId : st.sectionIds()) {
            Section existing = sections.get(existingId);
            if (existing != null && existing.clashesWith(target)) return existing;
        }
        return null;
    }

    // ---- staff + catalogue -------------------------------------------------------

    public boolean addStaff(Staff s) { synchronized (lock) { return staff.putIfAbsent(s.id(), s) == null; } }
    public Staff staff(String id) { synchronized (lock) { return staff.get(id); } }

    /** Adds a course section if it is consistent with the catalogue. @return an error message, or null on success. */
    public String tryAddSection(Section n) {
        synchronized (lock) {
            if (sections.containsKey(n.id())) return "Section " + n.id() + " already exists.";
            for (Section o : sections.values()) {
                if (o.courseCode().equals(n.courseCode()) && !o.courseName().equalsIgnoreCase(n.courseName()))
                    return n.courseCode() + " is already named \"" + o.courseName() + "\".";
                if (o.isActive() && o.lecturer().equalsIgnoreCase(n.lecturer()) && o.clashesWith(n))
                    return n.lecturer() + " is already teaching " + o.id() + " at that time (" + o.day() + " " + o.time() + ").";
            }
            sections.put(n.id(), n);
            return null;
        }
    }

    public StudentInfo studentInfo(String id) {
        synchronized (lock) {
            Student s = students.get(id);
            if (s == null) return null;
            List<String> waiting = new ArrayList<>();
            for (Section sec : sections.values()) if (sec.isWaiting(id)) waiting.add(sec.id());
            return new StudentInfo(s.id(), s.name(), List.copyOf(s.sectionIds()), waiting);
        }
    }

    public boolean unenroll(String studentId, String sectionId) {
        synchronized (lock) {
            Student st = students.get(studentId);
            Section s = sections.get(sectionId);
            if (st == null || s == null || !st.removeSection(sectionId)) return false;
            s.removeStudent(studentId);
            return true;
        }
    }

    /** True if {@code target} overlaps any class the student already has. */
    public boolean clashes(Student st, Section target) {
        synchronized (lock) {
            for (String existingId : st.sectionIds()) {
                Section existing = sections.get(existingId);
                if (existing != null && existing.clashesWith(target)) return true;
            }
            return false;
        }
    }

    // ---- waiting list --------------------------------------------------------------

    /**
     * Puts a student on a section's waiting list.
     * @return 1-based position, 0 if already waiting, -1 if the student/section is unknown or the section is closed
     */
    public int joinWaitlist(String studentId, String sectionId) {
        synchronized (lock) {
            Student st = students.get(studentId);
            Section s = sections.get(sectionId);
            if (st == null || s == null || !s.isActive() || st.isEnrolledIn(sectionId)) return -1;
            return s.addToWaitlist(studentId);
        }
    }

    public boolean leaveWaitlist(String studentId, String sectionId) {
        synchronized (lock) {
            Section s = sections.get(sectionId);
            return s != null && s.removeFromWaitlist(studentId);
        }
    }

    /** Removes everything (used by "Reset demo data"). */
    public void clearAll() {
        synchronized (lock) {
            students.clear();
            sections.clear();
            staff.clear();
        }
    }

    // ---- read-only views ---------------------------------------------------------

    public Snapshot snapshot(List<LogEntry> events) {
        synchronized (lock) {
            Map<String, List<String>> waiting = new LinkedHashMap<>();
            int waitlisted = 0;
            for (Section s : sections.values()) {
                for (String id : s.waitlist()) {
                    waiting.computeIfAbsent(id, k -> new ArrayList<>()).add(s.id());
                    waitlisted++;
                }
            }
            List<StudentInfo> studentInfos = new ArrayList<>();
            int registrations = 0, withoutClasses = 0;
            for (Student s : students.values()) {
                studentInfos.add(new StudentInfo(s.id(), s.name(), List.copyOf(s.sectionIds()),
                        List.copyOf(waiting.getOrDefault(s.id(), List.of()))));
                registrations += s.sectionIds().size();
                if (s.hasNoClasses()) withoutClasses++;
            }
            List<SectionInfo> sectionInfos = new ArrayList<>();
            int seats = 0, cancelled = 0, unavailable = 0;
            for (Section s : sections.values()) {
                sectionInfos.add(SectionInfo.from(s));
                if (s.isCancelled()) cancelled++;
                if (s.isLecturerUnavailable()) unavailable++;
                if (s.isActive()) seats += s.seats();
            }
            Stats stats = new Stats(students.size(), registrations, seats, sections.size(),
                    cancelled, unavailable, withoutClasses, waitlisted);
            return new Snapshot(studentInfos, sectionInfos, events, stats);
        }
    }
}
