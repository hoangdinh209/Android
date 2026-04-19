package com.example.quanlythuchi.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CurrencyUtil {
    private static final DecimalFormat formatter;
    static {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(new Locale("vi", "VN"));
        sym.setGroupingSeparator('.');
        sym.setDecimalSeparator(',');
        formatter = new DecimalFormat("#,###", sym);
    }

    public static String format(double amount) {
        return formatter.format(amount) + " đ";
    }
}
