package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * The whole admin sales overview (user story #19): one row per event plus totals.
 */
public class SalesOverview {

    private final List<EventSales> events;

    public SalesOverview(List<EventSales> events) {
        this.events = List.copyOf(events);
    }

    /**
     * One row per event, newest year first. Events without sales are included with zeros.
     */
    public List<EventSales> getEvents() {
        return events;
    }

    public long getSingleVideoCount() {
        return events.stream().mapToLong(EventSales::getSingleVideoCount).sum();
    }

    public BigDecimal getSingleVideoRevenue() {
        return events.stream().map(EventSales::getSingleVideoRevenue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getYearPassCount() {
        return events.stream().mapToLong(EventSales::getYearPassCount).sum();
    }

    public BigDecimal getYearPassRevenue() {
        return events.stream().map(EventSales::getYearPassRevenue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getTotalCount() {
        return getSingleVideoCount() + getYearPassCount();
    }

    public BigDecimal getTotalRevenue() {
        return getSingleVideoRevenue().add(getYearPassRevenue());
    }
}
