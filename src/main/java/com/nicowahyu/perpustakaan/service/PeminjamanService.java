package com.nicowahyu.perpustakaan.service;

import com.nicowahyu.perpustakaan.model.Buku;
import com.nicowahyu.perpustakaan.model.ItemKeranjang;
import com.nicowahyu.perpustakaan.model.Keranjang;
import com.nicowahyu.perpustakaan.model.Peminjaman;
import com.nicowahyu.perpustakaan.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Mengelola transaksi peminjaman: checkout keranjang menjadi {@link Peminjaman}
 * dan menyimpan riwayat in-memory.
 */
public class PeminjamanService {
    private final List<Peminjaman> riwayat = new ArrayList<>();
    private final AtomicInteger counter = new AtomicInteger(0);

    /**
     * Checkout seluruh isi keranjang user menjadi 1 transaksi peminjaman.
     * Mengurangi stok buku terkait dan mengosongkan keranjang setelah berhasil.
     */
    public Peminjaman checkout(User user, Keranjang keranjang) {
        if (keranjang.kosong()) {
            throw new IllegalStateException("Keranjang masih kosong");
        }
        // Validasi stok
        for (ItemKeranjang item : keranjang.getItems()) {
            Buku b = item.getBuku();
            if (b.getStok() < 1) {
                throw new IllegalStateException(
                    "Stok buku '" + b.getJudul() + "' habis");
            }
        }
        // Kurangi stok 1 per buku
        for (ItemKeranjang item : keranjang.getItems()) {
            item.getBuku().kurangiStok(1);
        }
        String id = String.format("PJM-%04d", counter.incrementAndGet());
        Peminjaman p = new Peminjaman(id, user, keranjang.getItems());
        riwayat.add(p);
        keranjang.kosongkan();
        return p;
    }

    /**
     * Kembalikan semua buku pada satu transaksi peminjaman. Stok buku
     * direstore (+1 per buku) dan transaksi ditandai dikembalikan.
     */
    public void kembalikan(Peminjaman peminjaman) {
        if (peminjaman.isDikembalikan()) {
            throw new IllegalStateException(
                "Transaksi " + peminjaman.getId() + " sudah dikembalikan");
        }
        for (ItemKeranjang item : peminjaman.getItems()) {
            item.getBuku().tambahStok(1);
        }
        peminjaman.tandaiDikembalikan(LocalDateTime.now());
    }

    public List<Peminjaman> riwayatSemua() {
        return riwayat.stream()
            .sorted(Comparator.comparing(Peminjaman::getWaktuPinjam).reversed())
            .collect(Collectors.toList());
    }

    public List<Peminjaman> riwayatUser(User user) {
        return Collections.unmodifiableList(riwayat.stream()
            .filter(p -> p.getPeminjam().getId().equals(user.getId()))
            .sorted(Comparator.comparing(Peminjaman::getWaktuPinjam).reversed())
            .collect(Collectors.toList()));
    }
}
