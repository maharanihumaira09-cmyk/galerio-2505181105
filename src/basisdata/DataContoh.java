package basisdata;

import eksepsi.GalerioException;
import model.KaryaDigital;
import model.Lukisan;
import model.Patung;
import model.Pembeli;
import model.Seniman;

/** Data awal galeri. Nilainya sama dengan isi galerio.sql agar kedua mode tampil identik. */
public final class DataContoh {

    private DataContoh() {
    }

    public static void isi(PaketDAO dao) throws GalerioException {
        dao.seniman().simpan(new Seniman("SN-01", "Raden Wirasena", "Yogyakarta"));
        dao.seniman().simpan(new Seniman("SN-02", "Maya Kartika", "Bandung"));
        dao.seniman().simpan(new Seniman("SN-03", "Dewa Laksana", "Ubud, Bali"));
        dao.seniman().simpan(new Seniman("SN-04", "Sari Nareswari", "Medan"));

        dao.karya().simpan(new Lukisan("KR-001", "Senja di Tepi Merapi", "SN-01", 2023, 4500000,
                "Cat minyak di atas kanvas yang menangkap cahaya jingga terakhir di lereng Merapi.",
                "senja.png", 80, 60));
        dao.karya().simpan(new Lukisan("KR-002", "Hutan Hujan Kalimantan", "SN-02", 2022, 6200000,
                "Lapisan hijau hutan tropis yang rapat, dilukis dengan sapuan palet yang tebal.",
                "hutan.png", 100, 70));
        dao.karya().simpan(new Lukisan("KR-003", "Pasar Terapung", "SN-04", 2024, 3800000,
                "Suasana pagi pasar di atas sungai dengan perahu-perahu berwarna cerah.",
                "pasar.png", 70, 50));
        dao.karya().simpan(new Patung("KR-004", "Penari Kecak", "SN-03", 2021, 9500000,
                "Patung kayu jati bergaya Bali yang menggambarkan gerak penari dalam lingkaran.",
                "penari.png", 6.5, 55));
        dao.karya().simpan(new Patung("KR-005", "Garuda Muda", "SN-03", 2023, 12000000,
                "Patung perunggu burung garuda dengan sayap setengah terbuka.",
                "garuda.png", 8.0, 40));
        dao.karya().simpan(new KaryaDigital("KR-006", "Neon Batik", "SN-02", 2024, 1500000,
                "Motif batik parang yang diolah menjadi cahaya neon, dijual dalam resolusi cetak.",
                "neon.png", 48.5, "PNG"));
        dao.karya().simpan(new KaryaDigital("KR-007", "Samudra Digital", "SN-04", 2025, 1800000,
                "Gelombang laut generatif berlapis warna gradasi biru dan toska.",
                "samudra.png", 62.0, "TIFF"));
        dao.karya().simpan(new Lukisan("KR-008", "Rumah Gadang Senja", "SN-04", 2020, 5100000,
                "Siluet rumah gadang di bawah langit ungu menjelang malam.",
                "gadang.png", 90, 60));

        dao.pembeli().simpan(new Pembeli("PB-01", "Annisa Putri", "annisa@contoh.id"));
        dao.pembeli().simpan(new Pembeli("PB-02", "Budi Santoso", "budi@contoh.id"));
        dao.pembeli().simpan(new Pembeli("PB-03", "Citra Lestari", "citra@contoh.id"));
    }
}
