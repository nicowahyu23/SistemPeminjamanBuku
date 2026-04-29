package com.nicowahyu.perpustakaan.service;

import com.nicowahyu.perpustakaan.model.Role;
import com.nicowahyu.perpustakaan.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * In-memory authentication service. Menyimpan daftar user statis dan
 * memverifikasi kombinasi username/password.
 */
public class AuthService {
    private final List<User> users = new ArrayList<>();

    public AuthService() {
        users.add(new User("U-001", "admin", "admin123", "Administrator", Role.ADMIN));
        users.add(new User("U-002", "member", "member123", "Member Demo", Role.MEMBER));
        users.add(new User("U-003", "nico", "nico123", "Nico Wahyu", Role.MEMBER));
    }

    public Optional<User> login(String username, String password) {
        return users.stream()
            .filter(u -> u.getUsername().equalsIgnoreCase(username))
            .filter(u -> u.cocokPassword(password))
            .findFirst();
    }

    public List<User> getUsers() {
        return List.copyOf(users);
    }
}
