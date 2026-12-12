package model;

/**
 * Dipasang hanya pada karya fisik (Lukisan dan Patung) yang dikemas lalu dikirim lewat jasa
 * ekspedisi. Karya digital tidak punya berat paket, sehingga sengaja tidak memasang interface ini.
 */
// Dibantu AI (Claude): alasan interface ini dipasang hanya pada dua kelas, sesuai syarat teknis 1.
public interface DapatDikirim {

    /** Berat paket setelah dikemas, dalam kilogram. */
    double beratPaketKg();
}
