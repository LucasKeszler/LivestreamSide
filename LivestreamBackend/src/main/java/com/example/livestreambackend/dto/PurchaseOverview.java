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
    private final List<LibraryVideo> videos;

    /**
     * Without videos – for pages and tests that only need the year passes and the purchase list.
     */
    public PurchaseOverview(List<ActiveYearPass> activeYearPasses, List<PurchaseRow> purchases) {
        this(activeYearPasses, purchases, List.of());
    }

    public PurchaseOverview(List<ActiveYearPass> activeYearPasses, List<PurchaseRow> purchases,
                            List<LibraryVideo> videos) {
        this.activeYearPasses = List.copyOf(activeYearPasses);
        this.purchases = List.copyOf(purchases);
        this.videos = List.copyOf(videos);
    }

    public List<ActiveYearPass> getActiveYearPasses() {
        return activeYearPasses;
    }

    public List<PurchaseRow> getPurchases() {
        return purchases;
    }

    /**
     * Every video the customer can watch: bought on its own or included in a year pass. Each video once.
     */
    public List<LibraryVideo> getVideos() {
        return videos;
    }

    public boolean isEmpty() {
        return purchases.isEmpty();
    }

    /**
     * Samlet beløb for alle køb.
     */
    public BigDecimal getTotalAmount() {
        return purchases.stream()
                .map(PurchaseRow::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
