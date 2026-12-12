package basisdata;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import eksepsi.KesalahanBasisDataException;

/**
 * Pengelola pengaturan koneksi MySQL (pattern Singleton).
 *
 * Alasan dipilih: alamat, pengguna, dan kata sandi basis data harus sama di seluruh aplikasi,
 * sehingga cukup satu objek yang memegangnya dan konstruktornya dibuat private.
 * Dua kemungkinan nyata yang membuatnya perlu: laboratorium memindahkan server basis data
 * ke komputer lain, dan kata sandi MySQL diganti oleh administrator; keduanya cukup diubah
 * di satu tempat. Pengaturan bawaan dapat ditimpa lewat berkas galerio.properties.
 */
// Dibantu AI (Claude): pola Singleton dengan komentar alasan tiga kalimat dan dua kemungkinan nyata.
public final class KoneksiDB {

    private static KoneksiDB instance;

    private final String url;
    private final String pengguna;
    private final String kataSandi;

    private KoneksiDB() {
        Properties p = new Properties();
        // Nilai bawaan cocok dengan instalasi XAMPP (pengguna root tanpa kata sandi)
        p.setProperty("url", "jdbc:mysql://localhost:3306/galerio"
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta");
        p.setProperty("pengguna", "root");
        p.setProperty("kataSandi", "");
        File berkas = new File("galerio.properties");
        if (berkas.isFile()) {
            try (FileInputStream masuk = new FileInputStream(berkas)) {
                p.load(masuk);
            } catch (IOException e) {
                System.err.println("galerio.properties tidak terbaca, memakai pengaturan bawaan.");
            }
        }
        this.url = p.getProperty("url");
        this.pengguna = p.getProperty("pengguna");
        this.kataSandi = p.getProperty("kataSandi");
    }

    public static synchronized KoneksiDB getInstance() {
        if (instance == null) {
            instance = new KoneksiDB();
        }
        return instance;
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public Connection ambil() throws KesalahanBasisDataException {
        try {
            return DriverManager.getConnection(url, pengguna, kataSandi);
        } catch (SQLException e) {
            throw new KesalahanBasisDataException(
                    "Tidak dapat terhubung ke basis data galerio. Pastikan MySQL berjalan "
                            + "dan basis data sudah dibuat dari galerio.sql.", e);
        }
    }
}
