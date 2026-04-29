package com.nicowahyu.perpustakaan.service;

import com.nicowahyu.perpustakaan.model.Keranjang;
import com.nicowahyu.perpustakaan.model.User;

import java.util.HashMap;
import java.util.Map;

/**
 * Mengelola keranjang booking per user (in-memory).
 */
public class KeranjangService {
    private final Map<String, Keranjang> keranjangPerUser = new HashMap<>();

    public Keranjang getKeranjang(User user) {
        return keranjangPerUser.computeIfAbsent(user.getId(), k -> new Keranjang());
    }
}
