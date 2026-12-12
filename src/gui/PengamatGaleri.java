package gui;

/**
 * Pengamat perubahan data galeri (pattern Observer): tampilan memperbarui diri saat dipanggil.
 *
 * Alasan dipilih: satu perubahan data, misalnya karya terjual, harus tampak serentak di katalog,
 * dasbor, kasir, dan riwayat tanpa controller mengenal satu per satu panel tersebut.
 * Controller cukup memanggil galeriBerubah() pada semua pengamat yang terdaftar.
 * Dua kemungkinan nyata: panel baru ditambahkan (misalnya panel laporan bulanan), dan satu
 * panel dibuang dari jendela; keduanya cukup mendaftar atau mencabut diri tanpa mengubah controller.
 */
// Dibantu AI (Claude): pola Observer dengan komentar alasan tiga kalimat dan dua kemungkinan nyata.
public interface PengamatGaleri {

    /** @param pesan ringkasan perubahan untuk ditampilkan di bilah status */
    void galeriBerubah(String pesan);
}
