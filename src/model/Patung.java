package model;

/** Karya tiga dimensi yang berat dan rapuh, dikirim dalam peti kayu beserta asuransi. */
public class Patung extends Karya implements DapatDikirim {

    private static final double BERAT_PETI_KG = 2.0;
    private static final long TARIF_PER_KG = 18000;
    private static final long BIAYA_ASURANSI = 50000;

    private final double beratKg;
    private final int tinggiCm;

    public Patung(String kode, String judul, String idSeniman, int tahun, long harga,
                  String deskripsi, String berkasGambar, double beratKg, int tinggiCm) {
        super(kode, judul, idSeniman, tahun, harga, deskripsi, berkasGambar);
        this.beratKg = beratKg;
        this.tinggiCm = tinggiCm;
    }

    public double getBeratKg() { return beratKg; }
    public int getTinggiCm() { return tinggiCm; }

    @Override
    public double beratPaketKg() {
        return beratKg + BERAT_PETI_KG;
    }

    @Override
    public long biayaPengiriman() {
        return Math.round(beratPaketKg() * TARIF_PER_KG) + BIAYA_ASURANSI;
    }

    @Override
    public String jenis() { return "Patung"; }

    @Override
    public String ukuranTeks() { return String.format("tinggi %d cm, %.1f kg", tinggiCm, beratKg); }

    @Override
    public String[] atributKhusus() {
        return new String[]{String.valueOf(beratKg), String.valueOf(tinggiCm)};
    }
}
