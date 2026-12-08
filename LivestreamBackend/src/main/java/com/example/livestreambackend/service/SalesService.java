package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.SalesOverview;

/**
 * The admin sales overview (user story #19).
 * Controllers depend only on this interface.
 */
public interface SalesService {

    /**
     * Number of purchases and revenue per event, split into single videos and year passes.
     * Only PAID purchases count: pending, cancelled and expired ones were never paid,
     * and refunded ones are no longer revenue.
     */
    SalesOverview getSalesOverview();
}
