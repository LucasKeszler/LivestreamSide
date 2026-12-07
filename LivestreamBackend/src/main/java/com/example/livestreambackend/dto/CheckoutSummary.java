package com.example.livestreambackend.dto;

import java.math.BigDecimal;

/**
 * Ordreoversigten på "Bekræft køb"-siden: hvad kunden køber, og hvad det koster.
 */
public class CheckoutSummary {

    private final String typeLabel;
    private final String title;
    private final String details;
    private final BigDecimal price;

    public CheckoutSummary(String typeLabel, String title, String details, BigDecimal price) {
        this.typeLabel = typeLabel;
        this.title = title;
        this.details = details;
        this.price = price;
    }

    /**
     * "Video" eller "Årspas".
     */
    public String getTypeLabel() {
        return typeLabel;
    }

    public String getTitle() {
        return title;
    }

    /**
     * Fx "Folkemødet 2026" for en video eller "Adgang til alle videoer fra 2026" for et årspas.
     */
    public String getDetails() {
        return details;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
