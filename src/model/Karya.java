package model;

import eksepsi.KaryaSudahTerjualException;

/**
 * Induk semua karya yang dipajang di galeri. Perbedaan perilaku antarjenis (biaya pengiriman,
 * ukuran) diserahkan kepada turunannya lewat method abstract, sehingga kode lain cukup
 * memanggil method yang sama tanpa memeriksa jenis objeknya.
 */
// Dibantu AI (Claude): rancangan abstract class dan polimorfisme (syarat teknis 1 dan 2).
public abstract class Karya {

    private final String kode;
    private final String judul;
    private final String idSeniman;      // asosiasi ke Seniman lewat kunci
    private final int tahun;
    private final long harga;
    private final String deskripsi;
    private final String berkasGambar;
    private StatusKarya status = StatusKarya.TERSEDIA;

    protected Karya(String kode, String judul, String idSeniman, int tahun, long harga,
                    String deskripsi, String berkasGambar) {
        this.kode = kode;
        this.judul = judul;
        this.idSeniman = idSeniman;
        this.tahun = tahun;
        this.harga = harga;
        this.deskripsi = deskripsi;
        this.berkasGambar = berkasGambar;
    }

    /** Nama jenis untuk ditampilkan dan disimpan, misalnya "Lukisan". */
    public abstract String jenis();

    /** Biaya kirim dalam rupiah. Berbeda untuk setiap jenis karya. */
    public abstract long biayaPengiriman();

    /** Ukuran dalam bentuk teks siap tampil, misalnya "80 x 60 cm". */
    public abstract String ukuranTeks();

    /**
     * Dua nilai khusus jenis ini dalam bentuk teks, dipakai untuk mengisi formulir ubah
     * dan untuk menyimpan ke basis data tanpa memeriksa jenis objek.
     */
    public abstract String[] atributKhusus();

    public boolean siapDijual() {
        return status == StatusKarya.TERSEDIA;
    }

    /**
     * Menandai karya sebagai terjual.
     *
     * Karya bersifat unik: hanya ada satu dan hanya boleh dijual satu kali. Karena itu
     * pemanggilan kedua pada karya yang sama ditolak, bukan diabaikan diam-diam, supaya
     * kesalahan penjualan ganda langsung terlihat.
     *
     * @throws KaryaSudahTerjualException bila status karya sudah terjual
     */
    // Dibantu AI (Claude): JavaDoc menjelaskan aturan karya unik, bukan mengulang nama method.
    public void tandaiTerjual() throws KaryaSudahTerjualException {
        if (!siapDijual()) {
            throw new KaryaSudahTerjualException(kode, judul);
        }
        status = StatusKarya.TERJUAL;
    }

    public String getKode() { return kode; }
    public String getJudul() { return judul; }
    public String getIdSeniman() { return idSeniman; }
    public int getTahun() { return tahun; }
    public long getHarga() { return harga; }
    public String getDeskripsi() { return deskripsi; }
    public String getBerkasGambar() { return berkasGambar; }
    public StatusKarya getStatus() { return status; }
    public void setStatus(StatusKarya status) { this.status = status; }

    @Override
    public String toString() {
        return judul + " (" + kode + ")";
    }
}
