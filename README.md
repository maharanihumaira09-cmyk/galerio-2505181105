# Galerio — Sistem Informasi Galeri dan Penjualan Karya Seni

![Thumbnail Galerio](docs/thumbnail_1200x630.png)

Proyek Mandiri **Praktik PBO II (PLMKK308)** · D-4 TRPL Politeknik Negeri Medan
Pembuat: **Maharani (NIM 2505181105)** · Kategori: Sistem Informasi

## 1. Deskripsi

Galeri seni kecil biasanya mencatat karya, seniman, dan pembeli di buku atau lembar kerja terpisah. Akibatnya
stok karya mudah tidak sinkron: karya yang sudah terjual masih ditawarkan, ongkos kirim dihitung dengan
perkiraan, dan rekap penjualan harus disusun ulang setiap akhir bulan.

**Galerio** menyatukan semuanya dalam satu aplikasi desktop. Petugas galeri mengelola katalog karya
(lukisan, patung, karya digital), data seniman, dan data pembeli. Saat penjualan, aplikasi menghitung subtotal,
ongkos kirim yang berbeda untuk tiap jenis karya, dan diskon sesuai aturan yang dipilih, lalu mencatat nota
dalam satu transaksi basis data sehingga karya otomatis berstatus *Terjual* dan tidak dapat dijual dua kali.
Dasbor menampilkan ringkasan pendapatan, dan riwayat penjualan dapat diekspor ke CSV.

Pengguna utamanya adalah petugas dan pemilik galeri atau kolektif seniman yang menjual karya langsung
kepada kolektor.

## 2. Fitur

- **Katalog bergambar** dengan pencarian (judul atau seniman), penyaring jenis, penyaring ketersediaan, dan pengurutan.
- **CRUD lengkap** untuk karya, seniman, dan pembeli dengan validasi masukan dan pesan kesalahan yang mudah dipahami.
- **Kasir**: pilih pembeli, centang beberapa karya, pilih aturan diskon, lihat rincian harga langsung, proses penjualan.
- **Transaksi basis data** (commit/rollback): nota, detail nota, dan perubahan status karya berhasil bersama atau batal bersama.
- **Polimorfisme**: ongkos kirim lukisan (berdasarkan luas kanvas), patung (berat dan biaya tetap), dan karya digital (gratis) dihitung berbeda.
- **Dasbor** dengan diagram batang pendapatan per jenis karya.
- **Riwayat dan nota**: lihat nota, simpan nota ke `.txt`, ekspor laporan ke CSV (dapat dibuka di Excel).
- **Mode demo** tanpa MySQL (`java -jar Galerio.jar --demo`) dan tawaran otomatis bila MySQL tidak menyala.

## 3. Cara Menjalankan

**Kebutuhan:** JDK 17 atau lebih baru, XAMPP (MySQL/MariaDB), MySQL Connector/J (folder `lib`).

1. Nyalakan **MySQL** di XAMPP Control Panel (matikan layanan *MySQL80* Windows bila bentrok di port 3306).
2. Buka `http://localhost/phpmyadmin` → **Import** → pilih `galerio.sql` → **Go**. Basis data `galerio` terbentuk beserta data contoh.
3. Jalankan salah satu:
   - **JAR rilis**: unduh `Galerio.jar` dan folder `lib` dari [GitHub Releases](../../releases), simpan sejajar, lalu `java -jar Galerio.jar`.
   - **NetBeans**: buka proyek, tambahkan library *MySQL JDBC Driver*, set Main Class `AplikasiGalerio`, tekan Run.
4. Pengaturan koneksi bawaan: `root` tanpa kata sandi pada `localhost:3306`. Untuk mengubahnya, buat `galerio.properties`
   di folder tempat aplikasi dijalankan:
   ```
   url=jdbc:mysql://localhost:3306/galerio?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta
   pengguna=root
   kataSandi=
   ```
5. Pengujian: jalankan folder `test` dengan JUnit 5 (klik kanan proyek → *Test*).

## 4. Struktur Paket

```
src/
├─ AplikasiGalerio.java      titik masuk, memilih MySQL atau mode demo
├─ model/                    Karya (abstract), Lukisan, Patung, KaryaDigital, DapatDikirim,
│                            Seniman, Pembeli, Penjualan, DetailPenjualan, StatusKarya, PabrikKarya
├─ aturan/                   AturanDiskon (Strategy): TanpaDiskon, DiskonPaketKoleksi, DiskonPameran
├─ eksepsi/                  GalerioException + 4 turunan
├─ basisdata/                DAO<T>, KaryaDAO..PenjualanDAO, implementasi MySQL dan Memori,
│                            KoneksiDB (Singleton), DAOFactory (Factory), DataContoh
├─ berkas/                   EksporLaporan (CSV dan nota teks)
├─ gui/                      KontrolGaleri (Controller), PengamatGaleri (Observer), JendelaUtama,
│                            panel, dialog, KerjaLatar (SwingWorker), komponen kustom
├─ util/                     FormatUang
└─ gambar/                   gambar karya contoh
test/                        pengujian JUnit 5 (model, aturan, controller, berkas)
galerio.sql                  skrip tabel dan data contoh
docs/                        class diagram akhir, tangkapan layar, thumbnail, bahan showcase
```

![Class diagram akhir](docs/diagram_kelas_akhir.png)

**Design pattern dan alasannya** (komentar lengkap ada di kode): *Strategy* (`AturanDiskon`) agar aturan diskon baru tidak mengubah kode nota;
*Singleton* (`KoneksiDB`) agar pengaturan basis data satu sumber; *Factory* (`DAOFactory`, `PabrikKarya`) agar controller tidak tahu sumber data dan
pembuatan jenis karya terpusat; *Observer* (`PengamatGaleri`) agar semua panel segar serentak tanpa controller mengenal tiap panel.

## 5. Atribusi AI

Proyek ini dikerjakan dengan bantuan AI generatif (Claude, Anthropic) sesuai aturan mata kuliah. Setiap kode yang dibantu AI diberi komentar
`// Dibantu AI (Claude): ...` tepat di atasnya. Ringkasan bagian yang dibantu:

| Bagian | Dibantu untuk |
|---|---|
| `model/*`, `aturan/*`, `eksepsi/*` | Rancangan hierarki kelas, rumus ongkos kirim, JavaDoc aturan |
| `basisdata/*` | Pola DAO generic, PreparedStatement, transaksi commit/rollback, Singleton dan Factory |
| `gui/KontrolGaleri`, `PengamatGaleri` | Controller bebas Swing dan Observer |
| `gui/*` (tampilan) | Tata letak, komponen kustom (kartu, diagram), `SwingWorker` |
| `berkas/EksporLaporan` | Ekspor CSV dan susunan teks nota |
| `test/*` | Rancangan kasus uji dan nilai batas |
| `gambar/*` | Gambar karya contoh dibuat dengan skrip, bukan karya seniman nyata |
| `galerio.sql`, `README.md`, `docs/*` | Skrip basis data dan penyusunan dokumen |

Tema, penentuan nama, pengujian di komputer sendiri, dan penjelasan kode saat demo adalah tanggung jawab pembuat.
