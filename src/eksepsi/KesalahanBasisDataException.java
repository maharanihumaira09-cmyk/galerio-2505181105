package eksepsi;

/** Pembungkus SQLException supaya lapisan atas tidak bergantung pada JDBC. */
public class KesalahanBasisDataException extends GalerioException {

    public KesalahanBasisDataException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
