// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.threads;

/** What one worker thread is doing right now. {@code task} is null while the worker is idle. */
public record WorkerState(String name, String task) {
    public boolean busy() { return task != null; }
}
