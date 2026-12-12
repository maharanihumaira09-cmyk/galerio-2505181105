package basisdata;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;
import eksepsi.KaryaSudahTerjualException;
import eksepsi.KesalahanBasisDataException;
import model.DetailPenjualan;
import model.Karya;
import model.Pembeli;
import model.Penjualan;

// Dibantu AI (Claude): DAO penjualan dengan transaksi JDBC (commit/rollback) - syarat sistem informasi.
public class PenjualanDAOMySQL implements PenjualanDAO {

    @Override
    public List<Penjualan> semua() throws GalerioException {
        List<Penjualan> hasil = new ArrayList<>();
        String sql = "SELECT p.nomor, p.tanggal, p.nama_aturan, p.ongkir, p.diskon, "
                + "b.id AS b_id, b.nama AS b_nama, b.email AS b_email "
                + "FROM penjualan p JOIN pembeli b ON b.id = p.id_pembeli ORDER BY p.nomor DESC";
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Penjualan pj = new Penjualan(rs.getString("nomor"),
                        rs.getDate("tanggal").toLocalDate(),
                        new Pembeli(rs.getString("b_id"), rs.getString("b_nama"),
                                rs.getString("b_email")),
                        rs.getString("nama_aturan"), rs.getLong("ongkir"), rs.getLong("diskon"));
                isiDetail(c, pj);
                hasil.add(pj);
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca riwayat penjualan.", e);
        }
        return hasil;
    }

    private void isiDetail(Connection c, Penjualan pj) throws SQLException, GalerioException {
        String sql = "SELECT k.*, d.harga_saat_jual FROM detail_penjualan d "
                + "JOIN karya k ON k.kode = d.kode_karya WHERE d.nomor = ? ORDER BY k.kode";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pj.getNomor());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Karya k = KaryaDAOMySQL.dariBaris(rs);
                    pj.tambahDetail(k, rs.getLong("harga_saat_jual"));
                }
            }
        }
    }

    @Override
    public Penjualan cariId(String id) throws GalerioException {
        for (Penjualan p : semua()) {
            if (p.getNomor().equals(id)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Menyimpan nota beserta seluruh karyanya sebagai satu transaksi: bila satu karya ternyata
     * sudah terjual (misalnya oleh petugas lain), seluruh nota dibatalkan.
     */
    // Dibantu AI (Claude): transaksi setAutoCommit(false), commit, rollback; update bersyarat status.
    @Override
    public void simpan(Penjualan pj) throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO penjualan (nomor, tanggal, id_pembeli, nama_aturan, ongkir, diskon) "
                                + "VALUES (?,?,?,?,?,?)")) {
                    ps.setString(1, pj.getNomor());
                    ps.setDate(2, Date.valueOf(pj.getTanggal()));
                    ps.setString(3, pj.getPembeli().getId());
                    ps.setString(4, pj.getNamaAturan());
                    ps.setLong(5, pj.getOngkir());
                    ps.setLong(6, pj.getDiskon());
                    ps.executeUpdate();
                }
                for (DetailPenjualan d : pj.getDetail()) {
                    Karya k = d.getKarya();
                    try (PreparedStatement ubah = c.prepareStatement(
                            "UPDATE karya SET status = 'TERJUAL' WHERE kode = ? AND status = 'TERSEDIA'")) {
                        ubah.setString(1, k.getKode());
                        if (ubah.executeUpdate() == 0) {
                            throw new KaryaSudahTerjualException(k.getKode(), k.getJudul());
                        }
                    }
                    try (PreparedStatement ins = c.prepareStatement(
                            "INSERT INTO detail_penjualan (nomor, kode_karya, harga_saat_jual) VALUES (?,?,?)")) {
                        ins.setString(1, pj.getNomor());
                        ins.setString(2, k.getKode());
                        ins.setLong(3, d.getHargaSaatJual());
                        ins.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLIntegrityConstraintViolationException e) {
                c.rollback();
                throw new DataTidakValidException("Nomor nota sudah dipakai atau data pembeli tidak ada.");
            } catch (SQLException | GalerioException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Transaksi penjualan dibatalkan: " + e.getMessage(), e);
        }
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
    public String nomorBerikut() throws GalerioException {
        try (Connection c = KoneksiDB.getInstance().ambil();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COALESCE(MAX(CAST(SUBSTRING(nomor, 4) AS UNSIGNED)), 0) + 1 FROM penjualan");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("PJ-%04d", rs.getInt(1));
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membuat nomor nota.", e);
        }
    }
}
