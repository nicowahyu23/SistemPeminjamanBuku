# Sistem Peminjaman Buku (Java J2SE)

Aplikasi desktop berbasis **Java SE + Swing** dengan paradigma **OOP** untuk
mengelola peminjaman buku perpustakaan. UI keranjang booking terinspirasi dari
mock-up "Keranjang Booking" yang menampilkan tabel buku, masa pinjam, dan biaya
denda.

## Fitur

- **Login** dengan dua role:
  - `admin` / `admin123` — dapat mengelola katalog buku (CRUD).
  - `member` / `member123` — dapat browse katalog, menambahkan ke keranjang
    booking, dan melakukan peminjaman.
- **Katalog Buku**: daftar buku beserta stok dan biaya/hari.
- **Keranjang Booking**: tambah buku, ubah masa pinjam, hapus item, hitung total
  biaya otomatis. Ada tombol *Pinjam Sekarang* dan *Kosongkan Keranjang*.
- **Riwayat Peminjaman**: melihat transaksi peminjaman yang sudah dilakukan.
- **Admin Panel**: tambah / edit / hapus buku di katalog.

Data disimpan **in-memory** (hilang saat aplikasi ditutup) sesuai permintaan.

## Struktur Project

```
src/main/java/com/nicowahyu/perpustakaan/
├── App.java                       # entry point
├── model/                         # kelas-kelas domain (OOP)
│   ├── Role.java
│   ├── User.java
│   ├── Buku.java
│   ├── ItemKeranjang.java
│   ├── Keranjang.java
│   └── Peminjaman.java
├── service/                       # logika bisnis & state in-memory
│   ├── AuthService.java
│   ├── KatalogService.java
│   ├── KeranjangService.java
│   └── PeminjamanService.java
├── util/
│   └── RupiahFormatter.java
└── ui/                            # Swing GUI
    ├── LoginFrame.java
    ├── MainFrame.java
    ├── KatalogPanel.java
    ├── KeranjangPanel.java
    ├── RiwayatPanel.java
    └── AdminBukuPanel.java
```

## Build & Run

Membutuhkan **Java 17** dan **Maven 3.6+**.

```bash
mvn clean package
java -jar target/SistemPeminjamanBuku.jar
```

Aplikasi membuka jendela login. Gunakan kredensial di atas untuk masuk.

## Akun Default

| Username | Password   | Role   |
|----------|------------|--------|
| admin    | admin123   | ADMIN  |
| member   | member123  | MEMBER |
| nico     | nico123    | MEMBER |

## Catatan Desain OOP

- **Encapsulation**: setiap field model bersifat `private` dan hanya dapat
  diubah lewat method.
- **Inheritance / Polymorphism**: `Peminjaman` mengkomposisi `User` dan list
  `ItemKeranjang`; `Role` adalah `enum` yang dipakai polimorfik untuk routing
  panel.
- **Abstraction**: layer `service/` memisahkan business logic dari UI Swing.
- **Single Responsibility**: setiap panel UI hanya menangani satu konsep
  (katalog, keranjang, riwayat, admin).
