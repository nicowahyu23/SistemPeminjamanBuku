package com.nicowahyu.perpustakaan.model;

import java.util.Objects;

/**
 * Representasi sebuah buku di dalam katalog perpustakaan.
 */
public class Buku {
    private final String id;
    private String judul;
    private String penulis;
    private String penerbit;
    private int tahun;
    private int stok;
    /** Biaya keterlambatan / sewa per hari, dalam Rupiah. */
    private long biayaPerHari;

    public Buku(String id, String judul, String penulis, String penerbit,
                int tahun, int stok, long biayaPerHari) {
        this.id = Objects.requireNonNull(id);
        this.judul = Objects.requireNonNull(judul);
        this.penulis = Objects.requireNonNull(penulis);
        this.penerbit = Objects.requireNonNull(penerbit);
        this.tahun = tahun;
        this.stok = stok;
        this.biayaPerHari = biayaPerHari;
    }

    public String getId() {
        return id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = Objects.requireNonNull(judul);
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = Objects.requireNonNull(penulis);
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = Objects.requireNonNull(penerbit);
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    public long getBiayaPerHari() {
        return biayaPerHari;
    }

    public void setBiayaPerHari(long biayaPerHari) {
        if (biayaPerHari < 0) {
            throw new IllegalArgumentException("Biaya tidak boleh negatif");
        }
        this.biayaPerHari = biayaPerHari;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah > stok) {
            throw new IllegalStateException("Stok tidak cukup untuk " + judul);
        }
        this.stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah < 0) {
            throw new IllegalArgumentException("Jumlah harus positif");
        }
        this.stok += jumlah;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Buku)) return false;
        Buku buku = (Buku) o;
        return id.equals(buku.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return judul;
    }
}
