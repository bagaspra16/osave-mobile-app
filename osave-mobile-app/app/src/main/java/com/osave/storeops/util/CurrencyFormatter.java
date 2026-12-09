package com.osave.storeops.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class CurrencyFormatter {
    private static final DecimalFormat FORMATTER;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        FORMATTER = new DecimalFormat("#,###", symbols);
    }

    public static String formatRp(long amount) {
        return "Rp" + FORMATTER.format(amount);
    }
}
