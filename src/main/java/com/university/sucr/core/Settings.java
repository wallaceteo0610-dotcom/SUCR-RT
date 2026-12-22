// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.core;

/**
 * Live switches the user can change from the UI while the system is running.
 * Fields are volatile because worker threads read them while the UI thread writes them.
 */
public final class Settings {
    private Settings() {}

    private static volatile long ioDelayMs = 450;
    private static volatile boolean autoRecovery = true;

    /** Simulated I/O time per request, in milliseconds. */
    public static long ioDelayMs() { return ioDelayMs; }
    public static void ioDelayMs(long ms) { ioDelayMs = Math.max(0, ms); }

    /** When false, a cancelled class does NOT relocate its students automatically. */
    public static boolean autoRecovery() { return autoRecovery; }
    public static void autoRecovery(boolean on) { autoRecovery = on; }
}
