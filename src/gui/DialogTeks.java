package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Formulir sederhana beberapa isian teks, dipakai untuk seniman dan pembeli. */
public class DialogTeks extends JDialog {

    private final JTextField[] isian;
    private String[] hasil;

    /**
     * @param label nama tiap isian
     * @param awal nilai awal tiap isian (boleh null untuk data baru)
     * @param kunciPertama true bila isian pertama (kode) tidak boleh diubah
     */
    public DialogTeks(Frame induk, String judul, String[] label, String[] awal, boolean kunciPertama) {
        super(induk, judul, true);
        isian = new JTextField[label.length];
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBackground(TemaGalerio.LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(18, 22, 8, 22));
        for (int i = 0; i < label.length; i++) {
            isian[i] = new JTextField(awal == null ? "" : awal[i], 22);
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(6, 0, 6, 14);
            JLabel l = new JLabel(label[i]);
            l.setForeground(TemaGalerio.TEKS_PUDAR);
            isi.add(l, c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(6, 0, 6, 0);
            isi.add(isian[i], c);
        }
        if (kunciPertama) {
            isian[0].setEditable(false);
        }
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        tombol.setBackground(TemaGalerio.LATAR);
        var batal = TemaGalerio.tombolSekunder("Batal");
        var simpan = TemaGalerio.tombolUtama("Simpan");
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(e -> {
            hasil = new String[isian.length];
            for (int i = 0; i < isian.length; i++) {
                hasil[i] = isian[i].getText().trim();
            }
            dispose();
        });
        tombol.add(batal);
        tombol.add(simpan);
        getContentPane().setBackground(TemaGalerio.LATAR);
        add(isi, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(simpan);
        pack();
        setLocationRelativeTo(induk);
    }

    /** Menampilkan dialog dan mengembalikan isian, atau null bila dibatalkan. */
    public String[] tampilkan() {
        setVisible(true);
        return hasil;
    }
}
