package eksepsi;

/** Masukan pengguna tidak memenuhi aturan, misalnya judul kosong atau harga nol. */
public class DataTidakValidException extends GalerioException {

    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}
