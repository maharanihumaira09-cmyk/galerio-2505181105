-- =====================================================================
-- Galerio - Sistem Informasi Galeri dan Penjualan Karya Seni
-- Skrip pembuatan basis data MySQL / MariaDB (XAMPP).
-- Cara pakai: phpMyAdmin > Import > pilih berkas ini, atau
--   mysql -u root < galerio.sql
-- =====================================================================

DROP DATABASE IF EXISTS galerio;
CREATE DATABASE galerio CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE galerio;

CREATE TABLE seniman (
    id    VARCHAR(10)  NOT NULL PRIMARY KEY,
    nama  VARCHAR(100) NOT NULL,
    asal  VARCHAR(100) NOT NULL DEFAULT ''
) ENGINE=InnoDB;

CREATE TABLE pembeli (
    id     VARCHAR(10)  NOT NULL PRIMARY KEY,
    nama   VARCHAR(100) NOT NULL,
    email  VARCHAR(120) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- atribut1 dan atribut2 menyimpan ukuran khusus tiap jenis karya:
--   Lukisan       : panjang (cm), lebar (cm)
--   Patung        : berat (kg), tinggi (cm)
--   Karya Digital : ukuran berkas (MB), format
CREATE TABLE karya (
    kode           VARCHAR(10)  NOT NULL PRIMARY KEY,
    jenis          VARCHAR(20)  NOT NULL,
    judul          VARCHAR(150) NOT NULL,
    id_seniman     VARCHAR(10)  NOT NULL,
    tahun          INT          NOT NULL,
    harga          BIGINT       NOT NULL,
    deskripsi      TEXT,
    berkas_gambar  VARCHAR(80)  NOT NULL,
    status         VARCHAR(10)  NOT NULL DEFAULT 'TERSEDIA',
    atribut1       VARCHAR(30)  NOT NULL,
    atribut2       VARCHAR(30)  NOT NULL,
    CONSTRAINT fk_karya_seniman FOREIGN KEY (id_seniman) REFERENCES seniman (id),
    CONSTRAINT ck_karya_jenis  CHECK (jenis IN ('Lukisan', 'Patung', 'Karya Digital')),
    CONSTRAINT ck_karya_status CHECK (status IN ('TERSEDIA', 'TERJUAL')),
    CONSTRAINT ck_karya_harga  CHECK (harga > 0)
) ENGINE=InnoDB;

CREATE TABLE penjualan (
    nomor        VARCHAR(10)  NOT NULL PRIMARY KEY,
    tanggal      DATE         NOT NULL,
    id_pembeli   VARCHAR(10)  NOT NULL,
    nama_aturan  VARCHAR(80)  NOT NULL,
    ongkir       BIGINT       NOT NULL DEFAULT 0,
    diskon       BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT fk_penjualan_pembeli FOREIGN KEY (id_pembeli) REFERENCES pembeli (id)
) ENGINE=InnoDB;

CREATE TABLE detail_penjualan (
    nomor            VARCHAR(10) NOT NULL,
    kode_karya       VARCHAR(10) NOT NULL,
    harga_saat_jual  BIGINT      NOT NULL,
    PRIMARY KEY (nomor, kode_karya),
    CONSTRAINT fk_detail_penjualan FOREIGN KEY (nomor) REFERENCES penjualan (nomor),
    CONSTRAINT fk_detail_karya     FOREIGN KEY (kode_karya) REFERENCES karya (kode)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Data awal (sama dengan mode demo di aplikasi)
-- ---------------------------------------------------------------------
INSERT INTO seniman (id, nama, asal) VALUES
 ('SN-01', 'Raden Wirasena', 'Yogyakarta'),
 ('SN-02', 'Maya Kartika',   'Bandung'),
 ('SN-03', 'Dewa Laksana',   'Ubud, Bali'),
 ('SN-04', 'Sari Nareswari', 'Medan');

INSERT INTO karya (kode, jenis, judul, id_seniman, tahun, harga, deskripsi, berkas_gambar, status, atribut1, atribut2) VALUES
 ('KR-001', 'Lukisan', 'Senja di Tepi Merapi', 'SN-01', 2023, 4500000,
  'Cat minyak di atas kanvas yang menangkap cahaya jingga terakhir di lereng Merapi.', 'senja.png', 'TERSEDIA', '80', '60'),
 ('KR-002', 'Lukisan', 'Hutan Hujan Kalimantan', 'SN-02', 2022, 6200000,
  'Lapisan hijau hutan tropis yang rapat, dilukis dengan sapuan palet yang tebal.', 'hutan.png', 'TERSEDIA', '100', '70'),
 ('KR-003', 'Lukisan', 'Pasar Terapung', 'SN-04', 2024, 3800000,
  'Suasana pagi pasar di atas sungai dengan perahu-perahu berwarna cerah.', 'pasar.png', 'TERSEDIA', '70', '50'),
 ('KR-004', 'Patung', 'Penari Kecak', 'SN-03', 2021, 9500000,
  'Patung kayu jati bergaya Bali yang menggambarkan gerak penari dalam lingkaran.', 'penari.png', 'TERSEDIA', '6.5', '55'),
 ('KR-005', 'Patung', 'Garuda Muda', 'SN-03', 2023, 12000000,
  'Patung perunggu burung garuda dengan sayap setengah terbuka.', 'garuda.png', 'TERSEDIA', '8.0', '40'),
 ('KR-006', 'Karya Digital', 'Neon Batik', 'SN-02', 2024, 1500000,
  'Motif batik parang yang diolah menjadi cahaya neon, dijual dalam resolusi cetak.', 'neon.png', 'TERSEDIA', '48.5', 'PNG'),
 ('KR-007', 'Karya Digital', 'Samudra Digital', 'SN-04', 2025, 1800000,
  'Gelombang laut generatif berlapis warna gradasi biru dan toska.', 'samudra.png', 'TERSEDIA', '62.0', 'TIFF'),
 ('KR-008', 'Lukisan', 'Rumah Gadang Senja', 'SN-04', 2020, 5100000,
  'Siluet rumah gadang di bawah langit ungu menjelang malam.', 'gadang.png', 'TERSEDIA', '90', '60');

INSERT INTO pembeli (id, nama, email) VALUES
 ('PB-01', 'Annisa Putri',  'annisa@contoh.id'),
 ('PB-02', 'Budi Santoso',  'budi@contoh.id'),
 ('PB-03', 'Citra Lestari', 'citra@contoh.id');

-- Tiga nota contoh agar dasbor dan riwayat langsung terisi saat demo.
INSERT INTO penjualan (nomor, tanggal, id_pembeli, nama_aturan, ongkir, diskon) VALUES
 ('PJ-0001', '2026-12-01', 'PB-01', 'Paket koleksi (3 karya atau lebih, 10%)', 226520, 1550000),
 ('PJ-0002', '2026-12-03', 'PB-02', 'Tanpa diskon',                           28800,  0),
 ('PJ-0003', '2026-12-05', 'PB-03', 'Diskon pameran (5%)',                    0,      90000);

INSERT INTO detail_penjualan (nomor, kode_karya, harga_saat_jual) VALUES
 ('PJ-0001', 'KR-001', 4500000),
 ('PJ-0001', 'KR-004', 9500000),
 ('PJ-0001', 'KR-006', 1500000),
 ('PJ-0002', 'KR-002', 6200000),
 ('PJ-0003', 'KR-007', 1800000);

UPDATE karya SET status = 'TERJUAL' WHERE kode IN ('KR-001', 'KR-002', 'KR-004', 'KR-006', 'KR-007');
