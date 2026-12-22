// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.service;

import com.university.sucr.core.EventLog;
import com.university.sucr.core.SharedData;
import com.university.sucr.model.Section;
import com.university.sucr.model.Staff;
import com.university.sucr.model.Student;

/**
 * Sample accounts, courses and enrolments (Sunday-Thursday only).
 * Demo logins: students use password {@value #STUDENT_PASSWORD}, staff use {@value #STAFF_PASSWORD}.
 * These are for the coursework demo only.
 */
final class SeedData {
    private SeedData() {}

    static final String STUDENT_PASSWORD = "pass1234";
    static final String STAFF_PASSWORD = "staff1234";

    static void load(SharedData data, EventLog log) {
        String[][] students = {
                {"308268", "Muhammad Qayyum"}, {"307381", "Muhammad Lutfir"}, {"307193", "Muhammad Alif"},
                {"304586", "Muhammad Danial"}, {"304977", "Wallace Teo"},
                {"308001", "Aina Rahman"}, {"308002", "Daniel Tan"}, {"308003", "Sofia Lee"}};
        for (String[] s : students) data.addStudent(new Student(s[0], s[1], STUDENT_PASSWORD));

        data.addStaff(new Staff("ST1001", "Puan Aisyah", "Registrar", STAFF_PASSWORD));
        data.addStaff(new Staff("ST1002", "Dr. Lim", "Lecturer", STAFF_PASSWORD));

        data.addSection(new Section("CS101-A", "CS101", "Programming Fundamentals", "Dr. Lim",    "Sunday",    "09:00", "11:00", 3));
        data.addSection(new Section("CS101-B", "CS101", "Programming Fundamentals", "Dr. Nadia",  "Tuesday",   "10:00", "12:00", 4));
        data.addSection(new Section("CS102-A", "CS102", "Data Structures",          "Dr. Wong",   "Monday",    "09:00", "11:00", 3));
        data.addSection(new Section("CS102-B", "CS102", "Data Structures",          "Dr. Farah",  "Wednesday", "13:00", "15:00", 3));
        data.addSection(new Section("MA101-A", "MA101", "Discrete Mathematics",     "Dr. Kumar",  "Sunday",    "10:00", "12:00", 4));
        data.addSection(new Section("MA101-B", "MA101", "Discrete Mathematics",     "Dr. Lee",    "Thursday",  "09:00", "11:00", 4));
        data.addSection(new Section("EN101-A", "EN101", "Academic English",         "Pn. Aisyah", "Monday",    "14:00", "16:00", 5));
        data.addSection(new Section("NW201-A", "NW201", "Computer Networks",        "Dr. Tan",    "Tuesday",   "14:00", "16:00", 4));
        data.addSection(new Section("DB201-A", "DB201", "Database Systems",         "Dr. Rahim",  "Wednesday", "09:00", "11:00", 4));

        String[][] enrol = {
                {"308268", "CS101-A"}, {"308268", "EN101-A"},
                {"307381", "CS101-A"}, {"307381", "CS102-A"},
                {"307193", "CS101-A"},
                {"304586", "CS102-A"}, {"304586", "MA101-B"},
                {"304977", "MA101-A"}, {"304977", "CS102-A"},
                {"308001", "CS101-B"}, {"308001", "DB201-A"},
                {"308002", "MA101-A"}, {"308002", "NW201-A"}};
        for (String[] e : enrol) data.tryEnroll(e[0], e[1]);

        log.info("System initialized with sample accounts and classes (school week: Sunday-Thursday).");
    }
}
