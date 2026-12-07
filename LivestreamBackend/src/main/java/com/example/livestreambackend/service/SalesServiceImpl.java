package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.EventSales;
import com.example.livestreambackend.dto.SalesOverview;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.model.PurchaseStatus;
import com.example.livestreambackend.model.PurchaseType;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;

@Service
public class SalesServiceImpl implements SalesService {

    private final PurchaseRepository purchaseRepository;
    private final EventRepository eventRepository;

    public SalesServiceImpl(PurchaseRepository purchaseRepository, EventRepository eventRepository) {
        this.purchaseRepository = purchaseRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public SalesOverview getSalesOverview() {
        // Two queries in total: all paid purchases (with video and event) and all events.
        // Within one transaction each event is one object, so it can be used as the map key.
        Map<Event, List<Purchase>> purchasesByEvent = purchaseRepository.findByStatus(PurchaseStatus.PAID).stream()
                .collect(groupingBy(this::eventOf));

        List<EventSales> rows = eventRepository.findAllByOrderByYearDesc().stream()
                .map(event -> toEventSales(event, purchasesByEvent.getOrDefault(event, List.of())))
                .toList();

        return new SalesOverview(rows);
    }

    /**
     * A year pass belongs to its event, a single video to the video's event.
     */
    private Event eventOf(Purchase purchase) {
        return purchase.getType() == PurchaseType.YEAR_PASS ? purchase.getEvent() : purchase.getVideo().getEvent();
    }

    private EventSales toEventSales(Event event, List<Purchase> purchases) {
        List<Purchase> singleVideos = ofType(purchases, PurchaseType.SINGLE_VIDEO);
        List<Purchase> yearPasses = ofType(purchases, PurchaseType.YEAR_PASS);
        return new EventSales(event.getYear(), event.getTitle(),
                singleVideos.size(), sum(singleVideos),
                yearPasses.size(), sum(yearPasses));
    }

    private List<Purchase> ofType(List<Purchase> purchases, PurchaseType type) {
        return purchases.stream().filter(purchase -> purchase.getType() == type).toList();
    }

    /**
     * The amount actually paid (copied at purchase time), not the current price.
     */
    private BigDecimal sum(List<Purchase> purchases) {
        return purchases.stream().map(Purchase::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
