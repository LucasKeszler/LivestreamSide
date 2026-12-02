package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.PurchaseOverview;
import com.example.livestreambackend.exception.NotFoundException;

/**
 * Kontrakten for "Mine køb"-siden (user story #14).
 */
public interface MyPurchasesService {

    /**
     * Oversigten for den indloggede kunde: aktive årspas (nyeste år først)
     * og alle køb (nyeste først).
     *
     * @param email den indloggede brugers e-mail (Spring Securitys brugernavn)
     * @throws NotFoundException hvis kontoen ikke findes
     */
    PurchaseOverview getOverview(String email);
}
