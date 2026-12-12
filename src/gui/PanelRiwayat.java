package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import berkas.EksporLaporan;
import model.Penjualan;
import util.FormatUang;

/** Riwayat seluruh nota penjualan, lengkap dengan tombol lihat nota dan ekspor CSV. */
public class PanelRiwayat extends JPanel implements PengamatGaleri {

    private final KontrolGaleri kontrol;
    private final Frame induk;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Nota", "Tanggal", "Pembeli", "Karya", "Aturan diskon", "Ongkir", "Diskon", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private List<Penjualan> tampil = List.of();

    public PanelRiwayat(Frame induk, KontrolGaleri kontrol) {
        super(new BorderLayout(0, 10));
        this.induk = induk;
        this.kontrol = kontrol;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 18, 18, 18));
        TemaGalerio.gayaTabel(tabel);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(220);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(TemaGalerio.GARIS));
        gulir.getViewport().setBackground(TemaGalerio.PUTIH);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        var lihat = TemaGalerio.tombolUtama("Lihat Nota");
        var ekspor = TemaGalerio.tombolSekunder("Ekspor CSV");
        lihat.addActionListener(e -> lihatNota());
        ekspor.addActionListener(e -> eksporCsv());
        tombol.add(lihat);
        tombol.add(ekspor);
        add(tombol, BorderLayout.NORTH);
        add(gulir, BorderLayout.CENTER);
        kontrol.tambahPengamat(this);
        segarkan();
    }

    private void lihatNota() {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            Pesan.info(this, "Pilih satu nota pada tabel terlebih dahulu.");
            return;
        }
        new DialogStruk(induk, tampil.get(tabel.convertRowIndexToModel(i))).setVisible(true);
    }

    private void eksporCsv() {
        if (tampil.isEmpty()) {
            Pesan.info(this, "Belum ada penjualan untuk diekspor.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan-penjualan-galerio.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File tujuan = fc.getSelectedFile();
        List<Penjualan> salinan = List.copyOf(tampil);
        KerjaLatar.jalankan(() -> {
            EksporLaporan.tulisCsv(salinan, tujuan);
            return tujuan;
        }, f -> Pesan.info(this, "Laporan disimpan di " + f.getAbsolutePath()),
                e -> Pesan.info(this, e instanceof IOException
                        ? "Berkas tidak dapat ditulis: " + e.getMessage()
                        : "Kesalahan: " + e.getMessage()));
    }

    private void segarkan() {
        tampil = kontrol.daftarPenjualan();
        model.setRowCount(0);
        for (Penjualan p : tampil) {
            model.addRow(new Object[]{p.getNomor(), p.getTanggal(), p.getPembeli().getNama(),
                p.jumlahKarya(), p.getNamaAturan(), FormatUang.rupiah(p.getOngkir()),
                FormatUang.rupiah(p.getDiskon()), FormatUang.rupiah(p.total())});
        }
    }

    @Override
    public void galeriBerubah(String pesan) {
        SwingUtilities.invokeLater(this::segarkan);
    }
}
