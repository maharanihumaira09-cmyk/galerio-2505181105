package basisdata;

import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;
import model.Karya;

public class KaryaDAOMemori extends DAOMemori<Karya> implements KaryaDAO {
    private final DataMemori data;

    public KaryaDAOMemori(DataMemori data) {
        super(data.karya, Karya::getKode, "Karya");
        this.data = data;
    }

    @Override
    public void hapus(String id) throws GalerioException {
        boolean dipakai = data.penjualan.stream().anyMatch(p ->
                p.getDetail().stream().anyMatch(d -> d.getKarya().getKode().equals(id)));
        if (dipakai) {
            throw new DataTidakValidException(
                    "Karya ini sudah tercatat dalam penjualan sehingga tidak dapat dihapus.");
        }
        super.hapus(id);
    }
}
