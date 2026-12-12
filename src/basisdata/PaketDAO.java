package basisdata;

/** Kumpulan keempat DAO yang bekerja pada sumber data yang sama. */
public record PaketDAO(KaryaDAO karya, SenimanDAO seniman,
                       PembeliDAO pembeli, PenjualanDAO penjualan) {
}
