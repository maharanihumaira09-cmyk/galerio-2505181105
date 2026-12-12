package eksepsi;

/** Karya yang sama dijual dua kali. Satu karya hanya dapat dimiliki satu pembeli. */
public class KaryaSudahTerjualException extends GalerioException {

    public KaryaSudahTerjualException(String kode, String judul) {
        super("Karya \"" + judul + "\" (" + kode + ") sudah terjual dan tidak dapat dijual lagi.");
    }
}
