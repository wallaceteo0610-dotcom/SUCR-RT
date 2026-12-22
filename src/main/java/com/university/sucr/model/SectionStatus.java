// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

/** The state of a class section as shown to users. */
public enum SectionStatus {
    OPEN("Open"),
    FULL("Full"),
    CANCELLED("Cancelled"),
    LECTURER_UNAVAILABLE("Lecturer unavailable");

    private final String label;

    SectionStatus(String label) { this.label = label; }

    public String label() { return label; }

    @Override public String toString() { return label; }
}
