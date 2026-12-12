package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import eksepsi.GalerioException;
import model.Karya;
import model.PabrikKarya;
import model.Seniman;

/** Formulir tambah dan ubah karya. Isian khusus berganti label sesuai jenis yang dipilih. */
// Dibantu AI (Claude): dialog formulir dengan validasi lewat controller dan Factory untuk objek baru.
public class DialogKarya extends JDialog {

    private static final String[] GAMBAR = {"senja.png", "hutan.png", "pasar.png", "penari.png",
        "garuda.png", "neon.png", "samudra.png", "gadang.png"};

    private final KontrolGaleri kontrol;
    private final Karya lama;
    private final JTextField kode = new JTextField(18);
    private final JComboBox<String> jenis = new JComboBox<>(PabrikKarya.DAFTAR_JENIS);
    private final JTextField judul = new JTextField(18);
    private final JComboBox<Seniman> seniman;
    private final JTextField tahun = new JTextField(String.valueOf(LocalDate.now().getYear()));
    private final JTextField harga = new JTextField();
    private final JLabel labelAtr1 = new JLabel();
    private final JLabel labelAtr2 = new JLabel();
    private final JTextField atr1 = new JTextField();
    private final JTextField atr2 = new JTextField();
    private final JComboBox<String> gambar = new JComboBox<>(GAMBAR);
    private final JTextArea deskripsi = new JTextArea(4, 18);

    /** @param lama karya yang diubah, atau null untuk karya baru */
    public DialogKarya(Frame induk, KontrolGaleri kontrol, Karya lama) {
        super(induk, lama == null ? "Tambah Karya" : "Ubah Karya", true);
        this.kontrol = kontrol;
        this.lama = lama;
        List<Seniman> daftar = kontrol.daftarSeniman();
        seniman = new JComboBox<>(daftar.toArray(new Seniman[0]));
        gambar.setEditable(true);
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBackground(TemaGalerio.LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(18, 22, 8, 22));
        int b = 0;
        b = baris(isi, b, "Kode karya", kode);
        b = baris(isi, b, "Jenis", jenis);
        b = baris(isi, b, "Judul", judul);
        b = baris(isi, b, "Seniman", seniman);
        b = baris(isi, b, "Tahun", tahun);
        b = baris(isi, b, "Harga (Rp)", harga);
        b = baris(isi, b, labelAtr1, atr1);
        b = baris(isi, b, labelAtr2, atr2);
        b = baris(isi, b, "Gambar", gambar);
        b = baris(isi, b, "Deskripsi", new JScrollPane(deskripsi));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        tombol.setBackground(TemaGalerio.LATAR);
        var batal = TemaGalerio.tombolSekunder("Batal");
        var simpan = TemaGalerio.tombolUtama("Simpan");
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(e -> simpan());
        tombol.add(batal);
        tombol.add(simpan);

        jenis.addActionListener(e -> sesuaikanLabel());
        if (lama != null) {
            isiDariKarya(lama);
        } else {
            sesuaikanLabel();
        }
        getContentPane().setBackground(TemaGalerio.LATAR);
        add(isi, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(simpan);
        pack();
        setLocationRelativeTo(induk);
    }

    private static int baris(JPanel p, int b, String teks, Component isi) {
        return baris(p, b, new JLabel(teks), isi);
    }

    private static int baris(JPanel p, int b, JLabel label, Component isi) {
        label.setFont(TemaGalerio.huruf(java.awt.Font.BOLD, 12f));
        label.setForeground(TemaGalerio.TEKS_PUDAR);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = b;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(8, 0, 2, 14);
        p.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 2, 0);
        p.add(isi, c);
        return b + 1;
    }

    private void sesuaikanLabel() {
        String j = (String) jenis.getSelectedItem();
        switch (j) {
            case "Lukisan" -> {
                labelAtr1.setText("Panjang (cm)");
                labelAtr2.setText("Lebar (cm)");
            }
            case "Patung" -> {
                labelAtr1.setText("Berat (kg)");
                labelAtr2.setText("Tinggi (cm)");
            }
            default -> {
                labelAtr1.setText("Ukuran berkas (MB)");
                labelAtr2.setText("Format berkas");
            }
        }
    }

    private void isiDariKarya(Karya k) {
        kode.setText(k.getKode());
        kode.setEditable(false);
        jenis.setSelectedItem(k.jenis());
        jenis.setEnabled(false);
        judul.setText(k.getJudul());
        for (int i = 0; i < seniman.getItemCount(); i++) {
            if (seniman.getItemAt(i).getId().equals(k.getIdSeniman())) {
                seniman.setSelectedIndex(i);
            }
        }
        tahun.setText(String.valueOf(k.getTahun()));
        harga.setText(String.valueOf(k.getHarga()));
        String[] a = k.atributKhusus();
        atr1.setText(a[0]);
        atr2.setText(a[1]);
        gambar.setSelectedItem(k.getBerkasGambar());
        deskripsi.setText(k.getDeskripsi());
        sesuaikanLabel();
    }

    private void simpan() {
        try {
            Seniman s = (Seniman) seniman.getSelectedItem();
            int th;
            long hg;
            try {
                th = Integer.parseInt(tahun.getText().trim());
                hg = Long.parseLong(harga.getText().trim().replace(".", ""));
            } catch (NumberFormatException e) {
                throw new eksepsi.DataTidakValidException("Tahun dan harga harus berupa angka bulat.");
            }
            Karya k = PabrikKarya.buat((String) jenis.getSelectedItem(), kode.getText().trim(),
                    judul.getText().trim(), s == null ? "" : s.getId(), th, hg,
                    deskripsi.getText().trim(), String.valueOf(gambar.getSelectedItem()),
                    atr1.getText(), atr2.getText());
            if (lama == null) {
                kontrol.tambahKarya(k);
            } else {
                k.setStatus(lama.getStatus());
                kontrol.ubahKarya(k);
            }
            dispose();
        } catch (GalerioException e) {
            Pesan.galat(this, e);
        }
    }
}
