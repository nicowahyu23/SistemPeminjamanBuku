package com.nicowahyu.perpustakaan.model;

import java.util.Objects;

/**
 * Representasi user perpustakaan.
 */
public class User {
    private final String id;
    private final String username;
    private final String password;
    private final String namaLengkap;
    private final Role role;

    public User(String id, String username, String password, String namaLengkap, Role role) {
        this.id = Objects.requireNonNull(id);
        this.username = Objects.requireNonNull(username);
        this.password = Objects.requireNonNull(password);
        this.namaLengkap = Objects.requireNonNull(namaLengkap);
        this.role = Objects.requireNonNull(role);
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public Role getRole() {
        return role;
    }

    public boolean cocokPassword(String input) {
        return password.equals(input);
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + role + ")";
    }
}
