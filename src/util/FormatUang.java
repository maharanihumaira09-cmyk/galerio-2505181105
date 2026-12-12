package util;

import java.text.NumberFormat;
import java.util.Locale;

/** Pemformat rupiah. Dipisah supaya tampilan, struk, dan laporan memakai format yang sama. */
public final class FormatUang {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private FormatUang() { }

    /** 4500000 menjadi "Rp 4.500.000". */
    public static String rupiah(long nilai) {
        return "Rp " + NumberFormat.getIntegerInstance(INDONESIA).format(nilai);
    }
}
