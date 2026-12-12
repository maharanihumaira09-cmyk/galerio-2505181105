package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import eksepsi.DataTidakValidException;
import eksepsi.KaryaSudahTerjualException;
import org.junit.jupiter.api.Test;

// Dibantu AI (Claude): pengujian model - nilai batas dan kasus gagal.
class KaryaTest {

    private Lukisan lukisan(int p, int l) {
        return new Lukisan("KR-T1", "Uji", "SN-01", 2024, 1_000_000, "x", "senja.png", p, l);
    }

    @Test
    void biayaKirimLukisanMengikutiLuasKanvas() {
        // 80 x 60 cm: berat 1,0 + 4800/5000 = 1,96 kg; 1,96 x 12.000 = 23.520
        assertEquals(23_520L, lukisan(80, 60).biayaPengiriman());
    }

    @Test
    void biayaKirimLukisanTerkecilTetapMemuatBeratBingkai() {
        // 1 x 1 cm hampir tanpa luas, tetapi bingkai 1 kg tetap dihitung: 1,0002 kg -> 12.002
        assertEquals(12_002L, lukisan(1, 1).biayaPengiriman());
    }

    @Test
    void biayaKirimPatungMenambahBeratKemasanDanBiayaTetap() {
        Patung p = new Patung("KR-T2", "Uji", "SN-01", 2024, 1, "x", "garuda.png", 6.5, 55);
        // (6,5 + 2,0) x 18.000 + 50.000 = 203.000
        assertEquals(203_000L, p.biayaPengiriman());
    }

    @Test
    void karyaDigitalGratisOngkir() {
        KaryaDigital d = new KaryaDigital("KR-T3", "Uji", "SN-01", 2024, 1, "x", "neon.png", 10, "PNG");
        assertEquals(0L, d.biayaPengiriman());
    }

    @Test
    void karyaBaruTersediaDanBisaTerjualSekali() throws Exception {
        Karya k = lukisan(10, 10);
        assertTrue(k.siapDijual());
        k.tandaiTerjual();
        assertFalse(k.siapDijual());
        assertEquals(StatusKarya.TERJUAL, k.getStatus());
    }

    @Test
    void menjualKaryaYangSudahTerjualMelemparEksepsi() throws Exception {
        Karya k = lukisan(10, 10);
        k.tandaiTerjual();
        KaryaSudahTerjualException e = assertThrows(KaryaSudahTerjualException.class, k::tandaiTerjual);
        assertTrue(e.getMessage().contains("KR-T1"));
    }

    @Test
    void pabrikMembuatSubclassYangTepat() throws Exception {
        Karya k = PabrikKarya.buat("Patung", "K", "J", "S", 2020, 5, "d", "g.png", "3,5", "40");
        assertEquals("Patung", k.jenis());
        assertEquals("3.5", k.atributKhusus()[0]);
    }

    @Test
    void pabrikMenolakJenisTakDikenal() {
        assertThrows(DataTidakValidException.class,
                () -> PabrikKarya.buat("Kaset", "K", "J", "S", 2020, 5, "d", "g.png", "1", "1"));
    }

    @Test
    void pabrikMenolakAngkaKhususBukanAngka() {
        assertThrows(DataTidakValidException.class,
                () -> PabrikKarya.buat("Lukisan", "K", "J", "S", 2020, 5, "d", "g.png", "abc", "10"));
    }
}
