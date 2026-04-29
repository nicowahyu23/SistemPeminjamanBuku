package com.nicowahyu.perpustakaan.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Helper untuk memformat angka menjadi string Rupiah, mis. "Rp. 1.350".
 */
public final class RupiahFormatter {
    private static final DecimalFormat FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("in", "ID"));
        symbols.setGroupingSeparator('.');
        FORMAT = new DecimalFormat("#,##0", symbols);
    }

    private RupiahFormatter() {
    }

    public static String format(long amount) {
        return "Rp. " + FORMAT.format(amount);
    }
}
