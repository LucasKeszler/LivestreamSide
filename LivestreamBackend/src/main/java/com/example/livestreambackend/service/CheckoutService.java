package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CheckoutSummary;
import com.example.livestreambackend.exception.NotFoundException;

/**
 * Henter det, "Bekræft køb"-siden skal vise.
 * Selve købet foretages af PurchaseService.
 */
public interface CheckoutService {

    /**
     * @throws NotFoundException hvis videoen ikke findes
     */
    CheckoutSummary getVideoSummary(Long videoId);

    /**
     * @throws NotFoundException hvis eventet ikke findes
     */
    CheckoutSummary getYearPassSummary(Long eventId);
}
