package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Everything a receipt for one paid purchase shows: what was bought, the amount incl. VAT
 * and the seller's company details (name and CVR), as Danish law requires.
 * <p>
 * Prices in the shop include 25 % VAT, so the VAT part is 20 % of the amount paid.
 */
public record Receipt(Long receiptNumber,
                      String paymentReference,
                      LocalDateTime purchasedAt,
                      String customerName,
                      String customerEmail,
                      String itemType,
                      String description,
                      BigDecimal amount,
                      CompanyInfo company) {

    /**
     * 25 % VAT on top of the price is 20 % of a price that already includes it.
     */
    private static final BigDecimal VAT_SHARE_OF_GROSS = new BigDecimal("0.20");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public BigDecimal vatAmount() {
        return amount.multiply(VAT_SHARE_OF_GROSS).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal amountExcludingVat() {
        return amount.subtract(vatAmount());
    }

    public String subject() {
        return "Kvittering for dit køb hos " + company.getName() + " (nr. " + receiptNumber + ")";
    }

    public String body() {
        return """
                Hej %s
                
                Tak for dit køb. Her er din kvittering.
                
                Kvittering nr.: %d
                Dato: %s
                Betalingsreference: %s
                
                %s: %s
                
                Pris ekskl. moms: %s
                Moms (25 %%): %s
                I alt inkl. moms: %s
                
                Du kan se alle dine køb under "Mine køb" på siden.
                
                Med venlig hilsen
                %s
                CVR: %s
                %s
                %s
                """.formatted(
                customerName,
                receiptNumber,
                purchasedAt.format(DATE_FORMAT),
                paymentReference,
                itemType, description,
                formatKroner(amountExcludingVat()),
                formatKroner(vatAmount()),
                formatKroner(amount),
                company.getName(),
                company.getCvr(),
                company.getAddress(),
                company.getEmail());
    }

    /**
     * Same format as the pages: 1.234,50 kr.
     */
    static String formatKroner(BigDecimal value) {
        DecimalFormat format = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.of("da", "DK")));
        return format.format(value) + " kr.";
    }
}
