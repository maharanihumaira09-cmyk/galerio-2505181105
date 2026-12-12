package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import berkas.EksporLaporan;
import model.Penjualan;

/** Menampilkan nota dalam huruf monospasi dan menyediakan tombol simpan ke berkas teks. */
public class DialogStruk extends JDialog {

    public DialogStruk(Frame induk, Penjualan nota) {
        super(induk, "Nota " + nota.getNomor(), true);
        String teks = EksporLaporan.teksNota(nota);
        JTextArea area = new JTextArea(teks);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(new java.awt.Color(0xFFFDF7));
        area.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JScrollPane gulir = new JScrollPane(area);
        gulir.setPreferredSize(new Dimension(520, 480));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        tombol.setBackground(TemaGalerio.LATAR);
        var simpan = TemaGalerio.tombolSekunder("Simpan .txt");
        var tutup = TemaGalerio.tombolUtama("Tutup");
        simpan.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("nota-" + nota.getNomor() + ".txt"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    EksporLaporan.tulisNota(teks, fc.getSelectedFile());
                    Pesan.info(this, "Nota disimpan di " + fc.getSelectedFile().getAbsolutePath());
                } catch (IOException ex) {
                    Pesan.info(this, "Nota gagal disimpan: " + ex.getMessage());
                }
            }
        });
        tutup.addActionListener(e -> dispose());
        tombol.add(simpan);
        tombol.add(tutup);
        add(gulir, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(induk);
    }
}
