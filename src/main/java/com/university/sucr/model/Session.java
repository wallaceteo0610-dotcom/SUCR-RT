// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

/** Who is signed in. Created only by the AuthService after a successful login. */
public record Session(Role role, String id, String name) {
    public boolean isStaff() { return role == Role.STAFF; }
    public boolean isStudent() { return role == Role.STUDENT; }
}
