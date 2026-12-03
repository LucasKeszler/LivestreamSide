package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Et årspas, kunden har købt, vist på "Mine køb".
 * Et årspas gælder altid kun for det ene event/år, det er købt til.
 */
public class ActiveYearPass {

    private final int year;
    private final String eventTitle;
    private final String location;
    private final BigDecimal pricePaid;
    private final LocalDateTime purchasedAt;

    public ActiveYearPass(int year, String eventTitle, String location, BigDecimal pricePaid, LocalDateTime purchasedAt) {
        this.year = year;
        this.eventTitle = eventTitle;
        this.location = location;
        this.pricePaid = pricePaid;
        this.purchasedAt = purchasedAt;
    }

    public int getYear() {
        return year;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getLocation() {
        return location;
    }

    public BigDecimal getPricePaid() {
        return pricePaid;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }
}
