package model;

import eksepsi.DataTidakValidException;

/**
 * Pabrik objek karya (pattern Factory Method statis): satu-satunya tempat yang tahu
 * subclass Karya mana yang dibuat untuk teks jenis tertentu.
 *
 * Alasan dipilih: basis data dan formulir hanya menyimpan jenis sebagai teks, sehingga
 * pembuatan objek harus terpusat agar tidak tersebar sebagai if-else di banyak kelas.
 * Dua kemungkinan nyata: galeri menambah jenis "Fotografi", atau jenis lama berganti nama;
 * cukup satu case di method buat() yang diubah.
 */
// Dibantu AI (Claude): Factory untuk membangun Karya dari data teks tanpa instanceof.
public final class PabrikKarya {

    public static final String[] DAFTAR_JENIS = {"Lukisan", "Patung", "Karya Digital"};

    private PabrikKarya() {
    }

    /**
     * @param attr1 nilai khusus pertama (panjang / berat / ukuran MB)
     * @param attr2 nilai khusus kedua (lebar / tinggi / format)
     * @throws DataTidakValidException bila jenis tidak dikenal atau angka khusus tidak terbaca
     */
    public static Karya buat(String jenis, String kode, String judul, String idSeniman, int tahun,
                             long harga, String deskripsi, String berkasGambar,
                             String attr1, String attr2) throws DataTidakValidException {
        try {
            return switch (jenis) {
                case "Lukisan" -> new Lukisan(kode, judul, idSeniman, tahun, harga, deskripsi,
                        berkasGambar, Integer.parseInt(attr1.trim()), Integer.parseInt(attr2.trim()));
                case "Patung" -> new Patung(kode, judul, idSeniman, tahun, harga, deskripsi,
                        berkasGambar, Double.parseDouble(attr1.trim().replace(',', '.')),
                        Integer.parseInt(attr2.trim()));
                case "Karya Digital" -> new KaryaDigital(kode, judul, idSeniman, tahun, harga,
                        deskripsi, berkasGambar, Double.parseDouble(attr1.trim().replace(',', '.')),
                        attr2.trim());
                default -> throw new DataTidakValidException("Jenis karya tidak dikenal: " + jenis);
            };
        } catch (NumberFormatException e) {
            throw new DataTidakValidException("Ukuran khusus karya harus berupa angka.");
        }
    }
}
