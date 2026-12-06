package com.mycompany.mavenproject2;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jaminan berupa barang elektronik (HP atau Laptop).
 * Taksiran = harga pasar baru * faktor sisa nilai (turun 20% per tahun pemakaian, minimal sisa 20%).
 * Plafon 70% dari taksiran.
 */
public class BarangElektronik implements Jaminan {

    /** Jenis perangkat elektronik yang diterima. */
    public enum Tipe {
        HP("HP"), LAPTOP("Laptop");
        private final String label;
        Tipe(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private final String kodeBarang;
    private final Tipe tipe;
    private final String merk;
    private final double hargaPasarBaru;
    private final int usiaTahun;

    /**
     * @param kodeBarang Kode unik barang.
     * @param tipe HP atau LAPTOP.
     * @param merk Merk dan model perangkat.
     * @param hargaPasarBaru Harga pasar saat baru (Rupiah, lebih dari 0).
     * @param usiaTahun Usia pemakaian dalam tahun (0 atau lebih).
     * @throws IllegalArgumentException Jika ada data yang tidak valid.
     */
    public BarangElektronik(String kodeBarang, Tipe tipe, String merk, double hargaPasarBaru, int usiaTahun) {
        if (kodeBarang == null || kodeBarang.isBlank()) throw new IllegalArgumentException("Kode barang wajib diisi.");
        if (tipe == null) throw new IllegalArgumentException("Jenis perangkat wajib dipilih.");
        if (merk == null || merk.isBlank()) throw new IllegalArgumentException("Merk/model wajib diisi.");
        if (hargaPasarBaru <= 0) throw new IllegalArgumentException("Harga pasar harus lebih dari 0.");
        if (usiaTahun < 0) throw new IllegalArgumentException("Usia pemakaian tidak boleh negatif.");
        this.kodeBarang = kodeBarang;
        this.tipe = tipe;
        this.merk = merk;
        this.hargaPasarBaru = hargaPasarBaru;
        this.usiaTahun = usiaTahun;
    }

    @Override public String getKodeBarang() { return kodeBarang; }
    @Override public String getJenis() { return "Elektronik"; }
    @Override public String getDeskripsi() { return tipe + " " + merk + " (" + usiaTahun + " thn)"; }
    @Override public double getRasioPinjaman() { return 0.70; }

    @Override
    public double getTaksiran() {
        double faktor = Math.max(0.20, 1.0 - 0.20 * usiaTahun);
        return hargaPasarBaru * faktor;
    }

    @Override
    public Map<String, String> getRincian() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("Kode:", kodeBarang);
        m.put("Jenis:", tipe.toString());
        m.put("Merk/Model:", merk);
        m.put("Harga Baru:", Jaminan.formatRupiah(hargaPasarBaru));
        m.put("Usia Pakai:", usiaTahun + " Tahun");
        return m;
    }
}
