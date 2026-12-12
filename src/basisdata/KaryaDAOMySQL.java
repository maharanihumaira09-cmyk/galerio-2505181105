package basisdata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import eksepsi.DataTidakDitemukanException;
import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;
import eksepsi.KesalahanBasisDataException;
import model.Karya;
import model.PabrikKarya;
import model.StatusKarya;

// Dibantu AI (Claude): DAO MySQL karya; atribut khusus disimpan generik lewat atributKhusus().
public class KaryaDAOMySQL implements KaryaDAO {

    static Karya dariBaris(ResultSet rs) throws SQLException, DataTidakValidException {
        Karya k = PabrikKarya.buat(rs.getString("jenis"), rs.getString("kode"),
                rs.getString("judul"), rs.getString("id_seniman"), rs.getInt("tahun"),
                rs.getLong("harga"), rs.getString("deskripsi"), rs.getString("berkas_gambar"),
                rs.getString("atribut1"), rs.getString("atribut2"));
        k.setStatus(StatusKarya.valueOf(rs.getString("status")));
        return k;
    }

    @Override
    public List<Karya> semua() throws GalerioException {
        List<Karya> hasil = new ArrayList<>();
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM karya ORDER BY kode");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca data karya.", e);
        }
        return hasil;
    }

    @Override
    public Karya cariId(String id) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM karya WHERE kode = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari karya.", e);
        }
    }

    @Override
    public void simpan(Karya k) throws GalerioException {
        String sql = "INSERT INTO karya (kode, jenis, judul, id_seniman, tahun, harga, deskripsi, "
                + "berkas_gambar, status, atribut1, atribut2) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, k);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataTidakValidException(
                    "Kode karya sudah dipakai atau seniman yang dipilih tidak ada.");
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menyimpan karya.", e);
        }
    }

    private static void isi(PreparedStatement ps, Karya k) throws SQLException {
        String[] a = k.atributKhusus();
        ps.setString(1, k.getKode());
        ps.setString(2, k.jenis());
        ps.setString(3, k.getJudul());
        ps.setString(4, k.getIdSeniman());
        ps.setInt(5, k.getTahun());
        ps.setLong(6, k.getHarga());
        ps.setString(7, k.getDeskripsi());
        ps.setString(8, k.getBerkasGambar());
        ps.setString(9, k.getStatus().name());
        ps.setString(10, a[0]);
        ps.setString(11, a[1]);
    }

    @Override
    public void perbarui(Karya k) throws GalerioException {
        String sql = "UPDATE karya SET jenis=?, judul=?, id_seniman=?, tahun=?, harga=?, deskripsi=?, "
                + "berkas_gambar=?, status=?, atribut1=?, atribut2=? WHERE kode=?";
        String[] a = k.atributKhusus();
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.jenis());
            ps.setString(2, k.getJudul());
            ps.setString(3, k.getIdSeniman());
            ps.setInt(4, k.getTahun());
            ps.setLong(5, k.getHarga());
            ps.setString(6, k.getDeskripsi());
            ps.setString(7, k.getBerkasGambar());
            ps.setString(8, k.getStatus().name());
            ps.setString(9, a[0]);
            ps.setString(10, a[1]);
            ps.setString(11, k.getKode());
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Karya", k.getKode());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataTidakValidException("Seniman yang dipilih tidak ada.");
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memperbarui karya.", e);
        }
    }

    @Override
    public void hapus(String id) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("DELETE FROM karya WHERE kode = ?")) {
            ps.setString(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Karya", id);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataTidakValidException(
                    "Karya ini sudah tercatat dalam penjualan sehingga tidak dapat dihapus.");
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menghapus karya.", e);
        }
    }
}
