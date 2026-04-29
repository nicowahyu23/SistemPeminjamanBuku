package com.nicowahyu.perpustakaan.model;

import java.util.Objects;

/**
 * Satu baris di dalam keranjang booking: sebuah buku dengan masa pinjam
 * (dalam hari). Biaya/denda dihitung dari biayaPerHari pada buku.
 */
public class ItemKeranjang {
    private final Buku buku;
    private int masaPinjamHari;

    public ItemKeranjang(Buku buku, int masaPinjamHari) {
        this.buku = Objects.requireNonNull(buku);
        setMasaPinjamHari(masaPinjamHari);
    }

    public Buku getBuku() {
        return buku;
    }

    public int getMasaPinjamHari() {
        return masaPinjamHari;
    }

    public void setMasaPinjamHari(int masaPinjamHari) {
        if (masaPinjamHari < 1) {
            throw new IllegalArgumentException("Masa pinjam minimal 1 hari");
        }
        this.masaPinjamHari = masaPinjamHari;
    }

    /**
     * Total biaya / "biaya denda" untuk item ini = biayaPerHari * masaPinjam.
     */
    public long getTotalBiaya() {
        return buku.getBiayaPerHari() * (long) masaPinjamHari;
    }
}
