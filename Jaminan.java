package com.mycompany.mavenproject2;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

/**
 * Kontrak (interface) yang harus dipenuhi oleh setiap barang jaminan gadai.
 * Emas, Barang Elektronik (HP/Laptop), dan BPKB sama-sama mengimplementasikan interface ini,
 * sehingga Pegadaian dan TransaksiGadai cukup bergantung pada tipe Jaminan
 * tanpa perlu tahu jenis barang yang sebenarnya (polimorfisme).
 */
public interface Jaminan {

    /** @return Kode unik barang jaminan. */
    String getKodeBarang();

    /** @return Kategori jaminan, misalnya "Emas", "Elektronik", atau "BPKB". */
    String getJenis();

    /** @return Deskripsi singkat satu baris, dipakai pada tabel dan log. */
    String getDeskripsi();

    /** @return Nilai taksiran barang dalam Rupiah (aturan perhitungan berbeda tiap jenis). */
    double getTaksiran();

    /** @return Rasio pinjaman terhadap taksiran (LTV), misalnya 0.85 untuk 85%. */
    double getRasioPinjaman();

    /** @return Rincian data khusus barang (label -> nilai) untuk ditampilkan pada nota. */
    Map<String, String> getRincian();

    /**
     * Default method: plafon pinjaman = taksiran x rasio pinjaman.
     * Implementasi boleh meng-override bila ada aturan khusus.
     *
     * @return Plafon pinjaman maksimal dalam Rupiah.
     */
    default double hitungPlafon() {
        return getTaksiran() * getRasioPinjaman();
    }

    /**
     * Static method pembantu untuk memformat angka menjadi Rupiah.
     *
     * @param nilai Nominal yang akan diformat.
     * @return String berformat mata uang Indonesia.
     */
    static String formatRupiah(double nilai) {
        return NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(nilai);
    }
}
