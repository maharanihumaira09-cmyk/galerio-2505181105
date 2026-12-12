package basisdata;

import eksepsi.GalerioException;
import model.Penjualan;

public interface PenjualanDAO extends DAO<Penjualan> {

    /** @return nomor nota berikutnya yang belum dipakai, misalnya "PJ-0004" */
    String nomorBerikut() throws GalerioException;
}
