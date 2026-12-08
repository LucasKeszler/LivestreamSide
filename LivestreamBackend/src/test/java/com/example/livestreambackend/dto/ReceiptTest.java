package com.example.livestreambackend.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The receipt must show the amount incl. VAT, the VAT part and the seller's CVR (issue #15).
 */
class ReceiptTest {

    private static final CompanyInfo COMPANY =
            new CompanyInfo("Test ApS", "12345678", "Testvej 1, 3770 Allinge", "test@example.com");

    private Receipt receipt(String amount) {
        return new Receipt(7L, "fakePayment_abc", LocalDateTime.of(2026, 7, 1, 14, 30),
                "Mads", "mads@example.com", "Video", "Klimadebat (Folkemødet 2026)",
                new BigDecimal(amount), COMPANY);
    }

    @Test
    void vat_isTwentyPercentOfPriceIncludingVat() {
        Receipt receipt = receipt("49.00");

        assertThat(receipt.vatAmount()).isEqualByComparingTo("9.80");
        assertThat(receipt.amountExcludingVat()).isEqualByComparingTo("39.20");
    }

    @Test
    void vat_isRoundedToWholeOre() {
        assertThat(receipt("0.03").vatAmount()).isEqualByComparingTo("0.01");
    }

    @Test
    void body_containsAmountIncludingVat_vat_andCvr() {
        String body = receipt("1299.00").body();

        assertThat(body)
                .contains("Hej Mads")
                .contains("Kvittering nr.: 7")
                .contains("01-07-2026 14:30")
                .contains("Video: Klimadebat (Folkemødet 2026)")
                .contains("Moms (25 %): 259,80 kr.")
                .contains("I alt inkl. moms: 1.299,00 kr.")
                .contains("CVR: 12345678")
                .contains("Test ApS");
    }

    @Test
    void subject_namesTheCompanyAndReceiptNumber() {
        assertThat(receipt("49.00").subject()).isEqualTo("Kvittering for dit køb hos Test ApS (nr. 7)");
    }
}
