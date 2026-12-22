// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

import java.util.List;

/** Immutable copy of a {@link Student}, safe to hand to the UI thread. */
public record StudentInfo(String id, String name, List<String> sectionIds, List<String> waitlistedIds) {
    public String label() { return id + " — " + name; }
}
