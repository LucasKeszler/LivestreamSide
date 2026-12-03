package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Én linje i tabellen over alle køb på "Mine køb". */
public class PurchaseRow {

    private final LocalDateTime purchasedAt;
    private final String typeLabel;
    private final String description;
    private final BigDecimal amount;

    public PurchaseRow(LocalDateTime purchasedAt, String typeLabel, String description, BigDecimal amount) {
        this.purchasedAt = purchasedAt;
        this.typeLabel = typeLabel;
        this.description = description;
        this.amount = amount;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }

    /** "Video" eller "Årspas". */
    public String getTypeLabel() {
        return typeLabel;
    }

    /** Videoens titel eller eventets titel. */
    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
