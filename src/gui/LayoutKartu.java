package gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/** Tata letak kisi yang menyesuaikan jumlah kolom dengan lebar jendela (kartu turun ke baris baru). */
public class LayoutKartu implements LayoutManager {

    private final int jarak;

    public LayoutKartu(int jarak) {
        this.jarak = jarak;
    }

    private int kolom(Container c) {
        Insets in = c.getInsets();
        int lebar = c.getWidth() - in.left - in.right;
        return Math.max(1, (lebar + jarak) / (KartuKarya.LEBAR + jarak));
    }

    @Override
    public void layoutContainer(Container c) {
        Insets in = c.getInsets();
        int k = kolom(c);
        int total = k * KartuKarya.LEBAR + (k - 1) * jarak;
        int awal = in.left + Math.max(0, (c.getWidth() - in.left - in.right - total) / 2);
        for (int i = 0; i < c.getComponentCount(); i++) {
            Component m = c.getComponent(i);
            m.setBounds(awal + (i % k) * (KartuKarya.LEBAR + jarak),
                    in.top + (i / k) * (KartuKarya.TINGGI + jarak),
                    KartuKarya.LEBAR, KartuKarya.TINGGI);
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container c) {
        Insets in = c.getInsets();
        int k = kolom(c);
        int baris = (c.getComponentCount() + k - 1) / k;
        return new Dimension(KartuKarya.LEBAR + in.left + in.right,
                in.top + in.bottom + Math.max(0, baris * (KartuKarya.TINGGI + jarak) - jarak));
    }

    @Override
    public Dimension minimumLayoutSize(Container c) {
        return preferredLayoutSize(c);
    }

    @Override
    public void addLayoutComponent(String nama, Component m) {
    }

    @Override
    public void removeLayoutComponent(Component m) {
    }
}
