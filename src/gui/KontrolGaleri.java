package gui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import aturan.AturanDiskon;
import basisdata.PaketDAO;
import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;
import model.Karya;
import model.Pembeli;
import model.Penjualan;
import model.Seniman;
import model.StatusKarya;

/**
 * Pengendali (Controller) aplikasi Galerio. Seluruh aturan alur ada di sini dan tidak ada
 * satu pun kelas Swing, sehingga dapat diuji tanpa tampilan. Tampilan hanya memanggil method ini
 * dan memperbarui diri ketika diberi tahu lewat {@link PengamatGaleri} (pattern Observer).
 */
// Dibantu AI (Claude): controller bebas Swing + Observer (syarat teknis 3 dan 5).
public class KontrolGaleri {

    private final PaketDAO dao;
    private final List<PengamatGaleri> pengamat = new ArrayList<>();

    private List<Karya> karya = new ArrayList<>();
    private List<Seniman> seniman = new ArrayList<>();
    private List<Pembeli> pembeli = new ArrayList<>();
    private List<Penjualan> penjualan = new ArrayList<>();

    public KontrolGaleri(PaketDAO dao) {
        this.dao = dao;
    }

    // ---------- Observer ----------

    public void tambahPengamat(PengamatGaleri p) {
        pengamat.add(p);
    }

    public void hapusPengamat(PengamatGaleri p) {
        pengamat.remove(p);
    }

    private void beritahu(String pesan) {
        for (PengamatGaleri p : new ArrayList<>(pengamat)) {
            p.galeriBerubah(pesan);
        }
    }

    // ---------- Pembacaan ----------

    /** Membaca ulang seluruh data dari sumber data lalu memberi tahu pengamat. */
    public void muat() throws GalerioException {
        karya = dao.karya().semua();
        seniman = dao.seniman().semua();
        pembeli = dao.pembeli().semua();
        penjualan = dao.penjualan().semua();
        beritahu("Data dimuat: " + karya.size() + " karya, " + seniman.size() + " seniman.");
    }

    public List<Karya> daftarKarya() { return List.copyOf(karya); }
    public List<Seniman> daftarSeniman() { return List.copyOf(seniman); }
    public List<Pembeli> daftarPembeli() { return List.copyOf(pembeli); }
    public List<Penjualan> daftarPenjualan() { return List.copyOf(penjualan); }

    public Seniman cariSeniman(String id) {
        for (Seniman s : seniman) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    public String namaSeniman(String id) {
        Seniman s = cariSeniman(id);
        return s == null ? "(tidak diketahui)" : s.getNama();
    }

    /**
     * Menyaring karya untuk katalog.
     *
     * @param kata kata kunci pada judul atau nama seniman (huruf besar/kecil diabaikan, boleh kosong)
     * @param jenis "Semua" atau salah satu jenis karya
     * @param hanyaTersedia true bila karya terjual disembunyikan
     */
    public List<Karya> cari(String kata, String jenis, boolean hanyaTersedia) {
        return cari(kata, jenis, hanyaTersedia, Comparator.comparing(Karya::getKode));
    }

    /**
     * Sama dengan {@link #cari(String, String, boolean)} tetapi hasilnya diurutkan.
     *
     * @param urutan pembanding yang menentukan urutan tampil, misalnya harga termurah lebih dulu
     */
    // Dibantu AI (Claude): pengurutan memakai Comparator (syarat teknis 3).
    public List<Karya> cari(String kata, String jenis, boolean hanyaTersedia,
                            Comparator<Karya> urutan) {
        String kunci = kata == null ? "" : kata.trim().toLowerCase();
        List<Karya> hasil = new ArrayList<>();
        for (Karya k : karya) {
            boolean cocokKata = kunci.isEmpty()
                    || k.getJudul().toLowerCase().contains(kunci)
                    || namaSeniman(k.getIdSeniman()).toLowerCase().contains(kunci);
            boolean cocokJenis = jenis == null || jenis.equals("Semua") || k.jenis().equals(jenis);
            boolean cocokStatus = !hanyaTersedia || k.siapDijual();
            if (cocokKata && cocokJenis && cocokStatus) {
                hasil.add(k);
            }
        }
        hasil.sort(urutan);
        return hasil;
    }

    // ---------- Statistik ----------

    public int jumlahKarya() { return karya.size(); }

    public int jumlahTersedia() {
        return (int) karya.stream().filter(Karya::siapDijual).count();
    }

    public int jumlahTerjual() { return karya.size() - jumlahTersedia(); }

    public long totalPendapatan() {
        return penjualan.stream().mapToLong(Penjualan::total).sum();
    }

    /** Pendapatan karya terjual per jenis (harga saat jual), urutan sesuai kemunculan. */
    public Map<String, Long> pendapatanPerJenis() {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Penjualan p : penjualan) {
            p.getDetail().forEach(d ->
                    hasil.merge(d.getKarya().jenis(), d.getHargaSaatJual(), Long::sum));
        }
        return hasil;
    }

    // ---------- Karya ----------

