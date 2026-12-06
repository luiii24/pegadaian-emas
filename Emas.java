package com.mycompany.mavenproject2;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jaminan berupa perhiasan atau logam mulia emas.
 * Taksiran = berat * 1.000.000 * (karat / 24), plafon 85% dari taksiran.
 *
 * @author lui
 */
public class Emas implements Jaminan {
    private final String kodeBarang;
    private final double berat;
    private final int karat;

    /**
     * @param kodeBarang Kode unik barang (misal: LM01).
     * @param berat Berat emas dalam gram (harus lebih dari 0).
     * @param karat Kadar karat emas (1 sampai 24).
     * @throws IllegalArgumentException Jika berat atau karat tidak valid.
     */
    public Emas(String kodeBarang, double berat, int karat) {
        if (kodeBarang == null || kodeBarang.isBlank()) throw new IllegalArgumentException("Kode barang wajib diisi.");
        if (berat <= 0) throw new IllegalArgumentException("Berat emas harus lebih dari 0 gram.");
        if (karat < 1 || karat > 24) throw new IllegalArgumentException("Karat harus di antara 1 sampai 24.");
        this.kodeBarang = kodeBarang;
        this.berat = berat;
        this.karat = karat;
    }

    @Override public String getKodeBarang() { return kodeBarang; }
    @Override public String getJenis() { return "Emas"; }
    @Override public String getDeskripsi() { return "Emas " + karat + " Karat, " + berat + " gr"; }
    @Override public double getRasioPinjaman() { return 0.85; }

    /** @return Berat emas dalam gram. */
    public double getBerat() { return berat; }

    /** @return Kadar karat emas. */
    public int getKarat() { return karat; }

    @Override
    public double getTaksiran() {
        return berat * 1000000 * ((double) karat / 24);
    }

    @Override
    public Map<String, String> getRincian() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("Kode:", kodeBarang);
        m.put("Karat:", karat + " Karat");
        m.put("Berat:", berat + " gr");
        return m;
    }
}
