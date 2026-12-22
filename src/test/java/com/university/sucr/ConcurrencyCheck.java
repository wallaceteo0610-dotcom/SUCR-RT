// PART 1 - Foundation & Shared Data (verification) | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
// Run this class (it has a main method). It verifies: sign-in and lockout, passkey-protected course upload,
// clash blocking with details, the Sunday-Thursday rule, no overbooking, FIFO waiting list, recovery, race, reset.
package com.university.sucr;

import com.university.sucr.service.AuthException;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.core.*;
import com.university.sucr.model.*;
import java.util.*;

public class ConcurrencyCheck {
    static int fails = 0;
    static void check(boolean ok, String what) { System.out.println((ok ? "PASS  " : "FAIL  ") + what); if (!ok) fails++; }
    static SectionInfo sec(RegistrationService s, String id) {
        return s.snapshot().sections().stream().filter(x -> x.id().equals(id)).findFirst().orElse(null);
    }
    static StudentInfo stu(RegistrationService s, String id) {
        return s.snapshot().students().stream().filter(x -> x.id().equals(id)).findFirst().orElse(null);
    }
    static void invariants(RegistrationService svc) {
        Snapshot s = svc.snapshot();
        int a = s.students().stream().mapToInt(x -> x.sectionIds().size()).sum();
        int b = s.sections().stream().mapToInt(SectionInfo::enrolled).sum();
        check(a == b, "student view and section view agree (" + a + " = " + b + ")");
        check(s.sections().stream().allMatch(x -> x.enrolled() <= x.capacity()), "no section over capacity");
        check(s.students().stream().noneMatch(x -> x.waitlistedIds().stream().anyMatch(x.sectionIds()::contains)),
              "nobody is both enrolled and waiting for the same section");
        // no student may hold two overlapping classes, ever
        boolean clean = true;
        for (StudentInfo st : s.students()) {
            List<SectionInfo> mine = s.sections().stream().filter(x -> st.sectionIds().contains(x.id())).toList();
            for (int i = 0; i < mine.size(); i++) for (int j = i + 1; j < mine.size(); j++)
                if (mine.get(i).clashesWith(mine.get(j))) clean = false;
        }
        check(clean, "no student has two overlapping classes");
    }
    static boolean sundayToThursdayOnly(RegistrationService s) {
        return s.snapshot().sections().stream().allMatch(x -> SchoolWeek.isSchoolDay(x.day()));
    }

