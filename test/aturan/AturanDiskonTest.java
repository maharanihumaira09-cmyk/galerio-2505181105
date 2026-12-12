package aturan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Dibantu AI (Claude): nilai batas aturan diskon (2 dan 3 karya, subtotal nol).
class AturanDiskonTest {

    @Test
    void tanpaDiskonSelaluNol() {
        assertEquals(0L, new TanpaDiskon().hitung(10_000_000, 5));
    }

    @Test
    void paketKoleksiBelumBerlakuPadaDuaKarya() {
        assertEquals(0L, new DiskonPaketKoleksi().hitung(10_000_000, 2));
    }

    @Test
    void paketKoleksiMulaiBerlakuPadaTigaKarya() {
        assertEquals(1_000_000L, new DiskonPaketKoleksi().hitung(10_000_000, 3));
    }

    @Test
    void paketKoleksiPadaSubtotalNolTidakMenghasilkanDiskon() {
        assertEquals(0L, new DiskonPaketKoleksi().hitung(0, 3));
    }

    @Test
    void diskonPameranLimaPersen() {
        assertEquals(90_000L, new DiskonPameran().hitung(1_800_000, 1));
    }

    @Test
    void namaAturanTampilDiComboBox() {
        assertEquals("Tanpa diskon", new TanpaDiskon().toString());
    }
}
