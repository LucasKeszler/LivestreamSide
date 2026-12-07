package com.example.livestreambackend.mail;

import com.example.livestreambackend.model.*;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.VideoRepository;
import com.example.livestreambackend.repository.NotificationRepository;
import com.example.livestreambackend.service.PurchaseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The whole chain on H2 with real transactions: paying a purchase sends the receipt and gives a
 * "Tak for dit køb" notification after the payment is saved, and cancelling gives neither.
 */
@SpringBootTest
class ReceiptMailFlowTest {

    @Autowired
    private PurchaseService purchaseService;
    @Autowired
    private FakeEmailSender fakeEmailSender;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private VideoRepository videoRepository;
    @Autowired
    private NotificationRepository notificationRepository;

    private Video saveVideo(int year) {
        Event event = eventRepository.save(
                new Event("Folkemødet " + year, new BigDecimal("299.00"), "Allinge", year));
        return videoRepository.save(
                new Video("Klimadebat " + year, "Debat", 60, new BigDecimal("49.00"), null, event, "ref-" + year));
    }

    @Test
    void payingSendsReceiptWithAmountAndCvr() {
        String email = "receipt-paid@example.com";
        accountRepository.save(new Account(email, "Mads", "hashed", Role.USER));
        Video video = saveVideo(2031);

        Purchase purchase = purchaseService.buyVideo(email, video.getId());
        purchaseService.confirmPurchase(purchase.getPaymentReference());

        List<SentEmail> mails = fakeEmailSender.findSentTo(email);
        assertThat(mails).hasSize(1);
        assertThat(mails.getFirst().body())
                .contains("Klimadebat 2031")
                .contains("I alt inkl. moms: 49,00 kr.")
                .contains("CVR: 12345678");
    }

    @Test
    void payingGivesANotification_savedAfterThePayment() {
        String email = "notify-paid@example.com";
        accountRepository.save(new Account(email, "Mads", "hashed", Role.USER));
        Video video = saveVideo(2033);

        Purchase purchase = purchaseService.buyVideo(email, video.getId());
        purchaseService.confirmPurchase(purchase.getPaymentReference());

        List<Notification> notifications = notificationRepository.findByAccountEmailOrderByCreatedAtDescIdDesc(email);
        assertThat(notifications).hasSize(1);
        assertThat(notifications.getFirst().getTitle()).isEqualTo("Tak for dit køb");
        assertThat(notifications.getFirst().getLink()).isEqualTo("/videos/" + video.getId() + "/watch");
        assertThat(notificationRepository.countByAccountEmailAndReadAtIsNull(email)).isEqualTo(1);
    }

    @Test
    void cancellingSendsNoReceipt() {
        String email = "receipt-cancelled@example.com";
        accountRepository.save(new Account(email, "Mads", "hashed", Role.USER));
        Video video = saveVideo(2032);

        Purchase purchase = purchaseService.buyVideo(email, video.getId());
        purchaseService.cancelPurchase(purchase.getPaymentReference());

        assertThat(fakeEmailSender.findSentTo(email)).isEmpty();
        assertThat(notificationRepository.countByAccountEmailAndReadAtIsNull(email)).isZero();
    }
}
