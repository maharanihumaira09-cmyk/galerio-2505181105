package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import aturan.AturanDiskon;
import aturan.DiskonPameran;
import aturan.DiskonPaketKoleksi;
import aturan.TanpaDiskon;
import eksepsi.GalerioException;
import model.Karya;
import model.Pembeli;
import model.Penjualan;
import util.FormatUang;

/** Kasir: pilih pembeli, centang karya, pilih aturan diskon, lihat rincian harga langsung, lalu proses. */
// Dibantu AI (Claude): kasir memakai Strategy AturanDiskon yang dipilih lewat combo box.
public class PanelPenjualan extends JPanel implements PengamatGaleri {

    private final KontrolGaleri kontrol;
    private final Frame induk;
    private final JComboBox<Pembeli> pembeli = new JComboBox<>();
    private final JComboBox<AturanDiskon> aturan = new JComboBox<>(new AturanDiskon[]{
        new TanpaDiskon(), new DiskonPaketKoleksi(), new DiskonPameran()});
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Pilih", "Kode", "Judul", "Jenis", "Harga"}, 0) {
        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 ? Boolean.class : Object.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 0;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel lSubtotal = nilai();
    private final JLabel lOngkir = nilai();
    private final JLabel lDiskon = nilai();
    private final JLabel lTotal = new JLabel("Rp 0");
    private final JLabel lKeterangan = new JLabel(" ");
    private final javax.swing.JButton proses = TemaGalerio.tombolUtama("Proses Penjualan");
    private List<Karya> tersedia = new ArrayList<>();

