package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.Karya;
import model.PabrikKarya;

/** Katalog karya berupa kisi kartu dengan pencarian, penyaring jenis, dan penyaring ketersediaan. */
// Dibantu AI (Claude): panel katalog yang menjadi pengamat controller (Observer).
public class PanelKatalog extends JPanel implements PengamatGaleri {

    private final KontrolGaleri kontrol;
    private final Frame induk;
    private final Consumer<Karya> saatJual;
    private final PanelKartu kisi = new PanelKartu();
    private final JTextField cari = new JTextField(18);
    private final JComboBox<String> jenis;
    private final JComboBox<String> urutan = new JComboBox<>(new String[]{
        "Kode", "Judul A-Z", "Harga termurah", "Harga termahal", "Tahun terbaru"});
    private final JCheckBox hanyaTersedia = new JCheckBox("Hanya yang tersedia");
    private final JLabel jumlah = new JLabel();

    public PanelKatalog(Frame induk, KontrolGaleri kontrol, Consumer<Karya> saatJual) {
        super(new BorderLayout());
        this.induk = induk;
        this.kontrol = kontrol;
        this.saatJual = saatJual;
        setOpaque(false);
        List<String> pilihan = new ArrayList<>(List.of("Semua"));
        pilihan.addAll(List.of(PabrikKarya.DAFTAR_JENIS));
        jenis = new JComboBox<>(pilihan.toArray(new String[0]));
        hanyaTersedia.setOpaque(false);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        cari.putClientProperty("JTextField.placeholderText", "Cari judul atau seniman…");
        cari.setToolTipText("Cari judul atau nama seniman");
        bar.add(new JLabel("Cari"));
        bar.add(cari);
        bar.add(jenis);
        bar.add(new JLabel("Urut"));
        bar.add(urutan);
        bar.add(hanyaTersedia);
        var tambah = TemaGalerio.tombolUtama("+ Tambah Karya");
        tambah.addActionListener(e -> new DialogKarya(induk, kontrol, null).setVisible(true));
        bar.add(tambah);
        jumlah.setFont(TemaGalerio.huruf(Font.PLAIN, 12f));
        jumlah.setForeground(TemaGalerio.TEKS_PUDAR);
        bar.add(jumlah);

        JScrollPane gulir = new JScrollPane(kisi);
        gulir.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.getVerticalScrollBar().setUnitIncrement(24);

        add(bar, BorderLayout.NORTH);
        add(gulir, BorderLayout.CENTER);

        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { segarkan(); }
            public void removeUpdate(DocumentEvent e) { segarkan(); }
            public void changedUpdate(DocumentEvent e) { segarkan(); }
        });
        jenis.addActionListener(e -> segarkan());
        urutan.addActionListener(e -> segarkan());
        hanyaTersedia.addActionListener(e -> segarkan());
        kontrol.tambahPengamat(this);
        segarkan();
    }

    private void segarkan() {
        kisi.removeAll();
        List<Karya> hasil = kontrol.cari(cari.getText(), (String) jenis.getSelectedItem(),
                hanyaTersedia.isSelected(), pembandingTerpilih());
        for (Karya k : hasil) {
            kisi.add(new KartuKarya(k, kontrol.namaSeniman(k.getIdSeniman()), this::buka));
        }
        jumlah.setText(hasil.size() + " karya");
        kisi.revalidate();
        kisi.repaint();
    }

    private Comparator<Karya> pembandingTerpilih() {
        return switch ((String) urutan.getSelectedItem()) {
            case "Judul A-Z" -> Comparator.comparing(Karya::getJudul, String.CASE_INSENSITIVE_ORDER);
            case "Harga termurah" -> Comparator.comparingLong(Karya::getHarga);
            case "Harga termahal" -> Comparator.comparingLong(Karya::getHarga).reversed();
            case "Tahun terbaru" -> Comparator.comparingInt(Karya::getTahun).reversed();
            default -> Comparator.comparing(Karya::getKode);
        };
    }

    private void buka(Karya k) {
        new DialogDetailKarya(induk, kontrol, k, () -> saatJual.accept(k)).setVisible(true);
    }

    @Override
    public void galeriBerubah(String pesan) {
        SwingUtilities.invokeLater(this::segarkan);
    }
}
