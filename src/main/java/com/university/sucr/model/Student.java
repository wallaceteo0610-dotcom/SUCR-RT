// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Mutable student record. NOT thread-safe on its own: it is only modified while
 * the shared lock in {@link com.university.sucr.core.SharedData} is held.
 */
public final class Student {
    private final String id;
    private final String name;
    private final Set<String> sectionIds = new LinkedHashSet<>();
    private final Credentials credentials;

    /** A student without a login (used for simulated race students). */
    public Student(String id, String name) { this(id, name, null); }

    public Student(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.credentials = password == null ? null : Credentials.of(password);
    }

    public boolean checkPassword(String pw) { return credentials != null && credentials.matches(pw); }

    public String id() { return id; }
    public String name() { return name; }
    public Set<String> sectionIds() { return Collections.unmodifiableSet(sectionIds); }
    public boolean isEnrolledIn(String sectionId) { return sectionIds.contains(sectionId); }
    public boolean hasNoClasses() { return sectionIds.isEmpty(); }

    public void addSection(String sectionId) { sectionIds.add(sectionId); }
    public boolean removeSection(String sectionId) { return sectionIds.remove(sectionId); }
}