    public static void main(String[] args) throws Exception {
        Settings.ioDelayMs(20);
        RegistrationService svc = new RegistrationService(() -> {});
        Session staff = svc.loginStaff("ST1001", "staff1234");
        Session wallace = svc.loginStudent("304977", "pass1234");

        // ---- seed + calendar ----
        check(svc.snapshot().students().size() == 8, "8 sample students (5 team members + 3)");
        check(sundayToThursdayOnly(svc), "every seeded class is on Sunday-Thursday");
        check(SchoolWeek.isHoliday("Friday") && SchoolWeek.isHoliday("Saturday") && !SchoolWeek.isSchoolDay("Friday"), "Friday & Saturday are holidays");
        invariants(svc);

        // ---- sign-in ----
        check(wallace.id().equals("304977") && wallace.isStudent(), "student logs in with matric number + password");
        check(staff.isStaff(), "staff logs in with staff ID + password");
        try { svc.loginStudent("308003", "wrong"); check(false, "wrong password rejected"); }
        catch (AuthException e) { check(e.reason() == AuthException.Reason.INVALID && e.attemptsLeft() == 2, "wrong password rejected, 2 tries left"); }
        try { svc.loginStudent("999999", "pass1234"); check(false, "unknown matric rejected"); }
        catch (AuthException e) { check(e.reason() == AuthException.Reason.INVALID, "unknown matric gives the same answer as a wrong password"); }
        try { svc.loginStudent("308003", "wrong"); } catch (AuthException ignored) {}
        try { svc.loginStudent("308003", "wrong"); check(false, "third wrong try locks"); }
        catch (AuthException e) { check(e.reason() == AuthException.Reason.LOCKED, "3 wrong tries lock the account"); }
        try { svc.loginStudent("308003", "pass1234"); check(false, "locked even with right password"); }
        catch (AuthException e) { check(e.reason() == AuthException.Reason.LOCKED, "correct password is refused while locked"); }
        try { svc.loginStaff("304977", "pass1234"); check(false, "student ID cannot open staff portal"); }
        catch (AuthException e) { check(true, "a student ID cannot open the staff portal"); }

        // ---- clash: blocked, explained, never processed ----
        EnrollCheck c = svc.preview("304977", "CS101-A");   // CS101-A is also FULL, but the clash must win
        check(c.result() == EnrollResult.TIMETABLE_CLASH && c.isClash(), "clash is reported before 'full'");
        check(c.target().courseCode().equals("CS101") && c.conflict().courseCode().equals("MA101"), "clash names both courses (CS101 vs MA101)");
        check(c.target().overlapWith(c.conflict()).equals("10:00 - 11:00") && c.target().day().equals("Sunday"), "clash shows the overlapping time 10:00 - 11:00 on Sunday");
        svc.register(wallace, "304977", "CS101-A");
        Thread.sleep(400);
        check(!stu(svc, "304977").sectionIds().contains("CS101-A") && stu(svc, "304977").waitlistedIds().isEmpty(),
              "clashing course is not enrolled and not waitlisted");
        check(svc.notices().inbox("304977").stream().anyMatch(n -> n.kind() == Notice.Kind.CLASH && n.message().contains("CS101") && n.message().contains("MA101")),
              "a CLASH notice with both course codes was sent");
        check(svc.preview("304977", "EN101-A").ok(), "a non-clashing course is allowed");
        svc.register(wallace, "304977", "EN101-A");
        Thread.sleep(400);
        check(stu(svc, "304977").sectionIds().contains("EN101-A"), "non-clashing course is added");
        check(!svc.register(wallace, "308001", "EN101-A"), "a student cannot change someone else's timetable");
        svc.register(staff, "308003", "EN101-A");
        Thread.sleep(400);
        check(stu(svc, "308003").sectionIds().contains("EN101-A"), "staff can add a course for a student by matric number");
        svc.drop(staff, "308003", "EN101-A");
        Thread.sleep(400);
        check(!stu(svc, "308003").sectionIds().contains("EN101-A"), "staff can drop a course for a student");
        invariants(svc);

        // ---- course upload + passkey ----
        CourseDraft ok = new CourseDraft("cs301", "Operating Systems", "a", "Dr. Zed", "Thursday", "14:00", "16:00", "20");
        try { svc.uploadCourse(staff, "WRONG", ok); check(false, "wrong passkey blocks upload"); }
        catch (AuthException e) { check(e.reason() == AuthException.Reason.INVALID, "wrong passkey blocks the upload"); }
        check(sec(svc, "CS301-A") == null, "nothing was uploaded after a wrong passkey");
        try { svc.uploadCourse(wallace, "304977", ok); check(false, "student cannot upload"); }
        catch (AuthException e) { check(true, "a student cannot upload courses"); }
        try {
            check(svc.uploadCourse(staff, "st1001", ok) == null, "correct passkey (own staff ID) accepts a valid course");
            Thread.sleep(400);
            check(sec(svc, "CS301-A") != null && sec(svc, "CS301-A").capacity() == 20, "course CS301-A now exists");
            String fri = svc.uploadCourse(staff, "ST1001", new CourseDraft("CS302", "Networks Lab", "A", "Dr. Zed", "Friday", "10:00", "12:00", "20"));
            check(fri != null && fri.toLowerCase().contains("holiday"), "Friday upload refused: " + fri);
            check(svc.uploadCourse(staff, "ST1001", new CourseDraft("cs", "x", "A", "", "Monday", "09:00", "11:00", "0")) != null, "invalid course data refused");
            check(svc.uploadCourse(staff, "ST1001", new CourseDraft("CS303", "Late Night", "A", "Dr. Zed", "Monday", "17:00", "19:00", "20")) != null, "class after 18:00 refused");
            svc.uploadCourse(staff, "ST1001", new CourseDraft("CS304", "Clash Lecturer", "A", "Dr. Zed", "Thursday", "15:00", "17:00", "20"));
            Thread.sleep(400);
            check(sec(svc, "CS304-A") == null, "lecturer cannot be double-booked");
            svc.uploadCourse(staff, "ST1001", new CourseDraft("CS301", "Wrong Name", "B", "Dr. Y", "Monday", "09:00", "11:00", "20"));
            Thread.sleep(400);
            check(sec(svc, "CS301-B") == null, "existing course code must keep its name");
        } catch (AuthException e) { check(false, "unexpected auth failure: " + e.getMessage()); }
        check(sundayToThursdayOnly(svc), "catalogue still has no Friday/Saturday classes");
        invariants(svc);

        // ---- auto-recovery ON: CS101-A cancelled, its students move to CS101-B ----
        svc.reset();
        staff = svc.loginStaff("ST1001", "staff1234");
        svc.cancelClass(staff, "CS101-A");
        Thread.sleep(600);
        check(sec(svc, "CS101-B").enrolled() == 4 && stu(svc, "308268").sectionIds().contains("CS101-B"), "cancel with recovery ON -> students relocated to CS101-B");
        check(svc.notices().inbox("308268").stream().anyMatch(n -> n.title().equals("Class changed")), "relocated student got a notice");
        invariants(svc);

        // ---- auto-recovery OFF ----
        Settings.autoRecovery(false);
        int before = sec(svc, "MA101-B").enrolled();
        svc.cancelClass(staff, "MA101-A");    // Wallace + Daniel
        Thread.sleep(600);
        check(!stu(svc, "304977").sectionIds().contains("MA101-B") && sec(svc, "MA101-B").enrolled() == before, "auto-recovery OFF -> nobody relocated");
        Settings.autoRecovery(true);
        invariants(svc);

        // ---- race: 8 new students, 3 seats ----
        svc.reset();
        staff = svc.loginStaff("ST1001", "staff1234");
        for (int i = 1; i <= 8; i++) check(svc.addStudent(staff, "90000" + i, "Waiter " + i, "secret1") == null, "create student 90000" + i);
        check(svc.addStudent(staff, "12", "Bad", "secret1") != null, "matric number must be 5-10 digits");
        check(svc.addStudent(staff, "900099", "Bad", "123") != null, "password must be at least 6 characters");
        Thread.sleep(500);
        check(svc.loginStudent("900001", "secret1").isStudent(), "a created student can sign in with their own password");
        for (int i = 1; i <= 8; i++) svc.register("90000" + i, "CS102-B");
        Thread.sleep(1200);
        SectionInfo b = sec(svc, "CS102-B");
        check(b.enrolled() == 3 && b.waitlist() == 5, "8 requests for 3 seats -> 3 enrolled, 5 waitlisted (got " + b.enrolled() + "/" + b.waitlist() + ")");
        invariants(svc);
        List<String> enrolled = new ArrayList<>();
        for (StudentInfo st : svc.snapshot().students()) if (st.sectionIds().contains("CS102-B") && st.id().startsWith("90000")) enrolled.add(st.id());
        for (String id : enrolled) svc.drop(id, "CS102-B");
        Thread.sleep(1200);
        b = sec(svc, "CS102-B");
        check(b.enrolled() == 3 && b.waitlist() == 2, "3 drops -> 3 promoted, 2 still waiting (got " + b.enrolled() + "/" + b.waitlist() + ")");
        List<String> joined = new ArrayList<>(), promoted = new ArrayList<>();
        for (LogEntry e : svc.snapshot().events()) {
            if (e.message().startsWith("WAITLISTED: ")) joined.add(e.message().split(" ")[1]);
            if (e.message().startsWith("WAITLIST PROMOTION: ")) promoted.add(e.message().split(" ")[2]);
        }
        check(promoted.equals(joined.subList(0, 3)), "promotion is first-come-first-served " + promoted);
        invariants(svc);

        svc.race("CS101-B", 50);
        Thread.sleep(2500);
        b = sec(svc, "CS101-B");
        check(b.enrolled() == b.capacity(), "race of 50 fills CS101-B exactly (" + b.enrolled() + "/" + b.capacity() + ")");
        invariants(svc);
        svc.reset();
        check(svc.snapshot().students().size() == 8, "reset restores the 8 sample students");
        try { svc.loginStudent("308003", "pass1234"); check(true, "reset also clears lockouts"); } catch (AuthException e) { check(false, "reset clears lockouts"); }

        System.out.println(fails == 0 ? "ALL PASS" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
