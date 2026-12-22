// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.core;

import java.time.LocalTime;

/** One line of the live activity log. {@code thread} is the worker that produced it. */
public record LogEntry(int number, LocalTime time, String thread, LogLevel level, String message) {}
