package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.Receipt;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.mail.EmailSender;
import com.example.livestreambackend.model.*;
import com.example.livestreambackend.repository.PurchaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for building and sending receipts. Repository and mail sender are mocks.
 */
class ReceiptServiceImplTest {

    private PurchaseRepository purchaseRepository;
    private EmailSender emailSender;
    private ReceiptService receiptService;

    private Account account;
    private Event event;
    private Video video;

    @BeforeEach
    void setUp() {
        purchaseRepository = mock(PurchaseRepository.class);
        emailSender = mock(EmailSender.class);
        receiptService = new ReceiptServiceImpl(purchaseRepository, emailSender,
                "Test ApS", "12345678", "Testvej 1, 3770 Allinge", "test@example.com");

        account = new Account("mads@example.com", "Mads", "hashed", Role.USER);
        event = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);
        video = new Video("Klimadebat", "Debat om klima", 60, new BigDecimal("49.00"), null, event, "vid-123");
    }

    private Purchase paid(Purchase purchase) {
        purchase.attachPaymentReference("fakePayment_abc");
        purchase.markAsPaid();
        return purchase;
    }

    @Test
    void createReceipt_forVideo() {
        when(purchaseRepository.findById(1L)).thenReturn(Optional.of(paid(Purchase.ofVideo(account, video))));

        Receipt receipt = receiptService.createReceipt(1L);

        assertThat(receipt.itemType()).isEqualTo("Video");
        assertThat(receipt.description()).isEqualTo("Klimadebat (Folkemødet 2026)");
        assertThat(receipt.amount()).isEqualByComparingTo("49.00");
        assertThat(receipt.customerEmail()).isEqualTo("mads@example.com");
        assertThat(receipt.paymentReference()).isEqualTo("fakePayment_abc");
        assertThat(receipt.company().getCvr()).isEqualTo("12345678");
    }

    @Test
    void createReceipt_forYearPass() {
        when(purchaseRepository.findById(2L)).thenReturn(Optional.of(paid(Purchase.ofYearPass(account, event))));

        Receipt receipt = receiptService.createReceipt(2L);

        assertThat(receipt.itemType()).isEqualTo("Årspas");
        assertThat(receipt.description()).isEqualTo("Adgang til alle videoer fra Folkemødet 2026");
        assertThat(receipt.amount()).isEqualByComparingTo("299.00");
    }

    @Test
    void createReceipt_pendingPurchase_isRejected() {
        Purchase pending = Purchase.ofVideo(account, video);
        when(purchaseRepository.findById(3L)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> receiptService.createReceipt(3L)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void createReceipt_unknownPurchase_throwsNotFound() {
        when(purchaseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> receiptService.createReceipt(99L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void sendReceipt_mailsTheCustomerWithAmountAndCvr() {
        when(purchaseRepository.findById(1L)).thenReturn(Optional.of(paid(Purchase.ofVideo(account, video))));

        receiptService.sendReceipt(1L);

        verify(emailSender).send(eq("mads@example.com"), contains("Kvittering"), contains("CVR: 12345678"));
        verify(emailSender).send(anyString(), anyString(), contains("I alt inkl. moms: 49,00 kr."));
    }
}
