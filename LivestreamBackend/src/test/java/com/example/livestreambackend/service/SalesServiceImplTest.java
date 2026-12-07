package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.EventSales;
import com.example.livestreambackend.dto.SalesOverview;
import com.example.livestreambackend.model.*;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.PurchaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * The sales overview (user story #19). The repositories are mocks, so no database is needed.
 */
class SalesServiceImplTest {

    private final PurchaseRepository purchaseRepository = mock(PurchaseRepository.class);
    private final EventRepository eventRepository = mock(EventRepository.class);
    private final SalesService salesService = new SalesServiceImpl(purchaseRepository, eventRepository);

    private final Account customer = new Account("kunde@example.com", "Kunde", "hash", Role.USER);
    private Event event2026;
    private Event event2025;
    private Video klima2026;
    private Video skole2025;

    @BeforeEach
    void setUp() {
        event2026 = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);
        event2025 = new Event("Folkemødet 2025", new BigDecimal("249.00"), "Allinge", 2025);
        klima2026 = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event2026, "ref-1");
        skole2025 = new Video("Skole", null, 30, new BigDecimal("39.00"), null, event2025, "ref-2");
        when(eventRepository.findAllByOrderByYearDesc()).thenReturn(List.of(event2026, event2025));
    }

    private static Purchase paid(Purchase purchase) {
        purchase.attachPaymentReference("ref-" + System.identityHashCode(purchase));
        purchase.markAsPaid();
        return purchase;
    }

    @Test
    void countsAndSumsPerEvent_splitIntoSingleVideosAndYearPasses() {
        when(purchaseRepository.findByStatus(PurchaseStatus.PAID)).thenReturn(List.of(
                paid(Purchase.ofVideo(customer, klima2026)),
                paid(Purchase.ofVideo(customer, klima2026)),
                paid(Purchase.ofYearPass(customer, event2026)),
                paid(Purchase.ofVideo(customer, skole2025))));

        SalesOverview overview = salesService.getSalesOverview();

        EventSales sales2026 = overview.getEvents().get(0);
        assertThat(sales2026.getEventTitle()).isEqualTo("Folkemødet 2026");
        assertThat(sales2026.getSingleVideoCount()).isEqualTo(2);
        assertThat(sales2026.getSingleVideoRevenue()).isEqualByComparingTo("98.00");
        assertThat(sales2026.getYearPassCount()).isEqualTo(1);
        assertThat(sales2026.getYearPassRevenue()).isEqualByComparingTo("299.00");
        assertThat(sales2026.getTotalCount()).isEqualTo(3);
        assertThat(sales2026.getTotalRevenue()).isEqualByComparingTo("397.00");

        EventSales sales2025 = overview.getEvents().get(1);
        assertThat(sales2025.getSingleVideoCount()).isEqualTo(1);
        assertThat(sales2025.getYearPassCount()).isZero();
        assertThat(sales2025.getYearPassRevenue()).isEqualByComparingTo("0");

        assertThat(overview.getTotalCount()).isEqualTo(4);
        assertThat(overview.getTotalRevenue()).isEqualByComparingTo("436.00");
    }

    @Test
    void onlyPaidPurchasesAreAskedFor() {
        when(purchaseRepository.findByStatus(PurchaseStatus.PAID)).thenReturn(List.of());

        salesService.getSalesOverview();

        // Pending, cancelled, expired and refunded purchases are not revenue
        verify(purchaseRepository).findByStatus(PurchaseStatus.PAID);
        verifyNoMoreInteractions(purchaseRepository);
    }

    @Test
    void eventsWithoutSales_areShownWithZeros_newestYearFirst() {
        when(purchaseRepository.findByStatus(PurchaseStatus.PAID)).thenReturn(List.of());

        SalesOverview overview = salesService.getSalesOverview();

        assertThat(overview.getEvents()).extracting(EventSales::getYear).containsExactly(2026, 2025);
        assertThat(overview.getTotalCount()).isZero();
        assertThat(overview.getTotalRevenue()).isEqualByComparingTo("0");
    }

    @Test
    void usesTheAmountPaid_notTheCurrentPrice() {
        Purchase purchase = paid(Purchase.ofVideo(customer, klima2026));
        // The admin raises the price after the purchase (user story #18)
        klima2026.editDetails("Klimadebat", null, 45, new BigDecimal("99.00"), null);
        when(purchaseRepository.findByStatus(PurchaseStatus.PAID)).thenReturn(List.of(purchase));

        assertThat(salesService.getSalesOverview().getTotalRevenue()).isEqualByComparingTo("49.00");
    }
}
