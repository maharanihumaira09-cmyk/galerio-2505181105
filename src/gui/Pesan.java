package gui;

import java.awt.Component;
import javax.swing.JOptionPane;
import eksepsi.DataTidakValidException;
import eksepsi.GalerioException;
import eksepsi.KaryaSudahTerjualException;
import eksepsi.KesalahanBasisDataException;

/** Kotak pesan seragam. Judul dan ikon menyesuaikan jenis kesalahan agar pengguna tahu langkah berikutnya. */
public final class Pesan {

    private Pesan() {
    }

    public static void galat(Component induk, GalerioException e) {
        String judul;
        int ikon = JOptionPane.WARNING_MESSAGE;
        if (e instanceof DataTidakValidException) {
            judul = "Data belum sesuai";
        } else if (e instanceof KaryaSudahTerjualException) {
            judul = "Karya sudah terjual";
        } else if (e instanceof KesalahanBasisDataException) {
            judul = "Masalah basis data";
            ikon = JOptionPane.ERROR_MESSAGE;
        } else {
            judul = "Tidak dapat diproses";
        }
        JOptionPane.showMessageDialog(induk, e.getMessage(), judul, ikon);
    }

    public static void info(Component induk, String isi) {
        JOptionPane.showMessageDialog(induk, isi, "Galerio", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String isi) {
        return JOptionPane.showConfirmDialog(induk, isi, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
