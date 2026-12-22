// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Our local calendar: Sunday to Thursday are school days, Friday and Saturday are holidays. */
public final class SchoolWeek {
    private SchoolWeek() {}

    public static final List<String> DAYS = List.of("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday");
    public static final List<String> HOLIDAYS = List.of("Friday", "Saturday");

    public static boolean isSchoolDay(String day) { return DAYS.contains(day); }
    public static boolean isHoliday(String day) { return HOLIDAYS.contains(day); }

    public static String todayName() {
        String n = LocalDate.now().getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH);
        return n;
    }
}
