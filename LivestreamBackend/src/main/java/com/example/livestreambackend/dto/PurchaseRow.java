package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Én linje i tabellen over alle køb på "Mine køb". */
public class PurchaseRow {

    private final LocalDateTime purchasedAt;
    private final String typeLabel;
    private final String description;
    private final BigDecimal amount;
    private final Long videoId;
    private final Integer eventYear;

    private PurchaseRow(LocalDateTime purchasedAt, String typeLabel, String description, BigDecimal amount,
                        Long videoId, Integer eventYear) {
        this.purchasedAt = purchasedAt;
        this.typeLabel = typeLabel;
        this.description = description;
        this.amount = amount;
        this.videoId = videoId;
        this.eventYear = eventYear;
    }

    /** A bought video. The row links to the video's player. */
    public static PurchaseRow ofVideo(LocalDateTime purchasedAt, String title, BigDecimal amount, Long videoId) {
        return new PurchaseRow(purchasedAt, "Video", title, amount, videoId, null);
    }

    /** A bought year pass. The row links to that year on the front page. */
    public static PurchaseRow ofYearPass(LocalDateTime purchasedAt, String eventTitle, BigDecimal amount, Integer eventYear) {
        return new PurchaseRow(purchasedAt, "Årspas", eventTitle, amount, null, eventYear);
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }

    /** "Video" eller "Årspas". */
    public String getTypeLabel() {
        return typeLabel;
    }

    /** Videoens titel eller eventets titel. */
    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    /** Set for a video, otherwise null. */
    public Long getVideoId() {
        return videoId;
    }

    /** Set for a year pass, otherwise null. */
    public Integer getEventYear() {
        return eventYear;
    }
}
