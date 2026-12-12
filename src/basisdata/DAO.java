package basisdata;

import java.util.List;
import eksepsi.GalerioException;

/**
 * Kontrak penyimpanan umum untuk satu jenis entitas (generic). Kelas lain hanya bergantung
 * pada kontrak ini, bukan pada MySQL, sehingga sumber data dapat diganti tanpa mengubahnya.
 *
 * @param <T> jenis entitas yang disimpan
 */
// Dibantu AI (Claude): interface generic untuk pola DAO (syarat teknis 3 dan 5).
public interface DAO<T> {

    List<T> semua() throws GalerioException;

    /** @return entitas dengan id tersebut, atau null bila tidak ada */
    T cariId(String id) throws GalerioException;

    void simpan(T entitas) throws GalerioException;

    void perbarui(T entitas) throws GalerioException;

    void hapus(String id) throws GalerioException;
}
