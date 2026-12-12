package model;

/** Karya dua dimensi di atas kanvas yang dibingkai, dikirim dalam paket datar. */
public class Lukisan extends Karya implements DapatDikirim {

    private static final double BERAT_BINGKAI_KG = 1.0;
    private static final double LUAS_PER_KG_CM2 = 5000.0;   // tiap 5000 cm2 kanvas menambah 1 kg
    private static final long TARIF_PER_KG = 12000;

    private final int panjangCm;
    private final int lebarCm;

    public Lukisan(String kode, String judul, String idSeniman, int tahun, long harga,
                   String deskripsi, String berkasGambar, int panjangCm, int lebarCm) {
        super(kode, judul, idSeniman, tahun, harga, deskripsi, berkasGambar);
        this.panjangCm = panjangCm;
        this.lebarCm = lebarCm;
    }

    public int getPanjangCm() { return panjangCm; }
    public int getLebarCm() { return lebarCm; }

    @Override
    public double beratPaketKg() {
        return BERAT_BINGKAI_KG + (panjangCm * lebarCm) / LUAS_PER_KG_CM2;
    }

    /**
     * Biaya kirim lukisan dihitung dari berat paket (bingkai ditambah luas kanvas),
     * dikalikan tarif per kilogram dan dibulatkan ke rupiah terdekat.
     */
    // Dibantu AI (Claude): JavaDoc menjelaskan rumus yang tidak terlihat dari nama method.
    @Override
    public long biayaPengiriman() {
        return Math.round(beratPaketKg() * TARIF_PER_KG);
    }

    @Override
    public String jenis() { return "Lukisan"; }

    @Override
    public String ukuranTeks() { return panjangCm + " x " + lebarCm + " cm"; }

    @Override
    public String[] atributKhusus() {
        return new String[]{String.valueOf(panjangCm), String.valueOf(lebarCm)};
    }
}
