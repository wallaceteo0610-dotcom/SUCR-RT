// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.core;

import com.university.sucr.model.SectionInfo;
import com.university.sucr.model.StudentInfo;

import java.util.List;

/**
 * A consistent, immutable picture of the whole system taken under the lock.
 * The UI only ever reads snapshots, never the live mutable objects.
 */
public record Snapshot(List<StudentInfo> students, List<SectionInfo> sections,
                       List<LogEntry> events, Stats stats) {}
