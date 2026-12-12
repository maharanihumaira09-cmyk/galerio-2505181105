package gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Warna, huruf, dan pembuat komponen bergaya seragam agar seluruh jendela terlihat satu desain. */
// Dibantu AI (Claude): tema visual galeri (gading, arang, emas) dan helper komponen.
public final class TemaGalerio {

    public static final Color LATAR = new Color(0xFAF7F2);
    public static final Color PUTIH = Color.WHITE;
    public static final Color ARANG = new Color(0x1F2430);
    public static final Color ARANG_TERANG = new Color(0x2C3342);
    public static final Color EMAS = new Color(0xC8A24A);
    public static final Color EMAS_GELAP = new Color(0xA8832E);
    public static final Color TEKS = new Color(0x2B2B2B);
    public static final Color TEKS_PUDAR = new Color(0x7A7468);
    public static final Color GARIS = new Color(0xE6DFD2);
    public static final Color HIJAU = new Color(0x2E7D5B);
    public static final Color MERAH = new Color(0xB3402F);

    private TemaGalerio() {
    }

    public static Font huruf(int gaya, float ukuran) {
        return new Font("SansSerif", gaya, 1).deriveFont(gaya, ukuran);
    }

    public static Font judul(float ukuran) {
        return new Font("Serif", Font.BOLD, 1).deriveFont(Font.BOLD, ukuran);
    }

    public static void aktifkanHalus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }

    public static JButton tombolUtama(String teks) {
        return tombol(teks, EMAS, ARANG);
    }

    public static JButton tombolSekunder(String teks) {
        return tombol(teks, new Color(0xEFE9DC), TEKS);
    }

    public static JButton tombolBahaya(String teks) {
        return tombol(teks, new Color(0xF3DAD5), MERAH);
    }

    private static JButton tombol(String teks, Color latar, Color warnaTeks) {
        JButton b = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                aktifkanHalus(g);
                Color c = getModel().isPressed() ? latar.darker()
                        : getModel().isRollover() ? latar.brighter() : latar;
                if (!isEnabled()) {
                    c = new Color(0xE0DCD3);
                }
                g.setColor(c);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                super.paintComponent(g);
            }
        };
        b.setFont(huruf(Font.BOLD, 13f));
        b.setForeground(warnaTeks);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setRolloverEnabled(true);
        return b;
    }

    public static JLabel label(String teks, int gaya, float ukuran, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(huruf(gaya, ukuran));
        l.setForeground(warna);
        return l;
    }

    /** Memberi tabel tampilan bersih: baris selang-seling, header arang, tinggi baris lega. */
    public static void gayaTabel(JTable t) {
        t.setRowHeight(34);
        t.setShowVerticalLines(false);
        t.setGridColor(GARIS);
        t.setFont(huruf(Font.PLAIN, 13f));
        t.setSelectionBackground(new Color(0xF1E6C6));
        t.setSelectionForeground(TEKS);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tb, Object v,
                    boolean sel, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(tb, v, sel, false, baris, kolom);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setForeground(TEKS);
                if (!sel) {
                    setBackground(baris % 2 == 0 ? PUTIH : new Color(0xFCFAF6));
                }
                return this;
            }
        });
        JTableHeader h = t.getTableHeader();
        h.setPreferredSize(new Dimension(100, 38));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tb, Object v,
                    boolean sel, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(tb, v, false, false, baris, kolom);
                setBackground(ARANG);
                setForeground(Color.WHITE);
                setFont(huruf(Font.BOLD, 12f));
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
    }
}
