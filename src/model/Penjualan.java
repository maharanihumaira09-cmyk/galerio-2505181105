package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Satu transaksi penjualan oleh satu pembeli atas satu karya atau lebih.
 * Detail dibuat di dalam kelas ini (komposisi) sehingga ikut hilang bersama penjualannya,
 * sedangkan pembeli dan karya hanya dirujuk (asosiasi).
 */
public class Penjualan {

    private final String nomor;
    private final LocalDate tanggal;
    private final Pembeli pembeli;
    private final String namaAturan;
    private final long ongkir;
    private final long diskon;
    private final List<DetailPenjualan> detail = new ArrayList<>();

    public Penjualan(String nomor, LocalDate tanggal, Pembeli pembeli,
                     String namaAturan, long ongkir, long diskon) {
        this.nomor = nomor;
        this.tanggal = tanggal;
        this.pembeli = pembeli;
        this.namaAturan = namaAturan;
        this.ongkir = ongkir;
        this.diskon = diskon;
    }

    /** Menambah karya dengan harga katalog saat ini. */
    public void tambahDetail(Karya karya) {
        detail.add(new DetailPenjualan(karya, karya.getHarga()));
    }

    /** Menambah karya dengan harga yang sudah tercatat, dipakai saat memuat dari basis data. */
    public void tambahDetail(Karya karya, long hargaSaatJual) {
        detail.add(new DetailPenjualan(karya, hargaSaatJual));
    }

    public List<DetailPenjualan> getDetail() {
        return Collections.unmodifiableList(detail);
    }

    public int jumlahKarya() { return detail.size(); }

    public long subtotal() {
        long jumlah = 0;
        for (DetailPenjualan d : detail) {
            jumlah += d.getHargaSaatJual();
        }
        return jumlah;
    }

    /**
     * Total yang dibayar pembeli: jumlah harga karya, ditambah ongkos kirim, dikurangi diskon.
     *
     * Diskon tidak pernah membuat total menjadi negatif; bila diskon melebihi tagihan,
     * total dibulatkan menjadi nol.
     */
    // Dibantu AI (Claude): JavaDoc menegaskan aturan total tidak boleh negatif.
    public long total() {
        return Math.max(0, subtotal() + ongkir - diskon);
    }

    public String getNomor() { return nomor; }
    public LocalDate getTanggal() { return tanggal; }
    public Pembeli getPembeli() { return pembeli; }
    public String getNamaAturan() { return namaAturan; }
    public long getOngkir() { return ongkir; }
    public long getDiskon() { return diskon; }
}
