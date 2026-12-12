import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import basisdata.DAOFactory;
import basisdata.DataContoh;
import basisdata.KoneksiDB;
import basisdata.PaketDAO;
import eksepsi.GalerioException;
import gui.JendelaUtama;
import gui.KerjaLatar;
import gui.KontrolGaleri;

/**
 * Titik masuk aplikasi Galerio.
 * Tanpa argumen: memakai MySQL, dan bila MySQL tidak menyala menawarkan mode demo (data memori).
 * Argumen --demo: langsung memakai data memori.
 */
// Dibantu AI (Claude): main yang memilih sumber data lalu memuat data lewat SwingWorker.
public class AplikasiGalerio {

    public static void main(String[] args) {
        boolean demo = args.length > 0 && args[0].equals("--demo");
        SwingUtilities.invokeLater(() -> mulai(demo));
    }

    private static void mulai(boolean demo) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Tampilan bawaan dipakai: " + e.getMessage());
        }
        PaketDAO dao;
        String sumber;
        if (demo) {
            dao = buatDemo();
            sumber = "Memori (mode demo)";
        } else {
            try (var c = KoneksiDB.getInstance().ambil()) {
                dao = DAOFactory.mysql();
                sumber = "MySQL (galerio)";
            } catch (GalerioException | java.sql.SQLException e) {
                int pilih = JOptionPane.showConfirmDialog(null,
                        e.getMessage() + "\n\nJalankan dalam mode demo (data contoh di memori)?",
                        "Galerio — MySQL tidak terhubung", JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (pilih != JOptionPane.YES_OPTION) {
                    System.exit(0);
                    return;
                }
                dao = buatDemo();
                sumber = "Memori (mode demo)";
            }
        }
        KontrolGaleri kontrol = new KontrolGaleri(dao);
        JendelaUtama jendela = new JendelaUtama(kontrol, sumber);
        KerjaLatar.jalankan(() -> {
            kontrol.muat();
            return Boolean.TRUE;
        }, ok -> jendela.setVisible(true), e -> {
            JOptionPane.showMessageDialog(null, "Data gagal dimuat: " + e.getMessage(),
                    "Galerio", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        });
    }

    private static PaketDAO buatDemo() {
        PaketDAO dao = DAOFactory.memori();
        try {
            DataContoh.isi(dao);
        } catch (GalerioException e) {
            throw new IllegalStateException("Data contoh tidak valid", e);
        }
        return dao;
    }
}
