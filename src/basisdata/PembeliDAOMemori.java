package basisdata;

import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;
import model.Pembeli;

public class PembeliDAOMemori extends DAOMemori<Pembeli> implements PembeliDAO {
    private final DataMemori data;

    public PembeliDAOMemori(DataMemori data) {
        super(data.pembeli, Pembeli::getId, "Pembeli");
        this.data = data;
    }

    @Override
    public void hapus(String id) throws GalerioException {
        if (data.penjualan.stream().anyMatch(p -> p.getPembeli().getId().equals(id))) {
            throw new DataTidakValidException(
                    "Pembeli ini sudah memiliki catatan penjualan sehingga tidak dapat dihapus.");
        }
        super.hapus(id);
    }
}
