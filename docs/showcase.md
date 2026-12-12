# Berkas Showcase — Galerio

**Judul:** Galerio: Sistem Informasi Galeri dan Penjualan Karya Seni
**Kategori:** Desktop Application
**Repositori:** https://github.com/maharanihumaira09-cmyk/galerio-2505181105
**Video demo (YouTube, maks. 3 menit):** https://youtu.be/3bIA3gTW754
**Video demo (YouTube, maks. 3 menit):** <tempel tautan setelah diunggah>

## Deskripsi (3 paragraf)

Galeri seni kecil sering mencatat karya, seniman, dan pembeli secara terpisah di buku atau lembar kerja. Akibatnya stok mudah tidak sinkron:
karya yang sudah terjual masih ditawarkan, ongkos kirim dihitung dengan perkiraan, dan rekap penjualan harus disusun ulang setiap akhir bulan.

Galerio menyatukan semuanya dalam satu aplikasi desktop berbasis Java Swing dan MySQL. Petugas mengelola katalog bergambar untuk lukisan, patung, dan karya digital,
lalu memproses penjualan lewat kasir. Aplikasi menghitung ongkos kirim yang berbeda untuk tiap jenis karya, menerapkan aturan diskon yang bisa diganti,
dan mencatat nota dalam satu transaksi basis data sehingga karya otomatis berstatus Terjual dan tidak dapat dijual dua kali.

Pengguna utamanya adalah petugas dan pemilik galeri atau kolektif seniman yang menjual karya langsung kepada kolektor. Dasbor memperlihatkan pendapatan per jenis karya,
sedangkan riwayat penjualan dapat diekspor ke CSV untuk dilaporkan atau dibuka di Excel.

## Tangkapan layar (ambil ulang di Windows memakai data MySQL milikmu)
1. `docs/screenshot/1_dasbor.png`  2. `2_katalog.png`  3. `3_detail_karya.png`  4. `4_kasir.png`  5. `5_nota.png`  (+ `6_riwayat.png`)

## Thumbnail
`docs/thumbnail_1200x630.png` (1200 x 630 piksel)

## Naskah video demo (± 2 menit 50 detik, rekam layar + suara)
| Waktu | Layar | Ucapkan |
|---|---|---|
| 0:00–0:15 | Dasbor | "Halo, saya Maharani. Ini Galerio, sistem informasi galeri dan penjualan karya seni. Masalahnya: galeri kecil mencatat karya dan penjualan terpisah sehingga stok sering tidak sinkron." |
| 0:15–0:40 | Katalog: cari "senja", ganti urutan harga, centang "hanya tersedia" | "Katalog menampilkan karya bergambar. Bisa dicari berdasarkan judul atau seniman, disaring berdasarkan jenis dan ketersediaan, dan diurutkan." |
| 0:40–1:05 | Klik karya → Ubah / Tambah Karya | "Setiap karya punya jenis berbeda: lukisan, patung, karya digital. Formulir menyesuaikan isian khusus, dan masukan yang salah ditolak dengan pesan yang jelas." |
| 1:05–1:20 | Menu Seniman dan Pembeli | "Data seniman dan pembeli juga bisa ditambah, diubah, dan dihapus. Seniman yang masih punya karya tidak bisa dihapus agar data tetap utuh." |
| 1:20–2:10 | Penjualan: pilih pembeli, centang 3 karya, ganti aturan diskon, Proses | "Ini alur utama. Saya pilih pembeli dan tiga karya. Ongkos kirim dihitung berbeda per jenis, lukisan dari luas kanvas, patung dari berat, karya digital gratis. Aturan diskon bisa diganti dan total langsung berubah. Saat diproses, nota dan perubahan status disimpan dalam satu transaksi." |
| 2:10–2:30 | Nota → Riwayat → Ekspor CSV | "Nota bisa disimpan, dan riwayat bisa diekspor ke CSV untuk laporan." |
| 2:30–2:50 | Dasbor lagi | "Dasbor langsung menunjukkan karya terjual dan pendapatan per jenis. Kode lengkap ada di GitHub. Terima kasih." |

## Naskah presentasi demo day (7 menit)
1. **Latar belakang (1 menit)**: masalah stok tidak sinkron dan ongkir perkiraan; pengguna petugas galeri.
2. **Rancangan (2,5 menit)**: tampilkan class diagram; `Karya` abstract dengan 3 turunan dan interface `DapatDikirim` hanya untuk yang dikirim fisik;
   MVC (model, basisdata, controller, gui); 4 pattern dan alasan masing-masing; tabel basis data dan relasinya.
3. **Alur utama (3 menit)**: satu penjualan dari awal sampai nota, lalu tunjukkan karya yang sama ditolak bila dijual lagi.
4. **Penutup (30 detik)**: pengujian JUnit, JAR di Releases, keterbatasan dan rencana pengembangan.
