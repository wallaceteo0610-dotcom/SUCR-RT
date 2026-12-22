// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.service;

import com.university.sucr.core.SharedData;
import com.university.sucr.model.Role;
import com.university.sucr.model.Session;
import com.university.sucr.model.Staff;
import com.university.sucr.model.Student;

import java.util.HashMap;
import java.util.Map;

/**
 * Sign-in and passkey checks. Three wrong tries lock that ID for a short time. The same message is
 * used for "unknown ID" and "wrong password" so the screen never reveals which IDs exist.
 */
public final class AuthService {
    static final int MAX_TRIES = 3;
    static final long LOCK_MS = 15_000;

    private final SharedData data;
    private final Map<String, int[]> failures = new HashMap<>();   // key -> {count}
    private final Map<String, Long> lockedUntil = new HashMap<>();

    public AuthService(SharedData data) { this.data = data; }

    public Session loginStudent(String id, String password) throws AuthException {
        String key = "S:" + clean(id);
        guard(key, id, password);
        Student st = data.student(clean(id));
        if (st == null || !st.checkPassword(password)) throw fail(key);
        succeed(key);
        return new Session(Role.STUDENT, st.id(), st.name());
    }

    public Session loginStaff(String id, String password) throws AuthException {
        String key = "T:" + clean(id).toUpperCase();
        guard(key, id, password);
        Staff st = data.staff(clean(id).toUpperCase());
        if (st == null || !st.checkPassword(password)) throw fail(key);
        succeed(key);
        return new Session(Role.STAFF, st.id(), st.name());
    }

    /** The passkey for uploading courses is the signed-in staff member's own staff ID. */
    public void verifyPasskey(Session session, String passkey) throws AuthException {
        if (session == null || !session.isStaff()) throw new AuthException(AuthException.Reason.INVALID, "Staff only.", 0, 0);
        String key = "K:" + session.id();
        guard(key, "x", passkey);
        Staff st = data.staff(session.id());
        if (st == null || !st.checkPasskey(passkey)) throw fail(key);
        succeed(key);
    }

    private synchronized void guard(String key, String id, String secret) throws AuthException {
        if (id == null || id.isBlank() || secret == null || secret.isEmpty())
            throw new AuthException(AuthException.Reason.EMPTY, "Please fill in both fields.", MAX_TRIES, 0);
        Long until = lockedUntil.get(key);
        if (until != null) {
            long left = until - System.currentTimeMillis();
            if (left > 0) throw new AuthException(AuthException.Reason.LOCKED, "Too many tries.", 0, (int) Math.ceil(left / 1000.0));
            lockedUntil.remove(key);
            failures.remove(key);
        }
    }

    private synchronized AuthException fail(String key) {
        int[] c = failures.computeIfAbsent(key, k -> new int[1]);
        c[0]++;
        if (c[0] >= MAX_TRIES) {
            lockedUntil.put(key, System.currentTimeMillis() + LOCK_MS);
            return new AuthException(AuthException.Reason.LOCKED, "Too many tries.", 0, (int) (LOCK_MS / 1000));
        }
        return new AuthException(AuthException.Reason.INVALID, "Those details don't match.", MAX_TRIES - c[0], 0);
    }

    private synchronized void succeed(String key) { failures.remove(key); lockedUntil.remove(key); }

    private static String clean(String s) { return s == null ? "" : s.trim(); }

    synchronized void reset() { failures.clear(); lockedUntil.clear(); }
}
