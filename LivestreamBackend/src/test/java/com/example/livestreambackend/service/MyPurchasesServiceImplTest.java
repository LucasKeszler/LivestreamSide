package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.ActiveYearPass;
import com.example.livestreambackend.dto.PurchaseOverview;
import com.example.livestreambackend.dto.PurchaseRow;
import com.example.livestreambackend.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MyPurchasesServiceImplTest {

    private final PurchaseService purchaseService = mock(PurchaseService.class);
    private final MyPurchasesService service = new MyPurchasesServiceImpl(purchaseService);

    private final Account account = new Account("mads@example.com", "Mads", "hash", Role.USER);
    private final Event event2025 = new Event("Folkemødet 2025", new BigDecimal("249.00"), "Allinge", 2025);
    private final Event event2026 = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);

    private Purchase at(Purchase purchase, LocalDateTime time) {
        ReflectionTestUtils.setField(purchase, "purchasedAt", time);
        return purchase;
    }

    @Test
    void overview_splitsYearPassesAndListsAllPurchasesNewestFirst() {
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event2025, "ref-1");

        Purchase videoPurchase = at(Purchase.ofVideo(account, video), LocalDateTime.of(2026, 1, 10, 12, 0));
        Purchase pass2025 = at(Purchase.ofYearPass(account, event2025), LocalDateTime.of(2026, 3, 1, 9, 0));
        Purchase pass2026 = at(Purchase.ofYearPass(account, event2026), LocalDateTime.of(2026, 2, 1, 9, 0));

        when(purchaseService.getPurchases("mads@example.com"))
                .thenReturn(List.of(videoPurchase, pass2025, pass2026));

        PurchaseOverview overview = service.getOverview("mads@example.com");

        // Kun årspas, nyeste år først
        assertThat(overview.getActiveYearPasses()).extracting(ActiveYearPass::getYear).containsExactly(2026, 2025);

        // Alle køb, nyeste først, med type, beskrivelse og beløb
        assertThat(overview.getPurchases()).extracting(PurchaseRow::getDescription)
                .containsExactly("Folkemødet 2025", "Folkemødet 2026", "Klimadebat");
        assertThat(overview.getPurchases()).extracting(PurchaseRow::getTypeLabel)
                .containsExactly("Årspas", "Årspas", "Video");
        assertThat(overview.getPurchases().get(2).getAmount()).isEqualByComparingTo("49.00");
        assertThat(overview.getTotalAmount()).isEqualByComparingTo("597.00");
    }

    @Test
    void overview_isEmptyWhenNothingBought() {
        when(purchaseService.getPurchases("mads@example.com")).thenReturn(List.of());

        PurchaseOverview overview = service.getOverview("mads@example.com");

        assertThat(overview.getActiveYearPasses()).isEmpty();
        assertThat(overview.getPurchases()).isEmpty();
        assertThat(overview.getTotalAmount()).isEqualByComparingTo("0");
    }
}
