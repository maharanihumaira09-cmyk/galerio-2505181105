package model;

/** Karya berupa berkas digital. Dikirim lewat surel, sehingga tanpa biaya pengiriman. */
public class KaryaDigital extends Karya {

    private final double ukuranMB;
    private final String format;

    public KaryaDigital(String kode, String judul, String idSeniman, int tahun, long harga,
                        String deskripsi, String berkasGambar, double ukuranMB, String format) {
        super(kode, judul, idSeniman, tahun, harga, deskripsi, berkasGambar);
        this.ukuranMB = ukuranMB;
        this.format = format;
    }

    public double getUkuranMB() { return ukuranMB; }
    public String getFormat() { return format; }

    @Override
    public long biayaPengiriman() { return 0; }

    @Override
    public String jenis() { return "Karya Digital"; }

    @Override
    public String ukuranTeks() { return String.format("%.1f MB, %s", ukuranMB, format); }

    @Override
    public String[] atributKhusus() {
        return new String[]{String.valueOf(ukuranMB), format};
    }
}
