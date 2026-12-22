// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.threads;

import com.university.sucr.core.EventLog;
import com.university.sucr.core.NoticeBus;
import com.university.sucr.core.Settings;
import com.university.sucr.core.SharedData;

/**
 * Base class for every thread section. It holds the one rule they all share:
 *
 * <ol>
 *   <li>the work runs on a pool worker, never on the UI thread;</li>
 *   <li>a short simulated delay stands in for slow I/O (database, network) and runs
 *       <b>outside</b> the lock, so several workers really do overlap;</li>
 *   <li>the actual read-check-write on shared data runs <b>inside</b> the lock;</li>
 *   <li>afterwards the UI is told to refresh.</li>
 * </ol>
 */
abstract class TaskProcessor {
    protected final SharedData data;
    protected final EventLog log;
    protected final NoticeBus notices;
    private final WorkerPool pool;
    private final Runnable onChange;

    TaskProcessor(SharedData data, EventLog log, NoticeBus notices, WorkerPool pool, Runnable onChange) {
        this.data = data;
        this.log = log;
        this.notices = notices;
        this.pool = pool;
        this.onChange = onChange;
    }

    /** Runs {@code criticalSection} on a worker thread, under the shared lock. */
    protected final void execute(String taskName, Runnable criticalSection) {
        pool.submit(taskName, () -> {
            try {
                simulateIo();
                synchronized (data.lock()) {
                    criticalSection.run();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                log.alert(taskName + " failed: " + e.getMessage());
            } finally {
                onChange.run();
            }
        });
    }

    private static void simulateIo() throws InterruptedException {
        long ms = Settings.ioDelayMs();
        if (ms > 0) Thread.sleep(ms);
    }
}
