package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

// Dibantu AI (Claude): pengujian perhitungan nota.
class PenjualanTest {

    private final Pembeli pembeli = new Pembeli("PB-T", "Uji", "uji@contoh.id");

    private Karya karya(String kode, long harga) {
        return new KaryaDigital(kode, "J" + kode, "SN", 2024, harga, "d", "neon.png", 1, "PNG");
    }

    @Test
    void totalAdalahSubtotalDitambahOngkirDikurangDiskon() {
        Penjualan p = new Penjualan("PJ-1", LocalDate.of(2026, 12, 8), pembeli, "x", 20_000, 50_000);
        p.tambahDetail(karya("A", 1_000_000));
        p.tambahDetail(karya("B", 500_000));
        assertEquals(1_500_000L, p.subtotal());
        assertEquals(1_470_000L, p.total());
    }

    @Test
    void totalTidakPernahNegatif() {
        Penjualan p = new Penjualan("PJ-2", LocalDate.now(), pembeli, "x", 0, 999_999);
        p.tambahDetail(karya("A", 1_000));
        assertEquals(0L, p.total());
    }

    @Test
    void notaTanpaKaryaBernilaiNol() {
        Penjualan p = new Penjualan("PJ-3", LocalDate.now(), pembeli, "x", 0, 0);
        assertEquals(0L, p.total());
        assertEquals(0, p.jumlahKarya());
    }

    @Test
    void daftarDetailTidakBisaDiubahDariLuar() {
        Penjualan p = new Penjualan("PJ-4", LocalDate.now(), pembeli, "x", 0, 0);
        assertThrows(UnsupportedOperationException.class, () -> p.getDetail().add(null));
    }

    @Test
    void hargaSaatJualTidakBerubahWalauHargaKatalogBerubah() {
        Karya k = karya("A", 1_000);
        Penjualan p = new Penjualan("PJ-5", LocalDate.now(), pembeli, "x", 0, 0);
        p.tambahDetail(k);
        assertEquals(1_000L, p.getDetail().get(0).getHargaSaatJual());
    }
}
