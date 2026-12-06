package com.mycompany.mavenproject2;

import java.time.LocalDateTime;

/**
 * Satu baris catatan aktivitas (audit log) pada sistem pegadaian.
 * Objek ini tidak dapat diubah (immutable) setelah dibuat.
 */
public class LogTransaksi {

    /** Jenis aktivitas yang dicatat. */
    public enum Aksi {
        NASABAH_BARU("Nasabah Baru"),
        GADAI_BARU("Gadai Baru"),
        BAYAR_ANGSURAN("Bayar Angsuran"),
        PELUNASAN("Pelunasan"),
        DITOLAK("Ditolak");

        private final String label;
        Aksi(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private final LocalDateTime waktu;
    private final Aksi aksi;
    private final String idTransaksi;
    private final String nik;
    private final String namaNasabah;
    private final double nominal;
    private final String keterangan;

    /**
     * @param aksi Jenis aktivitas.
     * @param idTransaksi ID transaksi terkait ("-" bila tidak ada).
     * @param nasabah Nasabah terkait.
     * @param nominal Nominal uang yang terlibat (0 bila tidak ada).
     * @param keterangan Penjelasan singkat aktivitas.
     */
    public LogTransaksi(Aksi aksi, String idTransaksi, Nasabah nasabah, double nominal, String keterangan) {
        this.waktu = LocalDateTime.now();
        this.aksi = aksi;
        this.idTransaksi = idTransaksi;
        this.nik = nasabah.getNik();
        this.namaNasabah = nasabah.getNama();
        this.nominal = nominal;
        this.keterangan = keterangan;
    }

    public LocalDateTime getWaktu() { return waktu; }
    public Aksi getAksi() { return aksi; }
    public String getIdTransaksi() { return idTransaksi; }
    public String getNik() { return nik; }
    public String getNamaNasabah() { return namaNasabah; }
    public double getNominal() { return nominal; }
    public String getKeterangan() { return keterangan; }
}
