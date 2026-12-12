package aturan;

/** Potongan 10 persen bagi pembeli yang membawa pulang tiga karya atau lebih sekaligus. */
public class DiskonPaketKoleksi implements AturanDiskon {

    public static final int MINIMAL_KARYA = 3;
    public static final int PERSEN = 10;

    /**
     * Potongan hanya berlaku mulai karya ketiga: dua karya belum mendapat potongan,
     * tiga karya mendapat sepuluh persen dari jumlah harga karya (ongkos kirim tidak dipotong).
     */
    // Dibantu AI (Claude): JavaDoc menegaskan nilai batas tiga karya.
    @Override
    public long hitung(long subtotal, int jumlahKarya) {
        if (jumlahKarya < MINIMAL_KARYA) {
            return 0;
        }
        return subtotal * PERSEN / 100;
    }

    @Override
    public String nama() { return "Paket koleksi (3 karya atau lebih, 10%)"; }

    /** Dipakai combo box agar yang tampil adalah nama aturan, bukan nama kelas. */
    @Override
    public String toString() {
        return nama();
    }
}
