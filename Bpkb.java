package com.mycompany.mavenproject2;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jaminan berupa BPKB kendaraan (motor atau mobil).
 * Taksiran = harga pasar saat ini * faktor usia (turun 10% per tahun, minimal sisa 30%).
 * Plafon 75% dari taksiran.
 */
public class Bpkb implements Jaminan {

    /** Jenis kendaraan yang BPKB-nya diterima. */
    public enum Kendaraan {
        MOTOR("Motor"), MOBIL("Mobil");
        private final String label;
        Kendaraan(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private final String kodeBarang;
    private final Kendaraan kendaraan;
    private final String merk;
    private final int tahunPembuatan;
    private final String noPolisi;
    private final double hargaPasar;

    /**
     * @param kodeBarang Kode unik barang.
     * @param kendaraan MOTOR atau MOBIL.
     * @param merk Merk dan tipe kendaraan.
     * @param tahunPembuatan Tahun pembuatan (tidak boleh melebihi tahun sekarang, minimal 1990).
     * @param noPolisi Nomor polisi kendaraan.
     * @param hargaPasar Harga pasar kendaraan saat ini (Rupiah, lebih dari 0).
     * @throws IllegalArgumentException Jika ada data yang tidak valid.
     */
    public Bpkb(String kodeBarang, Kendaraan kendaraan, String merk, int tahunPembuatan, String noPolisi, double hargaPasar) {
        if (kodeBarang == null || kodeBarang.isBlank()) throw new IllegalArgumentException("Kode barang wajib diisi.");
        if (kendaraan == null) throw new IllegalArgumentException("Jenis kendaraan wajib dipilih.");
        if (merk == null || merk.isBlank()) throw new IllegalArgumentException("Merk/tipe wajib diisi.");
        if (noPolisi == null || noPolisi.isBlank()) throw new IllegalArgumentException("Nomor polisi wajib diisi.");
        if (tahunPembuatan < 1990 || tahunPembuatan > LocalDate.now().getYear())
            throw new IllegalArgumentException("Tahun pembuatan harus 1990 sampai " + LocalDate.now().getYear() + ".");
        if (hargaPasar <= 0) throw new IllegalArgumentException("Harga pasar harus lebih dari 0.");
        this.kodeBarang = kodeBarang;
        this.kendaraan = kendaraan;
        this.merk = merk;
        this.tahunPembuatan = tahunPembuatan;
        this.noPolisi = noPolisi;
        this.hargaPasar = hargaPasar;
    }

    @Override public String getKodeBarang() { return kodeBarang; }
    @Override public String getJenis() { return "BPKB"; }
    @Override public String getDeskripsi() { return "BPKB " + kendaraan + " " + merk + " (" + noPolisi + ")"; }
    @Override public double getRasioPinjaman() { return 0.75; }

    @Override
    public double getTaksiran() {
        int usia = LocalDate.now().getYear() - tahunPembuatan;
        double faktor = Math.max(0.30, 1.0 - 0.10 * usia);
        return hargaPasar * faktor;
    }

    @Override
    public Map<String, String> getRincian() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("Kode:", kodeBarang);
        m.put("Kendaraan:", kendaraan.toString());
        m.put("Merk/Tipe:", merk);
        m.put("Tahun:", String.valueOf(tahunPembuatan));
        m.put("No. Polisi:", noPolisi);
        m.put("Harga Pasar:", Jaminan.formatRupiah(hargaPasar));
        return m;
    }
}
