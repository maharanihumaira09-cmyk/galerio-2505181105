package gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import javax.swing.JPanel;
import model.Karya;
import util.FormatUang;

/** Kartu satu karya di katalog: gambar, judul, seniman, harga, dan lencana status. */
// Dibantu AI (Claude): komponen Swing kustom dengan paintComponent (custom painting).
public class KartuKarya extends JPanel {

    public static final int LEBAR = 250;
    public static final int TINGGI = 330;

    private final Karya karya;
    private final String namaSeniman;
    private boolean disorot;

    public KartuKarya(Karya karya, String namaSeniman, Consumer<Karya> saatDiklik) {
        this.karya = karya;
        this.namaSeniman = namaSeniman;
        setOpaque(false);
        setPreferredSize(new Dimension(LEBAR, TINGGI));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                disorot = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                disorot = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                saatDiklik.accept(karya);
            }
        });
    }

    public Karya getKarya() {
        return karya;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        TemaGalerio.aktifkanHalus(g2);
        int w = getWidth() - 8;
        int h = getHeight() - 8;
        int x = 4;
        int y = disorot ? 0 : 4;

        // bayangan lembut
        for (int i = 4; i > 0; i--) {
            g2.setColor(new Color(0, 0, 0, disorot ? 14 : 8));
            g2.fillRoundRect(x - i + 2, y - i + 6, w + 2 * i - 4, h + 2 * i - 4, 22, 22);
        }
        Shape bentuk = new RoundRectangle2D.Float(x, y, w, h, 18, 18);
        g2.setColor(TemaGalerio.PUTIH);
        g2.fill(bentuk);

        // gambar dipotong mengikuti sudut kartu bagian atas
        int tinggiGambar = 220;
        Shape lama = g2.getClip();
        g2.clip(bentuk);
        BufferedImage img = PemuatGambar.ambil(karya.getBerkasGambar());
        double skala = Math.max((double) w / img.getWidth(), (double) tinggiGambar / img.getHeight());
        int lw = (int) (img.getWidth() * skala);
        int lh = (int) (img.getHeight() * skala);
        g2.setClip(new java.awt.Rectangle(x, y, w, tinggiGambar));
        g2.clip(bentuk);
        g2.drawImage(img, x + (w - lw) / 2, y + (tinggiGambar - lh) / 2, lw, lh, null);
        g2.setClip(lama);

        // lencana jenis
        lencana(g2, karya.jenis().toUpperCase(), x + 12, y + 12, new Color(31, 36, 48, 215), Color.WHITE);
        if (!karya.siapDijual()) {
            g2.setColor(new Color(255, 255, 255, 120));
            g2.setClip(new java.awt.Rectangle(x, y, w, tinggiGambar));
            g2.clip(bentuk);
            g2.fillRect(x, y, w, tinggiGambar);
            g2.setClip(lama);
            lencana(g2, "TERJUAL", x + w - 82, y + 12, TemaGalerio.MERAH, Color.WHITE);
        }

        // teks
        int ty = y + tinggiGambar + 26;
        g2.setColor(TemaGalerio.TEKS);
        g2.setFont(TemaGalerio.judul(16f));
        g2.drawString(potong(g2, karya.getJudul(), w - 28), x + 14, ty);
        g2.setColor(TemaGalerio.TEKS_PUDAR);
        g2.setFont(TemaGalerio.huruf(Font.PLAIN, 12f));
        g2.drawString(potong(g2, namaSeniman + "  ·  " + karya.getTahun(), w - 28), x + 14, ty + 20);
        g2.setColor(karya.siapDijual() ? TemaGalerio.EMAS_GELAP : TemaGalerio.TEKS_PUDAR);
        g2.setFont(TemaGalerio.huruf(Font.BOLD, 15f));
        g2.drawString(FormatUang.rupiah(karya.getHarga()), x + 14, ty + 44);
        g2.dispose();
    }

    private static void lencana(Graphics2D g2, String teks, int x, int y, Color latar, Color huruf) {
        g2.setFont(TemaGalerio.huruf(Font.BOLD, 10f));
        FontMetrics fm = g2.getFontMetrics();
        int lebar = fm.stringWidth(teks) + 16;
        g2.setColor(latar);
        g2.fillRoundRect(x, y, lebar, 22, 22, 22);
        g2.setColor(huruf);
        g2.drawString(teks, x + 8, y + 15);
    }

    private static String potong(Graphics2D g2, String s, int lebar) {
        FontMetrics fm = g2.getFontMetrics();
        if (fm.stringWidth(s) <= lebar) {
            return s;
        }
        while (s.length() > 1 && fm.stringWidth(s + "…") > lebar) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "…";
    }
}
