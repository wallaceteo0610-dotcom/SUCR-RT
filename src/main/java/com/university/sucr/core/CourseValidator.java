// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.core;

import com.university.sucr.model.CourseDraft;
import com.university.sucr.model.SchoolWeek;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Pure input validation for staff-uploaded courses. Returns the first problem, or null if valid. */
public final class CourseValidator {
    private CourseValidator() {}

    private static final Pattern CODE = Pattern.compile("^[A-Z]{2,4}[0-9]{3,4}$");
    private static final Pattern SECTION = Pattern.compile("^[A-Za-z0-9]{1,3}$");
    private static final LocalTime OPEN = LocalTime.of(8, 0), CLOSE = LocalTime.of(18, 0);

    public static String validate(CourseDraft d) {
        if (d == null) return "Nothing to upload.";
        String code = d.code() == null ? "" : d.code().trim().toUpperCase();
        if (!CODE.matcher(code).matches()) return "Course code must look like CS101 (2-4 capital letters + 3-4 digits).";
        String name = d.name() == null ? "" : d.name().trim();
        if (name.length() < 3 || name.length() > 60) return "Course name must be 3-60 characters.";
        if (d.section() == null || !SECTION.matcher(d.section().trim()).matches()) return "Section label must be 1-3 letters/digits (e.g. A).";
        if (d.lecturer() == null || d.lecturer().trim().length() < 2 || d.lecturer().trim().length() > 40) return "Lecturer name is required (2-40 characters).";
        String day = d.day() == null ? "" : d.day().trim();
        if (SchoolWeek.isHoliday(day)) return day + " is a holiday. Classes run Sunday to Thursday only.";
        if (!SchoolWeek.isSchoolDay(day)) return "Pick a day from Sunday to Thursday.";
        LocalTime s, e;
        try { s = LocalTime.parse(d.start().trim()); e = LocalTime.parse(d.end().trim()); }
        catch (DateTimeParseException | NullPointerException ex) { return "Times must look like 09:00 (24-hour HH:mm)."; }
        if (s.isBefore(OPEN) || e.isAfter(CLOSE)) return "Classes must be between 08:00 and 18:00.";
        if (!e.isAfter(s)) return "End time must be after the start time.";
        if (java.time.Duration.between(s, e).toMinutes() < 30) return "A class must last at least 30 minutes.";
        try {
            int cap = Integer.parseInt(d.capacity().trim());
            if (cap < 1 || cap > 300) return "Capacity must be between 1 and 300.";
        } catch (NumberFormatException | NullPointerException ex) { return "Capacity must be a whole number."; }
        return null;
    }
}
