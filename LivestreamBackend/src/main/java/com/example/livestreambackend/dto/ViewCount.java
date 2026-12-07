package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The number of views written short, like on YouTube: "Ingen visninger", "1 visning", "845 visninger", "1,2 t. visninger", "3,4 mio. visninger".
 */
public final class ViewCount {

    private ViewCount() {
    }

    public static String label(long views) {
        if (views == 0) {
            return "Ingen visninger";
        }
        if (views == 1) {
            return "1 visning";
        }
        if (views < 1_000) {
            return views + " visninger";
        }
        if (views < 1_000_000) {
            return shorten(views, 1_000) + " t. visninger";
        }
        return shorten(views, 1_000_000) + " mio. visninger";
    }

    /**
     * One decimal below 10 (e.g. "1,2"), otherwise whole numbers (e.g. "45"), rounded down like YouTube.
     */
    private static String shorten(long views, long unit) {
        int decimals = views < 10 * unit ? 1 : 0;
        BigDecimal value = BigDecimal.valueOf(views)
                .divide(BigDecimal.valueOf(unit), decimals, RoundingMode.DOWN)
                .stripTrailingZeros();
        return value.toPlainString().replace('.', ',');
    }
}
