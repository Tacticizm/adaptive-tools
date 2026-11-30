package com.tacticizm.adaptivetools;

import java.util.Locale;

/** Short energy readouts: 1.2K, 10M, 1.5G. */
public final class EnergyText {
    private EnergyText() {}

    public static String fe(long amount) {
        return compact(amount) + " FE";
    }

    public static String perTick(long amount) {
        return compact(amount) + " FE/t";
    }

    public static String compact(long amount) {
        long sign = amount < 0 ? -1 : 1;
        long value = Math.abs(amount);
        String text;
        if (value >= 1_000_000_000L) {
            text = trim(value / 1_000_000_000.0) + "G";
        } else if (value >= 1_000_000L) {
            text = trim(value / 1_000_000.0) + "M";
        } else if (value >= 1_000L) {
            text = trim(value / 1_000.0) + "K";
        } else {
            text = Long.toString(value);
        }
        return sign < 0 ? "-" + text : text;
    }

    private static String trim(double value) {
        if (value >= 100.0 || Math.abs(value - Math.rint(value)) < 0.05) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
