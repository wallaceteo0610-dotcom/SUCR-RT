// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.core;

/** Outcome of an enrolment attempt, with a human-readable reason for rejections. */
public enum EnrollResult {
    OK("registered"),
    UNKNOWN_STUDENT("student ID not found"),
    UNKNOWN_SECTION("section not found"),
    SECTION_INACTIVE("section is cancelled or its lecturer is unavailable"),
    SECTION_FULL("no seats left"),
    ALREADY_REGISTERED("student is already registered in this section"),
    TIMETABLE_CLASH("clashes with another registered class");

    private final String message;

    EnrollResult(String message) { this.message = message; }

    public String message() { return message; }
    public boolean ok() { return this == OK; }
}
