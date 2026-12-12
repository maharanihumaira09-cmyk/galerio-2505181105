package eksepsi;

/**
 * Induk seluruh eksepsi buatan sendiri pada Galerio. Dibuat sebagai checked exception
 * supaya pemanggil dipaksa menangani kegagalan, bukan mengabaikannya.
 */
// Dibantu AI (Claude): hierarki eksepsi dengan satu induk dan empat turunan (syarat teknis 4).
public class GalerioException extends Exception {

    public GalerioException(String pesan) {
        super(pesan);
    }

    public GalerioException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
