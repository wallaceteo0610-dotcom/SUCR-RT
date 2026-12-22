// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.service;

import com.university.sucr.core.CourseValidator;
import com.university.sucr.core.EnrollCheck;
import com.university.sucr.core.EventLog;
import com.university.sucr.core.Notice;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.SharedData;
import com.university.sucr.core.Snapshot;
import com.university.sucr.model.CourseDraft;
import com.university.sucr.model.Session;
import com.university.sucr.model.StudentInfo;
import com.university.sucr.threads.CatalogProcessor;
import com.university.sucr.threads.ClassMonitorProcessor;
import com.university.sucr.threads.DropProcessor;
import com.university.sucr.threads.RecoveryEngine;
import com.university.sucr.threads.RegistrationProcessor;
import com.university.sucr.threads.StudentProcessor;
import com.university.sucr.threads.WaitlistPromoter;
import com.university.sucr.threads.WorkerPool;
import com.university.sucr.threads.WorkerState;

import java.util.List;

/**
 * The single entry point the UI uses. It wires the shared data to the thread sections and
 * contains no Swing code and no locking of its own.
 *
 * <p>{@code onChange} is called from a worker thread whenever data changed; the UI is
 * responsible for hopping to the Event Dispatch Thread.
 */
public final class RegistrationService {
    private final SharedData data = new SharedData();
    private final java.util.concurrent.atomic.AtomicInteger raceCounter = new java.util.concurrent.atomic.AtomicInteger();
    private final Runnable onChange;
    private final EventLog log = new EventLog();
    private final WorkerPool pool = new WorkerPool();
    private final NoticeBus notices = new NoticeBus();
    private final AuthService auth = new AuthService(data);

    private final RegistrationProcessor registration;
    private final DropProcessor drop;
    private final StudentProcessor students;
    private final ClassMonitorProcessor monitor;
    private final CatalogProcessor catalog;

    public RegistrationService(Runnable onChange) {
        this.onChange = onChange;
        RecoveryEngine recovery = new RecoveryEngine(data, log, notices);
        WaitlistPromoter promoter = new WaitlistPromoter(data, log, notices);
        this.registration = new RegistrationProcessor(data, log, notices, pool, onChange);
        this.drop = new DropProcessor(data, log, notices, pool, promoter, onChange);
        this.students = new StudentProcessor(data, log, notices, pool, onChange);
        this.monitor = new ClassMonitorProcessor(data, log, notices, pool, recovery, onChange);
        this.catalog = new CatalogProcessor(data, log, notices, pool, onChange);
        SeedData.load(data, log);
    }

    // ---- sign-in -----------------------------------------------------------------
    public Session loginStudent(String matric, String password) throws AuthException { return auth.loginStudent(matric, password); }
    public Session loginStaff(String staffId, String password) throws AuthException { return auth.loginStaff(staffId, password); }

    // ---- requests (each one runs on a worker thread) -----------------------------
    // Student sessions may only change their OWN timetable; staff may change anyone's.
    public boolean register(Session who, String studentId, String sectionId) {
        if (!allowed(who, studentId)) return false;
        registration.submit(who.id(), studentId, sectionId);
        return true;
    }
    public boolean drop(Session who, String studentId, String sectionId) {
        if (!allowed(who, studentId)) return false;
        drop.submit(who.id(), studentId, sectionId);
        return true;
    }
    private static boolean allowed(Session who, String studentId) {
        return who != null && (who.isStaff() || who.id().equals(studentId));
    }

    /** Instant, read-only clash check so the UI can warn before anything is submitted. */
    public EnrollCheck preview(String studentId, String sectionId) { return data.check(studentId, sectionId); }

    /**
     * Staff-only. The passkey (the staff member's own ID) is checked first; then the draft is validated.
     * @return a validation message if the course was NOT queued, or null if it was queued for upload
     */
    public String uploadCourse(Session who, String passkey, CourseDraft draft) throws AuthException {
        auth.verifyPasskey(who, passkey);
        String error = CourseValidator.validate(draft);
        if (error != null) return error;
        catalog.submit(who.id(), draft);
        return null;
    }

    /** Staff-only: create a student account. @return an error message, or null if queued. */
    public String addStudent(Session who, String id, String name, String password) {
        if (who == null || !who.isStaff()) return "Staff only.";
        return students.submit(who.id(), id, name, password);
    }

    public StudentInfo findStudent(String matric) { return matric == null ? null : data.studentInfo(matric.trim()); }
    public NoticeBus notices() { return notices; }

    // legacy / system-level entry points (used by tests and the race simulation)
    public void register(String studentId, String sectionId) { registration.submit("system", studentId, sectionId); }
    public void drop(String studentId, String sectionId)     { drop.submit("system", studentId, sectionId); }
    public void cancelClass(Session who, String sectionId) { if (who != null && who.isStaff()) monitor.cancelClass(sectionId); }
    public void lecturerUnavailable(Session who, String sectionId) { if (who != null && who.isStaff()) monitor.lecturerUnavailable(sectionId); }
    public void cancelClass(String sectionId)                { monitor.cancelClass(sectionId); }
    public void lecturerUnavailable(String sectionId)        { monitor.lecturerUnavailable(sectionId); }

    /**
     * Race simulation: {@code count} brand-new students all try to register for the same section at
     * once. The students are created instantly; the registrations then compete on the worker pool.
     */
    public void race(String sectionId, int count) {
        int first = raceCounter.getAndAdd(count) + 1;
        log.info("RACE START: " + count + " students → " + sectionId + ".");
        for (int i = 0; i < count; i++) {
            String id = "R" + (first + i);
            data.addStudent(new com.university.sucr.model.Student(id, "Racer " + (first + i)));
            registration.submit("system", id, sectionId);
        }
        onChange.run();
    }

    /** Wipes everything and reloads the sample data. */
    public void reset() {
        synchronized (data.lock()) {
            data.clearAll();
            log.clear();
            notices.clear();
            auth.reset();
            raceCounter.set(0);
            SeedData.load(data, log);
        }
        onChange.run();
    }

    // ---- read-only views ---------------------------------------------------------
    public Snapshot snapshot() { return data.snapshot(log.entries()); }

    public List<WorkerState> workers() { return pool.workers(); }
    public int activeWorkers()         { return pool.activeCount(); }
    public int queuedTasks()           { return pool.queuedCount(); }
    public long completedTasks()       { return pool.completedCount(); }

    public void shutdown() { pool.shutdown(); }
}
