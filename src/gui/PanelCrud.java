package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Panel tabel dengan tombol tambah, ubah, hapus yang dipakai bersama oleh data seniman dan pembeli.
 * Jenis data diberikan lewat generic dan fungsi, sehingga tidak ada kode tabel yang ditulis dua kali.
 */
// Dibantu AI (Claude): panel generic dengan lambda agar PanelSeniman dan PanelPembeli tidak duplikat.
public class PanelCrud<T> extends JPanel implements PengamatGaleri {

    private final DefaultTableModel model;
    private final JTable tabel;
    private final Supplier<List<T>> sumber;
    private final Function<T, Object[]> pembentukBaris;
    private List<T> tampil = List.of();

    public PanelCrud(KontrolGaleri kontrol, String[] kolom, Supplier<List<T>> sumber,
                     Function<T, Object[]> pembentukBaris, Runnable tambah,
                     Consumer<T> ubah, Consumer<T> hapus) {
        super(new BorderLayout(0, 10));
        this.sumber = sumber;
        this.pembentukBaris = pembentukBaris;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 18, 18, 18));
        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel = new JTable(model);
        TemaGalerio.gayaTabel(tabel);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(TemaGalerio.GARIS));
        gulir.getViewport().setBackground(TemaGalerio.PUTIH);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        var bTambah = TemaGalerio.tombolUtama("+ Tambah");
        var bUbah = TemaGalerio.tombolSekunder("Ubah");
        var bHapus = TemaGalerio.tombolBahaya("Hapus");
        bTambah.addActionListener(e -> tambah.run());
        bUbah.addActionListener(e -> terpilih(ubah));
        bHapus.addActionListener(e -> terpilih(hapus));
        tombol.add(bTambah);
        tombol.add(bUbah);
        tombol.add(bHapus);

        add(tombol, BorderLayout.NORTH);
        add(gulir, BorderLayout.CENTER);
        kontrol.tambahPengamat(this);
        segarkan();
    }

    private void terpilih(Consumer<T> aksi) {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            Pesan.info(this, "Pilih satu baris pada tabel terlebih dahulu.");
            return;
        }
        aksi.accept(tampil.get(tabel.convertRowIndexToModel(i)));
    }

    private void segarkan() {
        tampil = sumber.get();
        model.setRowCount(0);
        for (T t : tampil) {
            model.addRow(pembentukBaris.apply(t));
        }
    }

    @Override
    public void galeriBerubah(String pesan) {
        SwingUtilities.invokeLater(this::segarkan);
    }
}
