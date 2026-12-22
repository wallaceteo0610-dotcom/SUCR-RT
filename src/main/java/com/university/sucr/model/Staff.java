// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.model;

/** A staff account. The staff ID doubles as the passkey for sensitive actions. */
public final class Staff {
    private final String id, name, title;
    private final Credentials credentials;

    public Staff(String id, String name, String title, String password) {
        this.id = id; this.name = name; this.title = title;
        this.credentials = Credentials.of(password);
    }
    public String id() { return id; }
    public String name() { return name; }
    public String title() { return title; }
    public boolean checkPassword(String pw) { return credentials.matches(pw); }
    public boolean checkPasskey(String key) { return key != null && id.equalsIgnoreCase(key.trim()); }
}
