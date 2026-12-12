package basisdata;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import eksepsi.DataTidakDitemukanException;
import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;

/**
 * Dasar semua DAO versi memori: operasi daftar yang sama untuk setiap entitas.
 * Hanya cara membaca id dan nama jenis data yang berbeda, sehingga diberikan lewat konstruktor.
 */
// Dibantu AI (Claude): kelas dasar generic agar empat DAO memori tidak menulis ulang kode serupa.
abstract class DAOMemori<T> implements DAO<T> {

    private final List<T> isi;
    private final Function<T, String> pembacaId;
    private final String namaJenis;

    DAOMemori(List<T> isi, Function<T, String> pembacaId, String namaJenis) {
        this.isi = isi;
        this.pembacaId = pembacaId;
        this.namaJenis = namaJenis;
    }

    @Override
    public List<T> semua() {
        return new ArrayList<>(isi);
    }

    @Override
    public T cariId(String id) {
        for (T t : isi) {
            if (pembacaId.apply(t).equals(id)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public void simpan(T t) throws GalerioException {
        if (cariId(pembacaId.apply(t)) != null) {
            throw new DataTidakValidException("Kode " + pembacaId.apply(t) + " sudah dipakai.");
        }
        isi.add(t);
    }

    @Override
    public void perbarui(T t) throws GalerioException {
        String id = pembacaId.apply(t);
        for (int i = 0; i < isi.size(); i++) {
            if (pembacaId.apply(isi.get(i)).equals(id)) {
                isi.set(i, t);
                return;
            }
        }
        throw new DataTidakDitemukanException(namaJenis, id);
    }

    @Override
    public void hapus(String id) throws GalerioException {
        T t = cariId(id);
        if (t == null) {
            throw new DataTidakDitemukanException(namaJenis, id);
        }
        isi.remove(t);
    }
}
