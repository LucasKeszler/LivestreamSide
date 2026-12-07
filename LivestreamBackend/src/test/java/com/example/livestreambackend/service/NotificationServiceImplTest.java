package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.NotificationRow;
import com.example.livestreambackend.model.*;
import com.example.livestreambackend.repository.NotificationRepository;
import com.example.livestreambackend.repository.PurchaseRepository;
import org.springframework.test.util.ReflectionTestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-12-07T12:00:00Z");
    private static final LocalDateTime LOCAL_NOW = LocalDateTime.of(2026, 12, 7, 12, 0);

    private NotificationRepository repository;
    private PurchaseRepository purchaseRepository;
    private NotificationService service;
    private Account account;

    @BeforeEach
    void setUp() {
        repository = mock(NotificationRepository.class);
        purchaseRepository = mock(PurchaseRepository.class);
        service = new NotificationServiceImpl(repository, purchaseRepository, Clock.fixed(NOW, ZoneOffset.UTC));
        account = new Account("mads@example.com", "Mads", "hash", Role.USER);
    }

    @Test
    void notify_savesAnUnreadNotification() {
        service.notify(account, "Din talerprofil er godkendt", "Admin har godkendt dig.", "/my-talks");

        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getAccount()).isSameAs(account);
        assertThat(saved.getValue().getLink()).isEqualTo("/my-talks");
        assertThat(saved.getValue().getCreatedAt()).isEqualTo(LOCAL_NOW);
        assertThat(saved.getValue().isRead()).isFalse();
    }

    @Test
    void openNotifications_showsWhichWereNew_andMarksAllAsRead() {
        Notification unread = new Notification(account, "Ny", "Besked", null, LOCAL_NOW.minusMinutes(5));
        Notification read = new Notification(account, "Gammel", "Besked", null, LOCAL_NOW.minusDays(2));
        read.markAsRead(LOCAL_NOW.minusDays(1));
        when(repository.findByAccountEmailOrderByCreatedAtDescIdDesc("mads@example.com")).thenReturn(List.of(unread, read));

        List<NotificationRow> rows = service.openNotifications(" Mads@Example.com ");

        assertThat(rows).extracting(NotificationRow::getTitle).containsExactly("Ny", "Gammel");
        assertThat(rows).extracting(NotificationRow::isUnread).containsExactly(true, false);
        assertThat(rows.getFirst().getTimeAgoLabel()).isEqualTo("for 5 minutter siden");
        assertThat(unread.isRead()).isTrue();
    }

    @Test
    void countUnread_isZeroForGuests() {
        assertThat(service.countUnread(null)).isZero();
        verifyNoInteractions(repository);

        when(repository.countByAccountEmailAndReadAtIsNull("mads@example.com")).thenReturn(3L);
        assertThat(service.countUnread("mads@example.com")).isEqualTo(3);
    }

    // ---------- "Tak for dit køb" ----------

    private final Event event = new Event("Folkemødet 2025", new BigDecimal("299.00"), "Allinge", 2025);

    private Notification savedNotification() {
        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(saved.capture());
        return saved.getValue();
    }

    private Purchase paid(Purchase purchase) {
        purchase.attachPaymentReference("fakePayment_1");
        purchase.markAsPaid();
        when(purchaseRepository.findById(7L)).thenReturn(java.util.Optional.of(purchase));
        return purchase;
    }

    @Test
    void paidVideo_givesANotification_linkingToThePlayer() {
        Video video = new Video("Klimadebat", "", 45, new BigDecimal("49.00"), null, event, "ref");
        ReflectionTestUtils.setField(video, "id", 3L);
        paid(Purchase.ofVideo(account, video));

        service.notifyPurchasePaid(7L);

        Notification n = savedNotification();
        assertThat(n.getAccount()).isSameAs(account);
        assertThat(n.getTitle()).isEqualTo("Tak for dit køb");
        assertThat(n.getMessage()).contains("\"Klimadebat\"").contains("49,00 kr. inkl. moms");
        assertThat(n.getLink()).isEqualTo("/videos/3/watch");
    }

    @Test
    void paidYearPass_givesANotification_linkingToTheYear() {
        paid(Purchase.ofYearPass(account, event));

        service.notifyPurchasePaid(7L);

        Notification n = savedNotification();
        assertThat(n.getTitle()).isEqualTo("Tak for dit årspas");
        assertThat(n.getMessage()).contains("Folkemødet 2025").contains("299,00 kr.");
        assertThat(n.getLink()).isEqualTo("/?year=2025");
    }

    @Test
    void notPaidPurchase_givesNoNotification() {
        when(purchaseRepository.findById(7L)).thenReturn(java.util.Optional.of(Purchase.ofYearPass(account, event)));

        assertThatThrownBy(() -> service.notifyPurchasePaid(7L)).isInstanceOf(IllegalStateException.class);
        verify(repository, never()).save(any());
    }
}
