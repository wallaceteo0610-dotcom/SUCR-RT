// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.threads;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SECTION 0 - THE THREAD POOL.
 *
 * <p>A fixed pool of {@value #SIZE} named worker threads. Every request from the UI
 * (register, drop, cancel, ...) becomes a task on this pool, so the Swing Event Dispatch
 * Thread is never blocked. Tasks report which worker is running what, which the
 * Worker Threads page uses for its live view.
 */
public final class WorkerPool {
    public static final int SIZE = 7;
    private static final String NAME_PREFIX = "SUCR-Worker-";

    private final ThreadPoolExecutor executor;
    private final Map<String, String> currentTask = new ConcurrentHashMap<>();

    public WorkerPool() {
        AtomicInteger n = new AtomicInteger();
        executor = new ThreadPoolExecutor(SIZE, SIZE, 0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(), runnable -> {
            Thread t = new Thread(runnable, NAME_PREFIX + n.incrementAndGet());
            t.setDaemon(true);
            return t;
        });
        executor.prestartAllCoreThreads();
    }

    /** Queues a named task. The name is what the thread monitor displays while it runs. */
    public void submit(String taskName, Runnable work) {
        executor.execute(() -> {
            String worker = Thread.currentThread().getName();
            currentTask.put(worker, taskName);
            try {
                work.run();
            } finally {
                currentTask.remove(worker);
            }
        });
    }

    public List<WorkerState> workers() {
        List<WorkerState> list = new ArrayList<>();
        for (int i = 1; i <= SIZE; i++) {
            String name = NAME_PREFIX + i;
            list.add(new WorkerState(name, currentTask.get(name)));
        }
        return list;
    }

    public int activeCount()    { return executor.getActiveCount(); }
    public int queuedCount()    { return executor.getQueue().size(); }
    public long completedCount() { return executor.getCompletedTaskCount(); }

    public void shutdown() { executor.shutdownNow(); }
}
