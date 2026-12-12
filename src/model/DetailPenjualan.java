package model;

/**
 * Satu baris pada penjualan. Harga disalin saat penjualan terjadi, karena harga karya
 * bisa berubah kemudian sedangkan nota lama tidak boleh ikut berubah.
 */
public class DetailPenjualan {

    private final Karya karya;
    private final long hargaSaatJual;

    DetailPenjualan(Karya karya, long hargaSaatJual) {
        this.karya = karya;
        this.hargaSaatJual = hargaSaatJual;
    }

    public Karya getKarya() { return karya; }
    public long getHargaSaatJual() { return hargaSaatJual; }
}
