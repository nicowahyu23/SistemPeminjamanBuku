package com.nicowahyu.perpustakaan.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Catatan transaksi peminjaman yang sudah ter-checkout dari keranjang.
 */
public class Peminjaman {
    private final String id;
    private final User peminjam;
    private final List<ItemKeranjang> items;
    private final LocalDateTime waktuPinjam;
    private final long totalBiaya;

    public Peminjaman(String id, User peminjam, List<ItemKeranjang> items) {
        this.id = Objects.requireNonNull(id);
        this.peminjam = Objects.requireNonNull(peminjam);
        this.items = List.copyOf(items);
        this.waktuPinjam = LocalDateTime.now();
        this.totalBiaya = items.stream().mapToLong(ItemKeranjang::getTotalBiaya).sum();
    }

    public String getId() {
        return id;
    }

    public User getPeminjam() {
        return peminjam;
    }

    public List<ItemKeranjang> getItems() {
        return Collections.unmodifiableList(items);
    }

    public LocalDateTime getWaktuPinjam() {
        return waktuPinjam;
    }

    public long getTotalBiaya() {
        return totalBiaya;
    }

    public int jumlahBuku() {
        return items.size();
    }
}
