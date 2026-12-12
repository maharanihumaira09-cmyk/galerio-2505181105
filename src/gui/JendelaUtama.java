package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import eksepsi.GalerioException;
import model.Karya;
import model.Pembeli;
import model.Seniman;

/** Jendela utama Galerio: bilah samping bernavigasi, area konten berganti kartu, dan bilah status. */
// Dibantu AI (Claude): rangkaian tampilan GUI; hanya memanggil KontrolGaleri dan menjadi pengamatnya.
public class JendelaUtama extends JFrame implements PengamatGaleri {

    private final KontrolGaleri kontrol;
    private final CardLayout kartu = new CardLayout();
    private final JPanel konten = new JPanel(kartu);
    private final JLabel status = new JLabel("Siap.");
    private final JLabel judulHalaman = new JLabel();
    private final Map<String, JLabel> menu = new LinkedHashMap<>();
    private final PanelPenjualan panelPenjualan;

    public JendelaUtama(KontrolGaleri kontrol, String sumberData) {
        super("Galerio — Sistem Informasi Galeri dan Penjualan Karya Seni");
        this.kontrol = kontrol;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 640));
        setSize(1240, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaGalerio.LATAR);

        panelPenjualan = new PanelPenjualan(this, kontrol);
        konten.setOpaque(false);
        konten.add(new PanelDasbor(kontrol), "Dasbor");
        konten.add(new PanelKatalog(this, kontrol, this::jualKarya), "Katalog");
        konten.add(panelPenjualan, "Penjualan");
        konten.add(new PanelRiwayat(this, kontrol), "Riwayat");
        konten.add(panelSeniman(), "Seniman");
        konten.add(panelPembeli(), "Pembeli");

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.setBorder(BorderFactory.createEmptyBorder(20, 26, 6, 26));
        judulHalaman.setFont(TemaGalerio.judul(28f));
        judulHalaman.setForeground(TemaGalerio.TEKS);
        kepala.add(judulHalaman, BorderLayout.WEST);
        JLabel sumber = TemaGalerio.label("Sumber data: " + sumberData, Font.PLAIN, 12f, TemaGalerio.TEKS_PUDAR);
        kepala.add(sumber, BorderLayout.EAST);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(kepala, BorderLayout.NORTH);
        kanan.add(konten, BorderLayout.CENTER);

        status.setFont(TemaGalerio.huruf(Font.PLAIN, 12f));
        status.setForeground(TemaGalerio.TEKS_PUDAR);
        status.setBorder(BorderFactory.createEmptyBorder(6, 26, 8, 26));
        kanan.add(status, BorderLayout.SOUTH);

        add(sidebar(), BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);
        kontrol.tambahPengamat(this);
        buka("Dasbor");
    }

    private JComponent sidebar() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, TemaGalerio.ARANG, 0, getHeight(), new Color(0x151922)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(230, 100));
        p.setBorder(BorderFactory.createEmptyBorder(26, 16, 20, 16));

        JLabel logo = new JLabel("GALERIO");
        logo.setFont(TemaGalerio.judul(28f));
        logo.setForeground(TemaGalerio.EMAS);
        logo.setAlignmentX(0f);
        p.add(logo);
        JLabel sub = TemaGalerio.label("Galeri & Penjualan Karya Seni", Font.PLAIN, 11f, new Color(0xA9A89F));
        sub.setAlignmentX(0f);
        p.add(sub);
        p.add(Box.createVerticalStrut(34));
        for (String nama : new String[]{"Dasbor", "Katalog", "Penjualan", "Riwayat", "Seniman", "Pembeli"}) {
            JLabel m = new JLabel("  " + nama);
            m.setFont(TemaGalerio.huruf(Font.BOLD, 14f));
            m.setForeground(new Color(0xD9D6CC));
            m.setOpaque(true);
            m.setBackground(new Color(0, 0, 0, 0));
            m.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
            m.setAlignmentX(0f);
            m.setMaximumSize(new Dimension(400, 44));
            m.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            m.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    buka(nama);
                }
            });
            menu.put(nama, m);
            p.add(m);
            p.add(Box.createVerticalStrut(4));
        }
        p.add(Box.createVerticalGlue());
        JLabel kaki = TemaGalerio.label("Praktik PBO II · Polmed", Font.PLAIN, 11f, new Color(0x8D8B83));
        kaki.setAlignmentX(0f);
        p.add(kaki);
        return p;
    }

    private void buka(String nama) {
        kartu.show(konten, nama);
        judulHalaman.setText(nama);
        menu.forEach((k, m) -> {
            boolean aktif = k.equals(nama);
            m.setBackground(aktif ? TemaGalerio.ARANG_TERANG : TemaGalerio.ARANG);
            m.setForeground(aktif ? TemaGalerio.EMAS : new Color(0xD9D6CC));
            m.setOpaque(aktif);
            m.repaint();
        });
    }

    private void jualKarya(Karya k) {
        panelPenjualan.pilihKarya(k);
        buka("Penjualan");
    }

    // ---------- Seniman & Pembeli ----------

    private JPanel panelSeniman() {
        return new PanelCrud<Seniman>(kontrol, new String[]{"Kode", "Nama", "Asal"},
                kontrol::daftarSeniman, s -> new Object[]{s.getId(), s.getNama(), s.getAsal()},
                () -> {
                    String[] h = new DialogTeks(this, "Tambah Seniman",
                            new String[]{"Kode", "Nama", "Asal"}, null, false).tampilkan();
                    if (h != null) {
                        simpan(() -> kontrol.tambahSeniman(new Seniman(h[0], h[1], h[2])));
                    }
                },
                s -> {
                    String[] h = new DialogTeks(this, "Ubah Seniman", new String[]{"Kode", "Nama", "Asal"},
                            new String[]{s.getId(), s.getNama(), s.getAsal()}, true).tampilkan();
                    if (h != null) {
                        simpan(() -> kontrol.ubahSeniman(new Seniman(s.getId(), h[1], h[2])));
                    }
                },
                s -> {
                    if (Pesan.konfirmasi(this, "Hapus seniman " + s.getNama() + "?")) {
                        simpan(() -> kontrol.hapusSeniman(s.getId()));
                    }
                });
    }

    private JPanel panelPembeli() {
        return new PanelCrud<Pembeli>(kontrol, new String[]{"Kode", "Nama", "Surel"},
                kontrol::daftarPembeli, p -> new Object[]{p.getId(), p.getNama(), p.getEmail()},
                () -> {
                    String[] h = new DialogTeks(this, "Tambah Pembeli",
                            new String[]{"Kode", "Nama", "Surel"}, null, false).tampilkan();
                    if (h != null) {
                        simpan(() -> kontrol.tambahPembeli(new Pembeli(h[0], h[1], h[2])));
                    }
                },
                p -> {
                    String[] h = new DialogTeks(this, "Ubah Pembeli", new String[]{"Kode", "Nama", "Surel"},
                            new String[]{p.getId(), p.getNama(), p.getEmail()}, true).tampilkan();
                    if (h != null) {
                        simpan(() -> kontrol.ubahPembeli(new Pembeli(p.getId(), h[1], h[2])));
                    }
                },
                p -> {
                    if (Pesan.konfirmasi(this, "Hapus pembeli " + p.getNama() + "?")) {
                        simpan(() -> kontrol.hapusPembeli(p.getId()));
                    }
                });
    }

    /** Tindakan controller yang boleh melempar GalerioException. */
    @FunctionalInterface
    private interface Tindakan {
        void jalankan() throws GalerioException;
    }

    private void simpan(Tindakan t) {
        try {
            t.jalankan();
        } catch (GalerioException e) {
            Pesan.galat(this, e);
        }
    }

    @Override
    public void galeriBerubah(String pesan) {
        SwingUtilities.invokeLater(() -> status.setText(pesan));
    }
}
