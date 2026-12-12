package berkas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import model.KaryaDigital;
import model.Pembeli;
import model.Penjualan;
import org.junit.jupiter.api.Test;

// Dibantu AI (Claude): pengujian ekspor CSV, termasuk judul yang mengandung koma dan tanda kutip.
class EksporLaporanTest {

    @Test
    void csvMemuatBarisPerKaryaDanMengamankanKomaDanKutip() throws Exception {
        Penjualan p = new Penjualan("PJ-1", LocalDate.of(2026, 12, 8),
                new Pembeli("PB", "Ani, S.", "a@b.id"), "Tanpa diskon", 0, 0);
        p.tambahDetail(new KaryaDigital("K1", "Si \"Biru\", Dalam", "SN", 2024, 1000, "d", "neon.png", 1, "PNG"));
        File f = File.createTempFile("laporan", ".csv");
        f.deleteOnExit();
        EksporLaporan.tulisCsv(List.of(p), f);
        List<String> baris = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
        assertEquals(2, baris.size());
        assertTrue(baris.get(1).contains("\"Si \"\"Biru\"\", Dalam\""));
        assertTrue(baris.get(1).contains("\"Ani, S.\""));
    }

    @Test
    void notaMemuatTotalBayar() {
        Penjualan p = new Penjualan("PJ-2", LocalDate.now(), new Pembeli("PB", "Ani", "a@b.id"), "Tanpa diskon", 500, 0);
        p.tambahDetail(new KaryaDigital("K1", "Judul", "SN", 2024, 1000, "d", "neon.png", 1, "PNG"));
        assertTrue(EksporLaporan.teksNota(p).contains("Rp 1.500"));
    }
}