    private void periksaKarya(Karya k) throws DataTidakValidException {
        if (k.getKode().isBlank()) {
            throw new DataTidakValidException("Kode karya wajib diisi.");
        }
        if (k.getJudul().isBlank()) {
            throw new DataTidakValidException("Judul karya wajib diisi.");
        }
        if (k.getHarga() <= 0) {
            throw new DataTidakValidException("Harga harus lebih dari nol.");
        }
        int batasAtas = LocalDate.now().getYear() + 1;
        if (k.getTahun() < 1000 || k.getTahun() > batasAtas) {
            throw new DataTidakValidException("Tahun karya harus antara 1000 dan " + batasAtas + ".");
        }
        if (cariSeniman(k.getIdSeniman()) == null) {
            throw new DataTidakValidException("Pilih seniman yang terdaftar.");
        }
    }

    public void tambahKarya(Karya k) throws GalerioException {
        periksaKarya(k);
        dao.karya().simpan(k);
        muat();
        beritahu("Karya \"" + k.getJudul() + "\" ditambahkan.");
    }

    public void ubahKarya(Karya k) throws GalerioException {
        periksaKarya(k);
        dao.karya().perbarui(k);
        muat();
        beritahu("Karya \"" + k.getJudul() + "\" diperbarui.");
    }

    public void hapusKarya(String kode) throws GalerioException {
        dao.karya().hapus(kode);
        muat();
        beritahu("Karya " + kode + " dihapus.");
    }

    // ---------- Seniman & Pembeli ----------

    public void tambahSeniman(Seniman s) throws GalerioException {
        if (s.getId().isBlank() || s.getNama().isBlank()) {
            throw new DataTidakValidException("Kode dan nama seniman wajib diisi.");
        }
        dao.seniman().simpan(s);
        muat();
        beritahu("Seniman " + s.getNama() + " ditambahkan.");
    }

    public void ubahSeniman(Seniman s) throws GalerioException {
        if (s.getNama().isBlank()) {
            throw new DataTidakValidException("Nama seniman wajib diisi.");
        }
        dao.seniman().perbarui(s);
        muat();
        beritahu("Seniman " + s.getNama() + " diperbarui.");
    }

    public void hapusSeniman(String id) throws GalerioException {
        dao.seniman().hapus(id);
        muat();
        beritahu("Seniman " + id + " dihapus.");
    }

    public void tambahPembeli(Pembeli p) throws GalerioException {
        periksaPembeli(p);
        dao.pembeli().simpan(p);
        muat();
        beritahu("Pembeli " + p.getNama() + " ditambahkan.");
    }

    public void ubahPembeli(Pembeli p) throws GalerioException {
        periksaPembeli(p);
        dao.pembeli().perbarui(p);
        muat();
        beritahu("Pembeli " + p.getNama() + " diperbarui.");
    }

    public void hapusPembeli(String id) throws GalerioException {
        dao.pembeli().hapus(id);
        muat();
        beritahu("Pembeli " + id + " dihapus.");
    }

    private void periksaPembeli(Pembeli p) throws DataTidakValidException {
        if (p.getId().isBlank() || p.getNama().isBlank()) {
            throw new DataTidakValidException("Kode dan nama pembeli wajib diisi.");
        }
        if (!p.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new DataTidakValidException("Format surel tidak valid, contoh: nama@contoh.id");
        }
    }

    // ---------- Penjualan ----------

    /**
     * Menyusun nota sementara untuk ditampilkan sebelum penjualan diproses.
     * Ongkos kirim dijumlahkan dari tiap karya secara polimorfis (karya digital bernilai nol),
     * diskon dihitung oleh strategi yang dipilih.
     */
    // Dibantu AI (Claude): memakai Strategy AturanDiskon dan polimorfisme biayaPengiriman().
    public Penjualan susunNota(Pembeli pembeli, List<Karya> dipilih, AturanDiskon aturan)
            throws GalerioException {
        if (pembeli == null) {
            throw new DataTidakValidException("Pilih pembeli terlebih dahulu.");
        }
        if (dipilih.isEmpty()) {
            throw new DataTidakValidException("Pilih sedikitnya satu karya.");
        }
        long ongkir = 0;
        long subtotal = 0;
        for (Karya k : dipilih) {
            ongkir += k.biayaPengiriman();
            subtotal += k.getHarga();
        }
        long diskon = aturan.hitung(subtotal, dipilih.size());
        Penjualan nota = new Penjualan(dao.penjualan().nomorBerikut(), LocalDate.now(),
                pembeli, aturan.nama(), ongkir, diskon);
        for (Karya k : dipilih) {
            nota.tambahDetail(k);
        }
        return nota;
    }

    /**
     * Memproses nota: menandai tiap karya terjual lalu menyimpan nota dalam satu transaksi.
     * Bila penyimpanan gagal, status karya di memori dikembalikan agar tampilan tetap benar.
     *
     * @throws eksepsi.KaryaSudahTerjualException bila salah satu karya sudah terjual
     */
    public void proses(Penjualan nota) throws GalerioException {
        List<Karya> sudahDitandai = new ArrayList<>();
        try {
            for (var d : nota.getDetail()) {
                d.getKarya().tandaiTerjual();
                sudahDitandai.add(d.getKarya());
            }
            dao.penjualan().simpan(nota);
        } catch (GalerioException e) {
            sudahDitandai.forEach(k -> k.setStatus(StatusKarya.TERSEDIA));
            muat();
            throw e;
        }
        muat();
        beritahu("Nota " + nota.getNomor() + " tercatat: " + nota.jumlahKarya() + " karya.");
    }
}
