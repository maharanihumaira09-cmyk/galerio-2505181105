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
import model.Seniman;

// Dibantu AI (Claude): DAO MySQL dengan PreparedStatement agar kebal SQL injection (syarat teknis 5).
public class SenimanDAOMySQL implements SenimanDAO {

    private static Seniman dariBaris(ResultSet rs) throws SQLException {
        return new Seniman(rs.getString("id"), rs.getString("nama"), rs.getString("asal"));
    }

    @Override
    public List<Seniman> semua() throws GalerioException {
        List<Seniman> hasil = new ArrayList<>();
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM seniman ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca data seniman.", e);
        }
        return hasil;
    }

    @Override
    public Seniman cariId(String id) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM seniman WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari seniman.", e);
        }
    }

    @Override
    public void simpan(Seniman s) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO seniman (id, nama, asal) VALUES (?, ?, ?)")) {
            ps.setString(1, s.getId());
            ps.setString(2, s.getNama());
            ps.setString(3, s.getAsal());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataTidakValidException("Kode seniman " + s.getId() + " sudah dipakai.");
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menyimpan seniman.", e);
        }
    }

    @Override
    public void perbarui(Seniman s) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE seniman SET nama = ?, asal = ? WHERE id = ?")) {
            ps.setString(1, s.getNama());
            ps.setString(2, s.getAsal());
            ps.setString(3, s.getId());
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Seniman", s.getId());
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memperbarui seniman.", e);
        }
    }

    @Override
    public void hapus(String id) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement("DELETE FROM seniman WHERE id = ?")) {
            ps.setString(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Seniman", id);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataTidakValidException(
                    "Seniman ini masih memiliki karya. Hapus atau pindahkan karyanya lebih dulu.");
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menghapus seniman.", e);
        }
    }
}
