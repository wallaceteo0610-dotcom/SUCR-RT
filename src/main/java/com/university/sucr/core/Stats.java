// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.core;

/** Headline numbers for the dashboard. */
public record Stats(int students, int registrations, int availableSeats, int sections,
                    int cancelled, int lecturerUnavailable, int studentsWithoutClasses, int waitlisted) {}
