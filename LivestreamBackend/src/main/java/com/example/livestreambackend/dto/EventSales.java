package com.example.livestreambackend.dto;

import java.math.BigDecimal;

/**
 * One row in the admin sales overview (user story #19): the paid purchases of one event,
 * split into single videos and year passes.
 */
public class EventSales {

    private final int year;
    private final String eventTitle;
    private final long singleVideoCount;
    private final BigDecimal singleVideoRevenue;
    private final long yearPassCount;
    private final BigDecimal yearPassRevenue;

    public EventSales(int year, String eventTitle, long singleVideoCount, BigDecimal singleVideoRevenue,
                      long yearPassCount, BigDecimal yearPassRevenue) {
        this.year = year;
        this.eventTitle = eventTitle;
        this.singleVideoCount = singleVideoCount;
        this.singleVideoRevenue = singleVideoRevenue;
        this.yearPassCount = yearPassCount;
        this.yearPassRevenue = yearPassRevenue;
    }

    public int getYear() {
        return year;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public long getSingleVideoCount() {
        return singleVideoCount;
    }

    public BigDecimal getSingleVideoRevenue() {
        return singleVideoRevenue;
    }

    public long getYearPassCount() {
        return yearPassCount;
    }

    public BigDecimal getYearPassRevenue() {
        return yearPassRevenue;
    }

    public long getTotalCount() {
        return singleVideoCount + yearPassCount;
    }

    /**
     * Single videos + year passes, incl. VAT.
     */
    public BigDecimal getTotalRevenue() {
        return singleVideoRevenue.add(yearPassRevenue);
    }
}
