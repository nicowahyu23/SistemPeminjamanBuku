package com.nicowahyu.perpustakaan.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Catatan transaksi peminjaman yang sudah ter-checkout dari keranjang.
 *
 * <p>Field {@code dikembalikan} dan {@code waktuKembali} di-set saat user
 * mengembalikan buku-buku transaksi ini.
 */
public class Peminjaman {
    private final String id;
    private final User peminjam;
    private final List<ItemKeranjang> items;
    private final LocalDateTime waktuPinjam;
    private final long totalBiaya;

    private boolean dikembalikan;
    private LocalDateTime waktuKembali;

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

    public boolean isDikembalikan() {
        return dikembalikan;
    }

    public LocalDateTime getWaktuKembali() {
        return waktuKembali;
    }

    /** Tandai transaksi ini sebagai sudah dikembalikan pada {@code waktu}. */
    public void tandaiDikembalikan(LocalDateTime waktu) {
        if (dikembalikan) {
            throw new IllegalStateException("Peminjaman sudah dikembalikan");
        }
        this.dikembalikan = true;
        this.waktuKembali = Objects.requireNonNull(waktu);
    }

    public String statusLabel() {
        return dikembalikan ? "Dikembalikan" : "Aktif";
    }
}
