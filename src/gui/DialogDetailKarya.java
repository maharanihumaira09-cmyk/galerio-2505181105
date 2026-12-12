package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import eksepsi.GalerioException;
import model.Karya;
import util.FormatUang;

/** Rincian satu karya dengan gambar besar serta tombol ubah, hapus, dan jual. */
public class DialogDetailKarya extends JDialog {

    public DialogDetailKarya(Frame induk, KontrolGaleri kontrol, Karya k, Runnable saatJual) {
        super(induk, k.getJudul(), true);
        getContentPane().setBackground(TemaGalerio.LATAR);
        BufferedImage img = PemuatGambar.ambil(k.getBerkasGambar());

        JPanel gambar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                TemaGalerio.aktifkanHalus(g);
                g.setColor(TemaGalerio.ARANG);
                g.fillRect(0, 0, getWidth(), getHeight());
                double s = Math.min((getWidth() - 24.0) / img.getWidth(), (getHeight() - 24.0) / img.getHeight());
                int w = (int) (img.getWidth() * s);
                int h = (int) (img.getHeight() * s);
                g.drawImage(img, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
            }
        };
        gambar.setPreferredSize(new Dimension(420, 460));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(22, 24, 12, 24));
        info.add(TemaGalerio.label(k.jenis().toUpperCase(), Font.BOLD, 11f, TemaGalerio.EMAS_GELAP));
        info.add(Box.createVerticalStrut(4));
        JLabel judul = new JLabel("<html><body style='width:280px'>" + k.getJudul());
        judul.setFont(TemaGalerio.judul(24f));
        info.add(judul);
        info.add(Box.createVerticalStrut(4));
        info.add(TemaGalerio.label(kontrol.namaSeniman(k.getIdSeniman()) + "  ·  " + k.getTahun(),
                Font.PLAIN, 13f, TemaGalerio.TEKS_PUDAR));
        info.add(Box.createVerticalStrut(14));
        info.add(TemaGalerio.label(FormatUang.rupiah(k.getHarga()), Font.BOLD, 24f, TemaGalerio.EMAS_GELAP));
        info.add(Box.createVerticalStrut(14));
        info.add(baris("Kode", k.getKode()));
        info.add(baris("Ukuran", k.ukuranTeks()));
        info.add(baris("Ongkos kirim", k.biayaPengiriman() == 0 ? "Gratis (dikirim digital)"
                : FormatUang.rupiah(k.biayaPengiriman())));
        info.add(baris("Status", k.getStatus().getLabel()));
        info.add(Box.createVerticalStrut(12));
        JTextArea desk = new JTextArea(k.getDeskripsi());
        desk.setLineWrap(true);
        desk.setWrapStyleWord(true);
        desk.setEditable(false);
        desk.setOpaque(false);
        desk.setFont(TemaGalerio.huruf(Font.PLAIN, 13f));
        desk.setAlignmentX(0f);
        desk.setMaximumSize(new Dimension(300, 120));
        info.add(desk);
        info.add(Box.createVerticalGlue());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        tombol.setOpaque(false);
        var hapus = TemaGalerio.tombolBahaya("Hapus");
        var ubah = TemaGalerio.tombolSekunder("Ubah");
        var jual = TemaGalerio.tombolUtama("Jual karya ini");
        jual.setEnabled(k.siapDijual());
        hapus.addActionListener(e -> {
            if (Pesan.konfirmasi(this, "Hapus karya \"" + k.getJudul() + "\"?")) {
                try {
                    kontrol.hapusKarya(k.getKode());
                    dispose();
                } catch (GalerioException ex) {
                    Pesan.galat(this, ex);
                }
            }
        });
        ubah.addActionListener(e -> {
            dispose();
            new DialogKarya(induk, kontrol, k).setVisible(true);
        });
        jual.addActionListener(e -> {
            dispose();
            saatJual.run();
        });
        tombol.add(hapus);
        tombol.add(ubah);
        tombol.add(jual);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(info, BorderLayout.CENTER);
        kanan.add(tombol, BorderLayout.SOUTH);
        add(gambar, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);
        setPreferredSize(new Dimension(800, 500));
        pack();
        setLocationRelativeTo(induk);
    }

    private static JPanel baris(String nama, String nilai) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(0f);
        p.setMaximumSize(new Dimension(340, 26));
        p.add(TemaGalerio.label(nama, Font.PLAIN, 13f, TemaGalerio.TEKS_PUDAR), BorderLayout.WEST);
        p.add(TemaGalerio.label(nilai, Font.BOLD, 13f, TemaGalerio.TEKS), BorderLayout.EAST);
        return p;
    }
}
