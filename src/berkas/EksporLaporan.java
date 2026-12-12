package berkas;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import model.DetailPenjualan;
import model.Penjualan;
import util.FormatUang;

/** Menulis laporan penjualan ke berkas CSV yang dapat dibuka di Excel. */
// Dibantu AI (Claude): ekspor CSV dengan try-with-resources dan penanganan IOException (syarat teknis 8).
public final class EksporLaporan {

    private EksporLaporan() {
    }

    /** Satu baris per karya yang terjual. Nilai diapit tanda kutip agar koma tidak merusak kolom. */
    public static void tulisCsv(List<Penjualan> daftar, File tujuan) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(tujuan.toPath(), StandardCharsets.UTF_8)) {
            w.write('﻿');
            w.write("Nomor,Tanggal,Pembeli,Kode Karya,Judul,Harga,Aturan Diskon,Ongkir Nota,Diskon Nota,Total Nota");
            w.newLine();
            for (Penjualan p : daftar) {
                for (DetailPenjualan d : p.getDetail()) {
                    w.write(String.join(",",
                            kutip(p.getNomor()), kutip(p.getTanggal().toString()),
                            kutip(p.getPembeli().getNama()), kutip(d.getKarya().getKode()),
                            kutip(d.getKarya().getJudul()), String.valueOf(d.getHargaSaatJual()),
                            kutip(p.getNamaAturan()), String.valueOf(p.getOngkir()),
                            String.valueOf(p.getDiskon()), String.valueOf(p.total())));
                    w.newLine();
                }
            }
        }
    }

    static String kutip(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    /** Teks nota untuk dicetak atau disimpan. */
    public static void tulisNota(String isi, File tujuan) throws IOException {
        Files.writeString(tujuan.toPath(), isi, StandardCharsets.UTF_8);
    }

    /** Susunan teks nota berukuran tetap (huruf monospasi) untuk tampilan dan berkas. */
    public static String teksNota(Penjualan p) {
        StringBuilder sb = new StringBuilder();
        String garis = "=".repeat(46);
        sb.append(garis).append('\n');
        sb.append("              G A L E R I O\n");
        sb.append("     Galeri dan Penjualan Karya Seni\n");
        sb.append(garis).append('\n');
        sb.append(String.format("Nota    : %s%n", p.getNomor()));
        sb.append(String.format("Tanggal : %s%n", p.getTanggal()));
        sb.append(String.format("Pembeli : %s%n", p.getPembeli().getNama()));
        sb.append("-".repeat(46)).append('\n');
        for (DetailPenjualan d : p.getDetail()) {
            String judul = d.getKarya().getJudul();
            if (judul.length() > 26) {
                judul = judul.substring(0, 25) + "…";
            }
            sb.append(String.format("%-27s%19s%n", judul, FormatUang.rupiah(d.getHargaSaatJual())));
            sb.append(String.format("  %s, %s%n", d.getKarya().getKode(), d.getKarya().jenis()));
        }
        sb.append("-".repeat(46)).append('\n');
        sb.append(String.format("%-27s%19s%n", "Subtotal", FormatUang.rupiah(p.subtotal())));
        sb.append(String.format("%-27s%19s%n", "Ongkos kirim", FormatUang.rupiah(p.getOngkir())));
        sb.append(String.format("%-27s%19s%n", "Diskon", "-" + FormatUang.rupiah(p.getDiskon())));
        sb.append(String.format("  %s%n", p.getNamaAturan()));
        sb.append(garis).append('\n');
        sb.append(String.format("%-27s%19s%n", "TOTAL BAYAR", FormatUang.rupiah(p.total())));
        sb.append(garis).append('\n');
        sb.append("   Terima kasih telah mengoleksi karya seni.\n");
        return sb.toString();
    }
}
