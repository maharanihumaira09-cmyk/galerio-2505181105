package aturan;

/** Harga normal tanpa potongan. */
public class TanpaDiskon implements AturanDiskon {

    @Override
    public long hitung(long subtotal, int jumlahKarya) { return 0; }

    @Override
    public String nama() { return "Tanpa diskon"; }

    /** Dipakai combo box agar yang tampil adalah nama aturan, bukan nama kelas. */
    @Override
    public String toString() {
        return nama();
    }
}
