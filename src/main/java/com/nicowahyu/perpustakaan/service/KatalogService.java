package com.nicowahyu.perpustakaan.service;

import com.nicowahyu.perpustakaan.model.Buku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-memory storage untuk katalog buku.
 */
public class KatalogService {
    private final List<Buku> daftar = new ArrayList<>();
    private final AtomicInteger counter = new AtomicInteger(0);

    public KatalogService() {
        seed();
    }

    private void seed() {
        tambah("Buku Algoritma dan Pemrograman Menggunakan Python",
            "Rinaldi Munir", "Informatika", 2020, 5, 1350);
        tambah("Buku MySQL 5: Dari Pemula Hingga Mahir",
            "Achmad Solichin", "Universitas Budi Luhur", 2019, 3, 1500);
        tambah("Pemrograman Berorientasi Objek dengan Java",
            "Abdul Kadir", "Andi Publisher", 2021, 4, 1750);
        tambah("Belajar Cepat Pemrograman Java",
            "Eko Subiyantoro", "Elex Media Komputindo", 2018, 2, 1200);
        tambah("Struktur Data dengan Java",
            "Budi Raharjo", "Informatika", 2022, 6, 2000);
        tambah("Basis Data: Konsep dan Implementasi",
            "Fathansyah", "Informatika", 2017, 4, 1500);
    }

    public Buku tambah(String judul, String penulis, String penerbit,
                       int tahun, int stok, long biayaPerHari) {
        String id = String.format("B-%03d", counter.incrementAndGet());
        Buku buku = new Buku(id, judul, penulis, penerbit, tahun, stok, biayaPerHari);
        daftar.add(buku);
        return buku;
    }

    public void hapus(Buku buku) {
        daftar.remove(buku);
    }

    public Optional<Buku> cari(String id) {
        return daftar.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    public List<Buku> semua() {
        return Collections.unmodifiableList(daftar);
    }
}
