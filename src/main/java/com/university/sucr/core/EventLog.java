// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.core;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Thread-safe, bounded activity log shared by every worker thread. */
public final class EventLog {
    private static final int MAX_ENTRIES = 250;

    private final Deque<LogEntry> entries = new ArrayDeque<>();
    private final AtomicInteger counter = new AtomicInteger();

    public void log(LogLevel level, String message) {
        LogEntry entry = new LogEntry(counter.incrementAndGet(),
                LocalTime.now().truncatedTo(ChronoUnit.SECONDS),
                Thread.currentThread().getName(), level, message);
        synchronized (entries) {
            entries.addLast(entry);
            if (entries.size() > MAX_ENTRIES) entries.removeFirst();
        }
    }

    public void info(String message)    { log(LogLevel.INFO, message); }
    public void success(String message) { log(LogLevel.SUCCESS, message); }
    public void warning(String message) { log(LogLevel.WARNING, message); }
    public void alert(String message)   { log(LogLevel.ALERT, message); }

    public void clear() {
        synchronized (entries) { entries.clear(); }
    }

    /** Oldest first. */
    public List<LogEntry> entries() {
        synchronized (entries) { return new ArrayList<>(entries); }
    }
}
