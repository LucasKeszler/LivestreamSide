package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.ActiveYearPass;
import com.example.livestreambackend.dto.LibraryVideo;
import com.example.livestreambackend.dto.PurchaseOverview;
import com.example.livestreambackend.dto.PurchaseRow;
import com.example.livestreambackend.model.*;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the "My purchases" overview. PurchaseService is a mock, so no database is needed.
 * Only PAID purchases count: PENDING (not paid yet) and REFUNDED purchases are left out.
 */
class MyPurchasesServiceImplTest {

    private final PurchaseService purchaseService = mock(PurchaseService.class);
    private final VideoRepository videoRepository = mock(VideoRepository.class);
    private final MyPurchasesService service = new MyPurchasesServiceImpl(purchaseService, videoRepository);

    private final Account account = new Account("mads@example.com", "Mads", "hash", Role.USER);
    private final Event event2025 = new Event("Folkemødet 2025", new BigDecimal("249.00"), "Allinge", 2025);
    private final Event event2026 = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);

    private Purchase at(Purchase purchase, LocalDateTime time) {
        ReflectionTestUtils.setField(purchase, "purchasedAt", time);
        return purchase;
    }

    /**
     * Takes a new (PENDING) purchase through the payment flow, so it ends up PAID.
     */
    private Purchase paid(Purchase purchase) {
        purchase.attachPaymentReference("fakePayment_" + System.identityHashCode(purchase));
        purchase.markAsPaid();
        return purchase;
    }

    @Test
    void overview_splitsYearPassesAndListsAllPurchasesNewestFirst() {
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event2025, "ref-1");

        Purchase videoPurchase = paid(at(Purchase.ofVideo(account, video), LocalDateTime.of(2026, 1, 10, 12, 0)));
        Purchase pass2025 = paid(at(Purchase.ofYearPass(account, event2025), LocalDateTime.of(2026, 3, 1, 9, 0)));
        Purchase pass2026 = paid(at(Purchase.ofYearPass(account, event2026), LocalDateTime.of(2026, 2, 1, 9, 0)));

        when(purchaseService.getPurchases("mads@example.com"))
                .thenReturn(List.of(videoPurchase, pass2025, pass2026));

        PurchaseOverview overview = service.getOverview("mads@example.com");

        // Only year passes, newest year first
        assertThat(overview.getActiveYearPasses()).extracting(ActiveYearPass::getYear).containsExactly(2026, 2025);

        // All purchases, newest first, with type, description and amount
        assertThat(overview.getPurchases()).extracting(PurchaseRow::getDescription)
                .containsExactly("Folkemødet 2025", "Folkemødet 2026", "Klimadebat");
        assertThat(overview.getPurchases()).extracting(PurchaseRow::getTypeLabel)
                .containsExactly("Årspas", "Årspas", "Video");
        assertThat(overview.getPurchases().get(2).getAmount()).isEqualByComparingTo("49.00");
        assertThat(overview.getTotalAmount()).isEqualByComparingTo("597.00");
    }

    @Test
    void libraryVideo_hasSpeakersSortedByName_descriptionAndLength_likeTheFrontPage() {
        Video video = new Video("Klimadebat", "Hvem betaler?", 45, new BigDecimal("49.00"), null, event2025, "ref-1");
        video.addSpeaker(new Speaker("Jonas Berg"));
        video.addSpeaker(new Speaker("Anna Holm"));
        Purchase purchase = paid(at(Purchase.ofVideo(account, video), LocalDateTime.of(2026, 1, 10, 12, 0)));
        when(purchaseService.getPurchases("mads@example.com")).thenReturn(List.of(purchase));

        LibraryVideo libraryVideo = service.getOverview("mads@example.com").getVideos().get(0);

        assertThat(libraryVideo.getSpeakerNames()).containsExactly("Anna Holm", "Jonas Berg");
        assertThat(libraryVideo.getDescription()).isEqualTo("Hvem betaler?");
        assertThat(libraryVideo.getDurationMinutes()).isEqualTo(45);
    }

    @Test
    void overview_isEmptyWhenNothingBought() {
        when(purchaseService.getPurchases("mads@example.com")).thenReturn(List.of());

        PurchaseOverview overview = service.getOverview("mads@example.com");

        assertThat(overview.getActiveYearPasses()).isEmpty();
        assertThat(overview.getPurchases()).isEmpty();
        assertThat(overview.getTotalAmount()).isEqualByComparingTo("0");
    }

    @Test
    void overview_leavesOutPendingAndRefundedPurchases() {
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event2025, "ref-1");

        // Started but never paid: must not show as an active year pass or count in the total
        Purchase pendingPass = at(Purchase.ofYearPass(account, event2026), LocalDateTime.of(2026, 2, 1, 9, 0));
        // Paid and later refunded: no longer gives access
        Purchase refundedPass = paid(at(Purchase.ofYearPass(account, event2025), LocalDateTime.of(2026, 1, 1, 9, 0)));
        refundedPass.refund();
        Purchase paidVideo = paid(at(Purchase.ofVideo(account, video), LocalDateTime.of(2026, 3, 1, 12, 0)));

        when(purchaseService.getPurchases("mads@example.com"))
                .thenReturn(List.of(pendingPass, refundedPass, paidVideo));

        PurchaseOverview overview = service.getOverview("mads@example.com");

        assertThat(overview.getActiveYearPasses()).isEmpty();
        assertThat(overview.getPurchases()).extracting(PurchaseRow::getDescription).containsExactly("Klimadebat");
        assertThat(overview.getTotalAmount()).isEqualByComparingTo("49.00");
        // Neither the pending nor the refunded year pass gives videos
        assertThat(overview.getVideos()).extracting(LibraryVideo::getTitle).containsExactly("Klimadebat");
        verifyNoInteractions(videoRepository);
    }

    // --- "Dine videoer": bought videos plus all videos of a year pass ---

    private Video video(Long id, String title, Event event) {
        Video video = new Video(title, null, 45, new BigDecimal("49.00"), null, event, "ref-" + id);
        ReflectionTestUtils.setField(video, "id", id);
        return video;
    }

    @Test
    void yearPass_givesAllVisibleVideosOfThatYear_alsoOnesNotBoughtOnTheirOwn() {
        Purchase pass = paid(at(Purchase.ofYearPass(account, event2025), LocalDateTime.of(2026, 1, 1, 9, 0)));
        when(purchaseService.getPurchases("mads@example.com")).thenReturn(List.of(pass));
        when(videoRepository.findByEventAndHiddenFalse(event2025)).thenReturn(List.of(
                video(1L, "Klimadebat", event2025), video(2L, "Sundhed", event2025),
                video(3L, "AI i staten", event2025), video(4L, "Lokale medier", event2025)));

        PurchaseOverview overview = service.getOverview("mads@example.com");

        assertThat(overview.getVideos()).hasSize(4);
        assertThat(overview.getVideos()).allMatch(LibraryVideo::isViaYearPass);
        // Sorted by title within the year
        assertThat(overview.getVideos()).extracting(LibraryVideo::getTitle)
                .containsExactly("AI i staten", "Klimadebat", "Lokale medier", "Sundhed");
    }

    @Test
    void videoBoughtAndInYearPass_isShownOnce_asBought() {
        Video klima = video(1L, "Klimadebat", event2025);
        LocalDateTime boughtAt = LocalDateTime.of(2026, 3, 1, 12, 0);
        Purchase boughtVideo = paid(at(Purchase.ofVideo(account, klima), boughtAt));
        Purchase pass = paid(at(Purchase.ofYearPass(account, event2025), LocalDateTime.of(2026, 4, 1, 9, 0)));
        when(purchaseService.getPurchases("mads@example.com")).thenReturn(List.of(pass, boughtVideo));
        when(videoRepository.findByEventAndHiddenFalse(event2025))
                .thenReturn(List.of(klima, video(2L, "Sundhed", event2025)));

        List<LibraryVideo> videos = service.getOverview("mads@example.com").getVideos();

        assertThat(videos).extracting(LibraryVideo::getTitle).containsExactly("Klimadebat", "Sundhed");
        assertThat(videos.getFirst().isViaYearPass()).isFalse();
        assertThat(videos.getFirst().getPurchasedAt()).isEqualTo(boughtAt);
        assertThat(videos.get(1).isViaYearPass()).isTrue();
    }

    @Test
    void videos_newestYearFirst() {
        Purchase old = paid(at(Purchase.ofVideo(account, video(1L, "Gammel", event2025)), LocalDateTime.of(2026, 1, 1, 9, 0)));
        Purchase newer = paid(at(Purchase.ofVideo(account, video(2L, "Ny", event2026)), LocalDateTime.of(2025, 1, 1, 9, 0)));
        when(purchaseService.getPurchases("mads@example.com")).thenReturn(List.of(old, newer));

        assertThat(service.getOverview("mads@example.com").getVideos()).extracting(LibraryVideo::getTitle)
                .containsExactly("Ny", "Gammel");
    }

    @Test
    void purchaseRow_hasTheVideosSpeakers_sortedByName() {
        Video klima = video(1L, "Klimadebat", event2025);
        klima.addSpeaker(new Speaker("Jonas Berg"));
        klima.addSpeaker(new Speaker("Anna Holm"));
        Purchase bought = paid(at(Purchase.ofVideo(account, klima), LocalDateTime.of(2026, 3, 1, 12, 0)));
        Purchase pass = paid(at(Purchase.ofYearPass(account, event2026), LocalDateTime.of(2026, 2, 1, 12, 0)));
        when(purchaseService.getPurchases("mads@example.com")).thenReturn(List.of(bought, pass));

        List<PurchaseRow> rows = service.getOverview("mads@example.com").getPurchases();

        assertThat(rows.getFirst().getSpeakerNames()).containsExactly("Anna Holm", "Jonas Berg");
        assertThat(rows.get(1).getSpeakerNames()).isEmpty(); // year pass
    }
}
