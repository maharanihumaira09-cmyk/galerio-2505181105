package basisdata;

import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;
import model.Seniman;

public class SenimanDAOMemori extends DAOMemori<Seniman> implements SenimanDAO {
    private final DataMemori data;

    public SenimanDAOMemori(DataMemori data) {
        super(data.seniman, Seniman::getId, "Seniman");
        this.data = data;
    }

    @Override
    public void hapus(String id) throws GalerioException {
        if (data.karya.stream().anyMatch(k -> k.getIdSeniman().equals(id))) {
            throw new DataTidakValidException(
                    "Seniman ini masih memiliki karya. Hapus atau pindahkan karyanya lebih dulu.");
        }
        super.hapus(id);
    }
}
