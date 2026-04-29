package com.nicowahyu.perpustakaan.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Keranjang booking buku milik seorang user. Berisi kumpulan
 * {@link ItemKeranjang} unik (per Buku).
 */
public class Keranjang {
    private final List<ItemKeranjang> items = new ArrayList<>();

    public List<ItemKeranjang> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean berisi(Buku buku) {
        return items.stream().anyMatch(i -> i.getBuku().equals(buku));
    }

    public void tambah(Buku buku, int masaPinjamHari) {
        if (berisi(buku)) {
            throw new IllegalStateException("Buku '" + buku.getJudul()
                + "' sudah ada di keranjang");
        }
        items.add(new ItemKeranjang(buku, masaPinjamHari));
    }

    public void hapus(int index) {
        items.remove(index);
    }

    public void hapus(Buku buku) {
        Iterator<ItemKeranjang> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().getBuku().equals(buku)) {
                it.remove();
                return;
            }
        }
    }

    public void kosongkan() {
        items.clear();
    }

    public int jumlahItem() {
        return items.size();
    }

    public boolean kosong() {
        return items.isEmpty();
    }

    public long totalBiaya() {
        return items.stream().mapToLong(ItemKeranjang::getTotalBiaya).sum();
    }
}
