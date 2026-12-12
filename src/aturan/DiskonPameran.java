package aturan;

/** Potongan tetap lima persen selama masa pameran, berapa pun jumlah karyanya. */
public class DiskonPameran implements AturanDiskon {

    public static final int PERSEN = 5;

    @Override
    public long hitung(long subtotal, int jumlahKarya) {
        return subtotal * PERSEN / 100;
    }

    @Override
    public String nama() { return "Diskon pameran (5%)"; }

    /** Dipakai combo box agar yang tampil adalah nama aturan, bukan nama kelas. */
    @Override
    public String toString() {
        return nama();
    }
}
