package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Alt det, "Mine køb"-siden viser: aktive årspas øverst og alle køb i en tabel.
 * Siden får denne klasse i stedet for Purchase-entiteterne, så den aldrig rører JPA direkte.
 */
public class PurchaseOverview {

    private final List<ActiveYearPass> activeYearPasses;
    private final List<PurchaseRow> purchases;

    public PurchaseOverview(List<ActiveYearPass> activeYearPasses, List<PurchaseRow> purchases) {
        this.activeYearPasses = List.copyOf(activeYearPasses);
        this.purchases = List.copyOf(purchases);
    }

    public List<ActiveYearPass> getActiveYearPasses() {
        return activeYearPasses;
    }

    public List<PurchaseRow> getPurchases() {
        return purchases;
    }

    /** Samlet beløb for alle køb. */
    public BigDecimal getTotalAmount() {
        return purchases.stream()
                .map(PurchaseRow::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
