package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import util.FormatUang;

/** Ringkasan galeri: empat kartu angka dan diagram batang pendapatan per jenis karya. */
// Dibantu AI (Claude): dasbor dengan custom painting diagram batang tanpa pustaka luar.
public class PanelDasbor extends JPanel implements PengamatGaleri {

    private final KontrolGaleri kontrol;
    private final JPanel angka = new JPanel(new GridLayout(1, 4, 16, 0));
    private final Diagram diagram = new Diagram();

    public PanelDasbor(KontrolGaleri kontrol) {
        super(new BorderLayout(0, 18));
        this.kontrol = kontrol;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 18, 18, 18));
        angka.setOpaque(false);
        angka.setPreferredSize(new Dimension(100, 104));
        add(angka, BorderLayout.NORTH);
        add(diagram, BorderLayout.CENTER);
        kontrol.tambahPengamat(this);
        segarkan();
    }

    private void segarkan() {
        angka.removeAll();
        angka.add(kartu("Total karya", String.valueOf(kontrol.jumlahKarya()), TemaGalerio.ARANG));
        angka.add(kartu("Tersedia", String.valueOf(kontrol.jumlahTersedia()), TemaGalerio.HIJAU));
        angka.add(kartu("Terjual", String.valueOf(kontrol.jumlahTerjual()), TemaGalerio.MERAH));
        angka.add(kartu("Total pendapatan", FormatUang.rupiah(kontrol.totalPendapatan()), TemaGalerio.EMAS_GELAP));
        diagram.data = kontrol.pendapatanPerJenis();
        angka.revalidate();
        angka.repaint();
        diagram.repaint();
    }

    private static JComponent kartu(String judul, String nilai, Color warna) {
        return new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                TemaGalerio.aktifkanHalus(g2);
                g2.setColor(TemaGalerio.PUTIH);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 4, 18, 18);
                g2.setColor(warna);
                g2.fillRoundRect(0, 18, 5, getHeight() - 40, 5, 5);
                g2.setColor(TemaGalerio.TEKS_PUDAR);
                g2.setFont(TemaGalerio.huruf(Font.PLAIN, 12f));
                g2.drawString(judul.toUpperCase(), 22, 32);
                g2.setColor(warna);
                float ukuran = 30f;
                g2.setFont(TemaGalerio.judul(ukuran));
                while (g2.getFontMetrics().stringWidth(nilai) > getWidth() - 40 && ukuran > 14f) {
                    ukuran -= 2f;
                    g2.setFont(TemaGalerio.judul(ukuran));
                }
                g2.drawString(nilai, 22, 76);
            }
        };
    }

    private static final class Diagram extends JComponent {
        Map<String, Long> data = Map.of();

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            TemaGalerio.aktifkanHalus(g2);
            g2.setColor(TemaGalerio.PUTIH);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.setColor(TemaGalerio.TEKS);
            g2.setFont(TemaGalerio.judul(18f));
            g2.drawString("Pendapatan per jenis karya", 24, 36);
            if (data.isEmpty()) {
                g2.setColor(TemaGalerio.TEKS_PUDAR);
                g2.setFont(TemaGalerio.huruf(Font.PLAIN, 14f));
                g2.drawString("Belum ada penjualan. Proses penjualan pertama untuk melihat diagram.", 24, 80);
                return;
            }
            long maks = data.values().stream().mapToLong(Long::longValue).max().orElse(1);
            int kiri = 150;
            int atas = 64;
            int barisTinggi = Math.min(52, Math.max(30, (getHeight() - atas - 24) / data.size()));
            int lebarMaks = getWidth() - kiri - 190;
            int i = 0;
            for (Map.Entry<String, Long> e : data.entrySet()) {
                int y = atas + i * barisTinggi;
                g2.setColor(TemaGalerio.TEKS);
                g2.setFont(TemaGalerio.huruf(Font.BOLD, 13f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(e.getKey(), 24, y + barisTinggi / 2 + fm.getAscent() / 2 - 6);
                int w = (int) Math.max(6, lebarMaks * (double) e.getValue() / maks);
                g2.setPaint(new GradientPaint(kiri, 0, TemaGalerio.EMAS, kiri + w, 0, TemaGalerio.EMAS_GELAP));
                g2.fillRoundRect(kiri, y, w, barisTinggi - 16, 10, 10);
                g2.setColor(TemaGalerio.TEKS);
                g2.setFont(TemaGalerio.huruf(Font.PLAIN, 13f));
                g2.drawString(FormatUang.rupiah(e.getValue()), kiri + w + 12, y + (barisTinggi - 16) / 2 + 5);
                i++;
            }
        }
    }

    @Override
    public void galeriBerubah(String pesan) {
        SwingUtilities.invokeLater(this::segarkan);
    }
}
