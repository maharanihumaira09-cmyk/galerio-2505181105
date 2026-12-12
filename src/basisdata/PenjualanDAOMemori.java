package basisdata;

import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;
import model.Penjualan;

public class PenjualanDAOMemori extends DAOMemori<Penjualan> implements PenjualanDAO {
    private final DataMemori data;

    public PenjualanDAOMemori(DataMemori data) {
        super(data.penjualan, Penjualan::getNomor, "Penjualan");
        this.data = data;
    }

    @Override
    public void perbarui(Penjualan p) throws GalerioException {
        throw new DataTidakValidException("Nota penjualan yang sudah dicatat tidak dapat diubah.");
    }

    @Override
    public void hapus(String id) throws GalerioException {
        throw new DataTidakValidException("Nota penjualan yang sudah dicatat tidak dapat dihapus.");
    }

    @Override
    public String nomorBerikut() {
        return String.format("PJ-%04d", data.penjualan.size() + 1);
    }
}
