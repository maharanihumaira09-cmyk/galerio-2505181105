package gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aturan.DiskonPaketKoleksi;
import aturan.TanpaDiskon;
import basisdata.DAOFactory;
import basisdata.DataContoh;
import basisdata.PaketDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KaryaSudahTerjualException;
import java.util.ArrayList;
import java.util.List;
import model.Karya;
import model.Lukisan;
import model.Penjualan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Dibantu AI (Claude): pengujian controller tanpa Swing dan tanpa MySQL (DAO memori).
class KontrolGaleriTest {

    private PaketDAO dao;
    private KontrolGaleri kontrol;

    @BeforeEach
    void siapkan() throws Exception {
        dao = DAOFactory.memori();
        DataContoh.isi(dao);
        kontrol = new KontrolGaleri(dao);
        kontrol.muat();
    }

    @Test
    void dataContohTermuat() {
        assertEquals(8, kontrol.jumlahKarya());
        assertEquals(8, kontrol.jumlahTersedia());
        assertEquals(0L, kontrol.totalPendapatan());
    }

    @Test
    void pencarianTidakPeduliHurufBesarKecilDanBisaCariNamaSeniman() {
        assertEquals(1, kontrol.cari("SENJA DI TEPI", "Semua", false).size());
        assertEquals(1, kontrol.cari("wirasena", "Semua", false).size());
        assertEquals(2, kontrol.cari("dewa laksana", "Semua", false).size());
    }

    @Test
    void urutanHargaTermurahDanTermahalBerlawanan() {
        var murah = kontrol.cari("", "Semua", false, java.util.Comparator.comparingLong(Karya::getHarga));
        var mahal = kontrol.cari("", "Semua", false,
                java.util.Comparator.comparingLong(Karya::getHarga).reversed());
        assertEquals("KR-006", murah.get(0).getKode());   // Rp 1.500.000
        assertEquals("KR-005", mahal.get(0).getKode());   // Rp 12.000.000
        assertEquals(murah.get(0).getKode(), mahal.get(mahal.size() - 1).getKode());
    }

    @Test
    void penyaringJenisDanKetersediaan() throws Exception {
        assertEquals(2, kontrol.cari("", "Patung", false).size());
        assertEquals(0, kontrol.cari("tidak ada", "Semua", false).size());
        Karya k = dao.karya().cariId("KR-004");
        var nota = kontrol.susunNota(dao.pembeli().cariId("PB-01"), List.of(k), new TanpaDiskon());
        kontrol.proses(nota);
        assertEquals(1, kontrol.cari("", "Patung", true).size());
    }

    @Test
    void notaMenjumlahkanOngkirSecaraPolimorfisDanMemakaiStrategiDiskon() throws Exception {
        List<Karya> pilih = List.of(dao.karya().cariId("KR-001"), dao.karya().cariId("KR-004"),
                dao.karya().cariId("KR-006"));
        Penjualan n = kontrol.susunNota(dao.pembeli().cariId("PB-01"), pilih, new DiskonPaketKoleksi());
        assertEquals(15_500_000L, n.subtotal());
        assertEquals(226_520L, n.getOngkir());      // 23.520 + 203.000 + 0
        assertEquals(1_550_000L, n.getDiskon());    // 10% dari 15.500.000
        assertEquals(14_176_520L, n.total());
    }

    @Test
    void duaKaryaBelumDapatDiskonPaket() throws Exception {
        List<Karya> pilih = List.of(dao.karya().cariId("KR-001"), dao.karya().cariId("KR-002"));
        assertEquals(0L, kontrol.susunNota(dao.pembeli().cariId("PB-01"), pilih,
                new DiskonPaketKoleksi()).getDiskon());
    }

    @Test
    void prosesMenandaiTerjualDanMencatatPendapatan() throws Exception {
        Penjualan n = kontrol.susunNota(dao.pembeli().cariId("PB-02"),
                List.of(dao.karya().cariId("KR-003")), new TanpaDiskon());
        kontrol.proses(n);
        assertEquals(7, kontrol.jumlahTersedia());
        assertEquals(1, kontrol.daftarPenjualan().size());
        assertEquals(n.total(), kontrol.totalPendapatan());
    }

    @Test
    void menjualKaryaYangSudahTerjualDitolakDanTidakMengubahData() throws Exception {
        Karya k = dao.karya().cariId("KR-005");
        kontrol.proses(kontrol.susunNota(dao.pembeli().cariId("PB-01"), List.of(k), new TanpaDiskon()));
        Penjualan kedua = kontrol.susunNota(dao.pembeli().cariId("PB-02"), List.of(k), new TanpaDiskon());
        assertThrows(KaryaSudahTerjualException.class, () -> kontrol.proses(kedua));
        assertEquals(1, kontrol.daftarPenjualan().size());
    }

    @Test
    void notaTanpaPembeliAtauTanpaKaryaDitolak() {
        assertThrows(DataTidakValidException.class,
                () -> kontrol.susunNota(null, List.of(dao.karya().cariId("KR-001")), new TanpaDiskon()));
        assertThrows(DataTidakValidException.class,
                () -> kontrol.susunNota(dao.pembeli().cariId("PB-01"), List.of(), new TanpaDiskon()));
    }

    @Test
    void validasiKaryaMenolakHargaNolTahunAneh() {
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahKarya(
                new Lukisan("KR-X1", "A", "SN-01", 2024, 0, "d", "senja.png", 10, 10)));
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahKarya(
                new Lukisan("KR-X2", "A", "SN-01", 999, 1000, "d", "senja.png", 10, 10)));
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahKarya(
                new Lukisan("KR-X3", "A", "SN-99", 2024, 1000, "d", "senja.png", 10, 10)));
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahKarya(
                new Lukisan(" ", "A", "SN-01", 2024, 1000, "d", "senja.png", 10, 10)));
    }

    @Test
    void kodeKaryaGandaDitolak() {
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahKarya(
                new Lukisan("KR-001", "Dobel", "SN-01", 2024, 1000, "d", "senja.png", 10, 10)));
    }

    @Test
    void senimanYangMasihPunyaKaryaTidakBolehDihapus() {
        assertThrows(DataTidakValidException.class, () -> kontrol.hapusSeniman("SN-01"));
    }

    @Test
    void karyaYangSudahTerjualTidakBolehDihapus() throws Exception {
        Karya k = dao.karya().cariId("KR-002");
        kontrol.proses(kontrol.susunNota(dao.pembeli().cariId("PB-01"), List.of(k), new TanpaDiskon()));
        assertThrows(DataTidakValidException.class, () -> kontrol.hapusKarya("KR-002"));
    }

    @Test
    void surelPembeliHarusValid() {
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahPembeli(
                new model.Pembeli("PB-09", "Uji", "bukan-surel")));
    }

    @Test
    void pengamatDiberiTahuSaatDataBerubah() throws Exception {
        List<String> pesan = new ArrayList<>();
        PengamatGaleri p = pesan::add;
        kontrol.tambahPengamat(p);
        kontrol.tambahSeniman(new model.Seniman("SN-09", "Baru", "Medan"));
        assertFalse(pesan.isEmpty());
        assertTrue(pesan.get(pesan.size() - 1).contains("Baru"));
        int sebelum = pesan.size();
        kontrol.hapusPengamat(p);
        kontrol.hapusSeniman("SN-09");
        assertEquals(sebelum, pesan.size());
    }
}
