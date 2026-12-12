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
import model.Pembeli;

// Dibantu AI (Claude): DAO MySQL pembeli, pola sama dengan DAO seniman.
public class PembeliDAOMySQL implements PembeliDAO {

    static Pembeli dariBaris(ResultSet rs) throws SQLException {
        return new Pembeli(rs.getString("id"), rs.getString("nama"), rs.getString("email"));
    }

    @Override
    public List<Pembeli> semua() throws GalerioException {
        List<Pembeli> hasil = new ArrayList<>();
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM pembeli ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca data pembeli.", e);
        }
        return hasil;
    }

    @Override
    public Pembeli cariId(String id) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM pembeli WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari pembeli.", e);
        }
    }

    @Override
    public void simpan(Pembeli p) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO pembeli (id, nama, email) VALUES (?, ?, ?)")) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getEmail());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataTidakValidException("Kode atau surel pembeli sudah dipakai.");
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menyimpan pembeli.", e);
        }
    }

    @Override
    public void perbarui(Pembeli p) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE pembeli SET nama = ?, email = ? WHERE id = ?")) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getEmail());
            ps.setString(3, p.getId());
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Pembeli", p.getId());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataTidakValidException("Surel itu sudah dipakai pembeli lain.");
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memperbarui pembeli.", e);
        }
    }

    @Override
    public void hapus(String id) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pembeli WHERE id = ?")) {
            ps.setString(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Pembeli", id);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataTidakValidException(
                    "Pembeli ini sudah memiliki catatan penjualan sehingga tidak dapat dihapus.");
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menghapus pembeli.", e);
        }
    }
}
