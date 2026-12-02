package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.ActiveYearPass;
import com.example.livestreambackend.dto.PurchaseOverview;
import com.example.livestreambackend.dto.PurchaseRow;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.model.PurchaseType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Bygger "Mine køb"-oversigten ovenpå PurchaseService.
 * Afhænger kun af PurchaseService-interfacet, så købslogikken kan ændres
 * uden at denne side skal røres, og omvendt.
 *
 * Bemærk: Der er endnu ingen betalingsstatus (PENDING/PAID) på Purchase,
 * så alle registrerede køb regnes som betalte. Når Stripe kommer på,
 * skal der kun filtreres på betalte køb her.
 */
@Service
public class MyPurchasesServiceImpl implements MyPurchasesService {

    private final PurchaseService purchaseService;

    public MyPurchasesServiceImpl(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseOverview getOverview(String email) {
        List<Purchase> purchases = purchaseService.getPurchases(email);

        List<ActiveYearPass> yearPasses = purchases.stream()
                .filter(purchase -> purchase.getType() == PurchaseType.YEAR_PASS)
                .map(this::toActiveYearPass)
                .sorted(Comparator.comparingInt(ActiveYearPass::getYear).reversed())
                .toList();

        List<PurchaseRow> rows = purchases.stream()
                .sorted(Comparator.comparing(Purchase::getPurchasedAt).reversed())
                .map(this::toRow)
                .toList();

        return new PurchaseOverview(yearPasses, rows);
    }

    private ActiveYearPass toActiveYearPass(Purchase purchase) {
        Event event = purchase.getEvent();
        return new ActiveYearPass(event.getYear(), event.getTitle(), event.getLocation(),
                purchase.getPricePaid(), purchase.getPurchasedAt());
    }

    private PurchaseRow toRow(Purchase purchase) {
        if (purchase.getType() == PurchaseType.YEAR_PASS) {
            return new PurchaseRow(purchase.getPurchasedAt(), "Årspas",
                    purchase.getEvent().getTitle(), purchase.getPricePaid());
        }
        return new PurchaseRow(purchase.getPurchasedAt(), "Video",
                purchase.getVideo().getTitle(), purchase.getPricePaid());
    }
}
