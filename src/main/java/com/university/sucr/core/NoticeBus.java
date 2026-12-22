// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Thread-safe publish/subscribe for notices. Listeners are called on the publishing (worker) thread. */
public final class NoticeBus {
    private static final int MAX = 300;
    private final Deque<Notice> history = new ArrayDeque<>();
    private final List<Consumer<Notice>> listeners = new CopyOnWriteArrayList<>();

    public void publish(Notice n) {
        synchronized (history) {
            history.addLast(n);
            if (history.size() > MAX) history.removeFirst();
        }
        for (Consumer<Notice> l : listeners) {
            try { l.accept(n); } catch (RuntimeException ignored) { /* a bad listener must not break workers */ }
        }
    }

    public Runnable subscribe(Consumer<Notice> l) {
        listeners.add(l);
        return () -> listeners.remove(l);
    }

    /** Newest first, only notices that concern {@code userId}. */
    public List<Notice> inbox(String userId) {
        List<Notice> out = new ArrayList<>();
        synchronized (history) {
            for (var it = history.descendingIterator(); it.hasNext(); ) {
                Notice n = it.next();
                if (n.concerns(userId)) out.add(n);
            }
        }
        return out;
    }

    public void clear() { synchronized (history) { history.clear(); } }
}
