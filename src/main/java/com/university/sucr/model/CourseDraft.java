// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

/** Raw, unvalidated course input from the staff upload form. */
public record CourseDraft(String code, String name, String section, String lecturer,
                          String day, String start, String end, String capacity) {}
