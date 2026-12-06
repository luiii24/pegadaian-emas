# Sistem Pegadaian Digital (JavaFX)

Aplikasi desktop simulasi gadai berbasis JavaFX. Nasabah menggadaikan barang jaminan,
barang ditaksir, plafon pinjaman dihitung dari taksiran dikali rasio LTV sesuai jenis barang,
lalu kontrak angsuran dibuat beserta jadwal jatuh tempo dan status tunggakan.

Mendukung tiga jenis jaminan: **Emas**, **Elektronik (HP/Laptop)**, dan **BPKB kendaraan**.

## Fitur

- Pendaftaran nasabah (NIK, nama, no. HP) dengan validasi.
- Tiga jenis jaminan lewat satu interface `Jaminan`, sehingga logika bisnis tidak perlu tahu jenis barangnya.
- Perhitungan taksiran, plafon, bunga, dan cicilan otomatis saat transaksi dibuat.
- Tenor 3, 6, atau 12 bulan dengan bunga flat berbeda per tenor.
- Jendela detail transaksi per nasabah: rincian notifikasi, sisa tagihan, dan tombol bayar angsuran.
- Status transaksi otomatis: `AKTIF`, `MENUNGGAK`, atau `LUNAS`.
- Tanggal sistem dapat disimulasikan lewat date picker di bar atas untuk menguji tunggakan tanpa menunggu bulan berjalan.
- Log aktivitas (audit trail): nasabah baru, gadai baru, bayar angsuran, pelunasan, dan penolakan.
- Pencarian nasabah dan penyaringan transaksi per nasabah.

## Aturan perhitungan

| Jaminan | Taksiran | Plafon (LTV) |
|---|---|---|
| Emas | `berat (gr) × 1.000.000 × (karat / 24)` | 85% |
| Elektronik | `harga pasar baru × faktor usia` (turun 20%/tahun, minimal 20%) | 70% |
| BPKB | `harga pasar × faktor usia` (turun 10%/tahun, minimal 30%) | 75% |

Bunga flat per bulan, dihitung dari plafon:

| Tenor | Bunga per bulan |
|---|---|
| 3 bulan | 1,15% |
| 6 bulan | 1,25% |
| 12 bulan | 1,40% |

Total pinjaman = plafon + (bunga × tenor × plafon), lalu dibagi rata menjadi cicilan per bulan.
Transaksi dianggap menunggak bila tanggal sistem sudah melewati jatuh tempo bulan berjalan
dan kontrak belum lunas.

## Struktur kelas

| Kelas | Peran |
|---|---|
| `App` | UI JavaFX: tab Data Nasabah, tab Log Transaksi, form tambah nasabah, form gadai, dan jendela detail transaksi. |
| `Pegadaian` | Logika bisnis: memvalidasi tenor dan taksiran, lalu membuat kontrak transaksi. |
| `Jaminan` | Interface kontrak barang jaminan: kode, jenis, deskripsi, taksiran, rasio pinjaman, rincian, dan `hitungPlafon()`. |
| `Emas` | Implementasi `Jaminan` untuk perhiasan/logam mulia. |
| `BarangElektronik` | Implementasi `Jaminan` untuk HP dan laptop, dengan enum `Tipe`. |
| `Bpkb` | Implementasi `Jaminan` untuk BPKB motor dan mobil, dengan enum `Kendaraan`. |
| `Nasabah` | Data nasabah: NIK, nama, no. HP. |
| `TransaksiGadai` | Kontrak gadai: nominal pinjaman, tenor, bunga, cicilan, sisa tagihan, jatuh tempo, status lunas/tunggakan. |
| `LogTransaksi` | Satu baris audit log (immutable), dengan enum `Aksi`. |

## Menjalankan

Prasyarat: JDK 11 atau lebih baru dan Maven.

```bash
mvn clean javafx:run
```

Untuk build saja:

```bash
mvn clean install
```

Kelas utama: `com.mycompany.mavenproject2.App`.

## Dokumentasi API

Javadoc HTML ada di folder `docs/` dan bisa dibuka langsung lewat `docs/index.html`.
Untuk membuat ulang:

```bash
javadoc -d docs -sourcepath src -subpackages com.mycompany.mavenproject2
```

## Catatan

Aplikasi ini menyimpan data di memori (tidak ada database), jadi semua nasabah, transaksi,
dan log akan hilang saat aplikasi ditutup. Cocok untuk simulasi dan demonstrasi alur gadai.