    public PanelPenjualan(Frame induk, KontrolGaleri kontrol) {
        super(new BorderLayout(18, 0));
        this.induk = induk;
        this.kontrol = kontrol;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 18, 18, 18));

        TemaGalerio.gayaTabel(tabel);
        tabel.getColumnModel().getColumn(0).setMaxWidth(60);
        tabel.getColumnModel().getColumn(1).setMaxWidth(90);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(TemaGalerio.GARIS));
        gulir.getViewport().setBackground(TemaGalerio.PUTIH);

        JPanel kiri = new JPanel(new BorderLayout(0, 10));
        kiri.setOpaque(false);
        JPanel atas = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        atas.setOpaque(false);
        atas.add(TemaGalerio.label("Pembeli", Font.BOLD, 13f, TemaGalerio.TEKS_PUDAR));
        pembeli.setPreferredSize(new Dimension(240, 30));
        atas.add(pembeli);
        kiri.add(atas, BorderLayout.NORTH);
        kiri.add(gulir, BorderLayout.CENTER);

        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setBackground(TemaGalerio.PUTIH);
        kanan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaGalerio.GARIS),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        kanan.setPreferredSize(new Dimension(300, 100));
        kanan.add(TemaGalerio.label("Ringkasan Nota", Font.BOLD, 18f, TemaGalerio.TEKS));
        kanan.add(Box.createVerticalStrut(14));
        kanan.add(TemaGalerio.label("Aturan diskon", Font.PLAIN, 12f, TemaGalerio.TEKS_PUDAR));
        aturan.setAlignmentX(0f);
        aturan.setMaximumSize(new Dimension(400, 30));
        kanan.add(aturan);
        kanan.add(Box.createVerticalStrut(14));
        kanan.add(baris("Subtotal", lSubtotal));
        kanan.add(baris("Ongkos kirim", lOngkir));
        kanan.add(baris("Diskon", lDiskon));
        kanan.add(Box.createVerticalStrut(10));
        lTotal.setFont(TemaGalerio.judul(28f));
        lTotal.setForeground(TemaGalerio.EMAS_GELAP);
        lTotal.setAlignmentX(0f);
        kanan.add(TemaGalerio.label("Total bayar", Font.PLAIN, 12f, TemaGalerio.TEKS_PUDAR));
        kanan.add(lTotal);
        kanan.add(Box.createVerticalStrut(10));
        lKeterangan.setFont(TemaGalerio.huruf(Font.PLAIN, 12f));
        lKeterangan.setForeground(TemaGalerio.TEKS_PUDAR);
        kanan.add(lKeterangan);
        kanan.add(Box.createVerticalGlue());
        proses.setAlignmentX(0f);
        proses.setMaximumSize(new Dimension(400, 44));
        kanan.add(proses);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);

        model.addTableModelListener(e -> hitung());
        aturan.addActionListener(e -> hitung());
        pembeli.addActionListener(e -> hitung());
        proses.addActionListener(e -> prosesNota());
        kontrol.tambahPengamat(this);
        segarkan();
    }

    private static JLabel nilai() {
        JLabel l = new JLabel("Rp 0");
        l.setFont(TemaGalerio.huruf(Font.BOLD, 13f));
        return l;
    }

    private static JPanel baris(String nama, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(0f);
        p.setMaximumSize(new Dimension(400, 26));
        p.add(TemaGalerio.label(nama, Font.PLAIN, 13f, TemaGalerio.TEKS_PUDAR), BorderLayout.WEST);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    /** Mencentang karya tertentu (dipakai tombol "Jual karya ini" di katalog). */
    public void pilihKarya(Karya k) {
        for (int i = 0; i < tersedia.size(); i++) {
            model.setValueAt(tersedia.get(i).getKode().equals(k.getKode()), i, 0);
        }
    }

    private List<Karya> dicentang() {
        List<Karya> hasil = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) {
                hasil.add(tersedia.get(i));
            }
        }
        return hasil;
    }

    private void hitung() {
        List<Karya> dipilih = dicentang();
        proses.setEnabled(!dipilih.isEmpty() && pembeli.getSelectedItem() != null);
        if (dipilih.isEmpty() || pembeli.getSelectedItem() == null) {
            lSubtotal.setText("Rp 0");
            lOngkir.setText("Rp 0");
            lDiskon.setText("Rp 0");
            lTotal.setText("Rp 0");
            lKeterangan.setText(dipilih.isEmpty() ? "Centang karya yang akan dijual." : "Pilih pembeli.");
            return;
        }
        try {
            Penjualan n = kontrol.susunNota((Pembeli) pembeli.getSelectedItem(), dipilih,
                    (AturanDiskon) aturan.getSelectedItem());
            lSubtotal.setText(FormatUang.rupiah(n.subtotal()));
            lOngkir.setText(FormatUang.rupiah(n.getOngkir()));
            lDiskon.setText("- " + FormatUang.rupiah(n.getDiskon()));
            lTotal.setText(FormatUang.rupiah(n.total()));
            lKeterangan.setText(n.jumlahKarya() + " karya dipilih");
        } catch (GalerioException e) {
            lKeterangan.setText(e.getMessage());
        }
    }

    private void prosesNota() {
        try {
            Penjualan nota = kontrol.susunNota((Pembeli) pembeli.getSelectedItem(), dicentang(),
                    (AturanDiskon) aturan.getSelectedItem());
            if (!Pesan.konfirmasi(this, "Proses nota " + nota.getNomor() + " untuk "
                    + nota.getPembeli().getNama() + " senilai " + FormatUang.rupiah(nota.total()) + "?")) {
                return;
            }
            proses.setEnabled(false);
            KerjaLatar.jalankan(() -> {
                kontrol.proses(nota);
                return nota;
            }, n -> new DialogStruk(induk, n).setVisible(true), e -> {
                if (e instanceof GalerioException ge) {
                    Pesan.galat(this, ge);
                } else {
                    Pesan.info(this, "Kesalahan tak terduga: " + e.getMessage());
                }
                hitung();
            });
        } catch (GalerioException e) {
            Pesan.galat(this, e);
        }
    }

    private void segarkan() {
        Object lamaPembeli = pembeli.getSelectedItem();
        pembeli.removeAllItems();
        for (Pembeli p : kontrol.daftarPembeli()) {
            pembeli.addItem(p);
        }
        if (lamaPembeli != null) {
            pembeli.setSelectedItem(lamaPembeli);
        }
        tersedia = new ArrayList<>(kontrol.cari("", "Semua", true));
        model.setRowCount(0);
        for (Karya k : tersedia) {
            model.addRow(new Object[]{Boolean.FALSE, k.getKode(), k.getJudul(), k.jenis(),
                FormatUang.rupiah(k.getHarga())});
        }
        hitung();
    }

    @Override
    public void galeriBerubah(String pesan) {
        SwingUtilities.invokeLater(this::segarkan);
    }
}
