package basisdata;

import java.util.ArrayList;
import java.util.List;
import model.Karya;
import model.Pembeli;
import model.Penjualan;
import model.Seniman;

/** Wadah data bersama untuk seluruh DAO versi memori (dipakai pengujian dan mode tanpa MySQL). */
public class DataMemori {
    final List<Seniman> seniman = new ArrayList<>();
    final List<Karya> karya = new ArrayList<>();
    final List<Pembeli> pembeli = new ArrayList<>();
    final List<Penjualan> penjualan = new ArrayList<>();
}
