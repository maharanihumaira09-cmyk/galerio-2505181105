package eksepsi;

/** Data yang diminta tidak ada di sumber data, misalnya sudah dihapus pengguna lain. */
public class DataTidakDitemukanException extends GalerioException {

    public DataTidakDitemukanException(String jenisData, String id) {
        super(jenisData + " dengan kode " + id + " tidak ditemukan.");
    }
}
