package basisdata;

/**
 * Pabrik DAO (pattern Factory): menentukan sumber data yang dipakai aplikasi.
 *
 * Alasan dipilih: controller tidak boleh tahu apakah datanya dari MySQL atau memori,
 * sehingga pembuatan DAO dipusatkan di sini. Dua kemungkinan nyata: laboratorium belum
 * menyalakan MySQL saat demo (pakai memori), dan pengujian otomatis butuh data tanpa basis data.
 */
// Dibantu AI (Claude): Factory untuk memilih DAO MySQL atau memori (syarat teknis 3 dan 5).
public final class DAOFactory {

    private DAOFactory() {
    }

    public static PaketDAO mysql() {
        return new PaketDAO(new KaryaDAOMySQL(), new SenimanDAOMySQL(),
                new PembeliDAOMySQL(), new PenjualanDAOMySQL());
    }

    public static PaketDAO memori(DataMemori data) {
        return new PaketDAO(new KaryaDAOMemori(data), new SenimanDAOMemori(data),
                new PembeliDAOMemori(data), new PenjualanDAOMemori(data));
    }

    /** DAO memori kosong. */
    public static PaketDAO memori() {
        return memori(new DataMemori());
    }
}
