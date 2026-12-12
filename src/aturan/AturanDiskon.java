package aturan;

/**
 * Kebijakan diskon galeri (pattern Strategy).
 *
 * Alasan dipilih: kebijakan diskon galeri berubah mengikuti musim dan acara, sehingga
 * rumusnya dipisah dari kelas yang menghitung penjualan. Dengan begitu kebijakan baru cukup
 * ditambahkan sebagai kelas baru tanpa mengubah kode yang sudah berjalan dan teruji.
 * Dua kemungkinan nyata yang membuatnya perlu: galeri memberi potongan paket bagi kolektor
 * yang membeli tiga karya atau lebih, dan galeri memberi potongan tetap pada masa pameran.
 */
// Dibantu AI (Claude): komentar alasan tiga kalimat dan dua kemungkinan nyata (syarat teknis 7).
public interface AturanDiskon {

    /**
     * @param subtotal     jumlah harga seluruh karya, dalam rupiah
     * @param jumlahKarya  banyaknya karya pada penjualan
     * @return besar potongan dalam rupiah, nol bila tidak berlaku
     */
    long hitung(long subtotal, int jumlahKarya);

    String nama();
}
