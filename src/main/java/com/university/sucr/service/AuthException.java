// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.service;

/** A failed sign-in or passkey check. The reason lets the UI pick the right (funny) message. */
public final class AuthException extends Exception {
    public enum Reason { EMPTY, INVALID, LOCKED }

    private final Reason reason;
    private final int attemptsLeft;
    private final int lockedSeconds;

    AuthException(Reason reason, String message, int attemptsLeft, int lockedSeconds) {
        super(message);
        this.reason = reason; this.attemptsLeft = attemptsLeft; this.lockedSeconds = lockedSeconds;
    }
    public Reason reason() { return reason; }
    public int attemptsLeft() { return attemptsLeft; }
    public int lockedSeconds() { return lockedSeconds; }
}
