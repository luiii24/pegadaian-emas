package com.mycompany.mavenproject2;

/**
 * Kelas yang menangani logika bisnis utama Pegadaian.
 * Bekerja terhadap tipe {@link Jaminan}, sehingga otomatis mendukung Emas, Elektronik, dan BPKB.
 *
 * @author lui
 */
public class Pegadaian {

    /**
     * Memproses penerimaan barang gadai dan menghasilkan kontrak transaksi baru.
     *
     * @param nasabah Nasabah yang mengajukan gadai.
     * @param jaminan Barang jaminan (Emas, BarangElektronik, atau Bpkb).
     * @param lamaAngsuran Tenor dalam bulan (hanya 3, 6, atau 12).
     * @return TransaksiGadai berisi seluruh rincian pembiayaan.
     * @throws IllegalArgumentException Jika tenor tidak valid atau jaminan tidak bernilai.
     */
    public TransaksiGadai terimaGadai(Nasabah nasabah, Jaminan jaminan, int lamaAngsuran) {
        if (lamaAngsuran != 3 && lamaAngsuran != 6 && lamaAngsuran != 12) {
            throw new IllegalArgumentException("Pilihan angsuran tidak valid. Hanya tersedia tenor 3, 6, atau 12 bulan.");
        }
        if (jaminan.getTaksiran() <= 0) {
            throw new IllegalArgumentException("Nilai taksiran jaminan tidak valid.");
        }
        return new TransaksiGadai(nasabah, jaminan, jaminan.getTaksiran(), jaminan.hitungPlafon(), lamaAngsuran);
    }
}
