# Penjelasan Kode Galerio (untuk persiapan tanya jawab)

Dosen boleh meminta penjelasan baris mana pun. Pahami alur berikut, bukan menghafal.

## Alur utama: satu penjualan
1. `PanelPenjualan` mengumpulkan pembeli, karya yang dicentang, dan aturan diskon dari combo box.
2. `KontrolGaleri.susunNota(...)`: menjumlahkan `harga` dan `biayaPengiriman()` tiap karya, memanggil `aturan.hitung(subtotal, jumlah)` untuk diskon, membuat objek `Penjualan`.
3. Tombol Proses memanggil `KontrolGaleri.proses(nota)` lewat `KerjaLatar` (SwingWorker) agar jendela tidak membeku.
4. `proses`: memanggil `tandaiTerjual()` pada tiap karya (melempar `KaryaSudahTerjualException` bila sudah terjual), lalu `PenjualanDAO.simpan(nota)`.
5. `PenjualanDAOMySQL.simpan`: `setAutoCommit(false)` → INSERT penjualan → untuk tiap karya `UPDATE ... WHERE status='TERSEDIA'` (bila 0 baris berubah berarti sudah dijual petugas lain → exception) → INSERT detail → `commit()`. Kegagalan apa pun → `rollback()`.
6. Controller memuat ulang data lalu memanggil semua `PengamatGaleri`; panel menyegarkan diri lewat `SwingUtilities.invokeLater`.

## Per paket
- **model**: `Karya` abstract menyimpan data bersama; `jenis()`, `biayaPengiriman()`, `ukuranTeks()`, `atributKhusus()` abstract sehingga controller dan DAO memproses `List<Karya>` tanpa `instanceof` (polimorfisme). `DapatDikirim` hanya dipasang pada `Lukisan` dan `Patung` karena karya digital tidak dikirim fisik. `Penjualan` memuat daftar `DetailPenjualan` (komposisi: detail tidak berarti tanpa nota). `PabrikKarya` membangun subclass dari teks jenis.
- **Rumus ongkir**: Lukisan = round((1,0 + panjang×lebar/5000) × 12.000); Patung = round((berat + 2,0) × 18.000) + 50.000; Digital = 0. Contoh 80×60 cm → 1,96 kg → Rp 23.520.
- **aturan** (Strategy): `AturanDiskon.hitung(subtotal, jumlahKarya)`. Paket koleksi: 10% mulai 3 karya. Pameran: 5%. Tanpa diskon: 0. Alasan: aturan promo sering berganti dan tidak boleh mengubah kelas `Penjualan`.
- **eksepsi**: `GalerioException` (checked) dengan 4 turunan; pesan berbahasa awam. `Pesan.galat` memilih judul dialog sesuai jenis kesalahan.
- **basisdata**: `DAO<T>` generic; implementasi MySQL memakai `PreparedStatement` dan try-with-resources. Implementasi Memori dipakai tes dan mode demo. `KoneksiDB` Singleton, `DAOFactory` memilih sumber data.
- **gui**: `KontrolGaleri` tidak mengimpor Swing sama sekali (dapat diuji tanpa tampilan). `KartuKarya` dan `PanelDasbor` memakai `paintComponent` kustom. `LayoutKartu` menghitung jumlah kolom dari lebar jendela. `PanelCrud<T>` dipakai ulang oleh seniman dan pembeli.

## Pertanyaan yang mungkin muncul
- *Mengapa `tandaiTerjual` melempar exception?* Karya itu unik; menjual dua kali adalah kesalahan aturan bisnis, bukan sekadar nilai false.
- *Mengapa `UPDATE ... WHERE status='TERSEDIA'`?* Mencegah dua petugas menjual karya yang sama bersamaan; basis data menjadi penjaga terakhir.
- *Mengapa transaksi?* Nota, detail, dan status harus berhasil bersama; tanpa itu nota bisa tercatat tetapi karya masih tersedia.
- *Mengapa DAO Memori?* Menguji aturan tanpa MySQL, dan mode demo bila basis data belum menyala.
- *Mengapa `PenjualanDAO.perbarui/hapus` ditolak?* Nota adalah catatan keuangan, tidak boleh diubah diam-diam.
- *Di mana Collection dan lambda?* `cari(...)` dengan `Comparator` (urutan), `stream().filter` di DAO memori dan statistik, `Map` di `pendapatanPerJenis()`.
- *Di mana `instanceof`?* Hanya di `Pesan.galat` untuk memilih judul dialog dari satu eksepsi, bukan di perulangan koleksi.
