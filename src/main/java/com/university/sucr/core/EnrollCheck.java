// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.core;

import com.university.sucr.model.SectionInfo;

/** Result of checking (or doing) an enrolment, with the clashing class spelled out when there is one. */
public record EnrollCheck(EnrollResult result, SectionInfo target, SectionInfo conflict) {
    public boolean ok() { return result.ok(); }
    public boolean isClash() { return result == EnrollResult.TIMETABLE_CLASH && conflict != null; }
}
