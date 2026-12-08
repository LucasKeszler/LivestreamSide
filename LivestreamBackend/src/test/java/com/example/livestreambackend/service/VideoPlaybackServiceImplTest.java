package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.VideoPlayback;
import com.example.livestreambackend.dto.VideoPlayback.AccessType;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.*;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.VideoRepository;
import com.example.livestreambackend.streaming.VideoProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VideoPlaybackServiceImplTest {

    private static final String EMAIL = "mads@example.com";

    private final VideoRepository videoRepository = mock(VideoRepository.class);
    private final PurchaseService purchaseService = mock(PurchaseService.class);
    private final VideoProvider videoProvider = mock(VideoProvider.class);
    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final VideoPlaybackService service =
            new VideoPlaybackServiceImpl(videoRepository, purchaseService, videoProvider, accountRepository);

    private final Account account = new Account(EMAIL, "Mads", "hash", Role.USER);
    private Event event2026;
    private Video video;

    @BeforeEach
    void setUp() {
        event2026 = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);
        ReflectionTestUtils.setField(event2026, "id", 10L);
        video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event2026, "ref-1");
        ReflectionTestUtils.setField(video, "id", 1L);

        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(videoProvider.createPlaybackUrl("ref-1")).thenReturn("https://signed.example/ref-1?token=abc");
        when(accountRepository.findByEmail(EMAIL)).thenReturn(Optional.of(account));
    }

    @Test
    void admin_watchesForFreeAndIsShownAsAdmin() {
        String adminEmail = "admin@folkemoedet.dk";
        when(accountRepository.findByEmail(adminEmail))
                .thenReturn(Optional.of(new Account(adminEmail, "Admin", "hash", Role.ADMIN)));
        when(purchaseService.hasAccessToVideo(adminEmail, 1L)).thenReturn(true);

        VideoPlayback playback = service.getPlayback(adminEmail, 1L);

        assertThat(playback.getAccessType()).isEqualTo(AccessType.ADMIN);
        assertThat(playback.getPlaybackUrl()).isEqualTo("https://signed.example/ref-1?token=abc");
        verify(purchaseService, never()).getPurchases(adminEmail);
    }

    private Purchase paid(Purchase purchase) {
        purchase.attachPaymentReference("ref-" + System.nanoTime());
        purchase.markAsPaid();
        return purchase;
    }

    @Test
    void noAccess_givesNoLinkAndNeverAsksTheProvider() {
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(false);

        VideoPlayback playback = service.getPlayback(EMAIL, 1L);

        assertThat(playback.getAccessType()).isEqualTo(AccessType.NONE);
        assertThat(playback.isHasAccess()).isFalse();
        assertThat(playback.getPlaybackUrl()).isNull();
        verify(videoProvider, never()).createPlaybackUrl(any());
    }

    @Test
    void singlePurchase_givesSignedLinkViaSingleVideo() {
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(true);
        when(purchaseService.getPurchases(EMAIL)).thenReturn(List.of(paid(Purchase.ofVideo(account, video))));

        VideoPlayback playback = service.getPlayback(EMAIL, 1L);

        assertThat(playback.getAccessType()).isEqualTo(AccessType.SINGLE_VIDEO);
        assertThat(playback.getPlaybackUrl()).isEqualTo("https://signed.example/ref-1?token=abc");
    }

    @Test
    void yearPass_givesSignedLinkViaYearPass() {
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(true);
        when(purchaseService.getPurchases(EMAIL)).thenReturn(List.of(paid(Purchase.ofYearPass(account, event2026))));

        VideoPlayback playback = service.getPlayback(EMAIL, 1L);

        assertThat(playback.getAccessType()).isEqualTo(AccessType.YEAR_PASS);
        assertThat(playback.getYear()).isEqualTo(2026);
        assertThat(playback.getPlaybackUrl()).isNotNull();
    }

    @Test
    void bothSingleAndYearPass_showsYearPass() {
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(true);
        when(purchaseService.getPurchases(EMAIL)).thenReturn(List.of(
                paid(Purchase.ofVideo(account, video)),
                paid(Purchase.ofYearPass(account, event2026))));

        assertThat(service.getPlayback(EMAIL, 1L).getAccessType()).isEqualTo(AccessType.YEAR_PASS);
    }

    @Test
    void yearPassForAnotherYear_countsAsSinglePurchase() {
        Event event2025 = new Event("Folkemødet 2025", new BigDecimal("249.00"), "Allinge", 2025);
        ReflectionTestUtils.setField(event2025, "id", 9L);
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(true);
        when(purchaseService.getPurchases(EMAIL)).thenReturn(List.of(
                paid(Purchase.ofYearPass(account, event2025)),
                paid(Purchase.ofVideo(account, video))));

        assertThat(service.getPlayback(EMAIL, 1L).getAccessType()).isEqualTo(AccessType.SINGLE_VIDEO);
    }

    @Test
    void playback_countsOneView() {
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(true);
        when(purchaseService.getPurchases(EMAIL)).thenReturn(List.of(paid(Purchase.ofVideo(account, video))));

        service.getPlayback(EMAIL, 1L);

        assertThat(video.getViewCount()).isEqualTo(1);
    }

    @Test
    void lockedPlayer_doesNotCountAView() {
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(false);

        service.getPlayback(EMAIL, 1L);

        assertThat(video.getViewCount()).isZero();
    }

    @Test
    void access_butVideoNotUploaded_givesNoLink() {
        Video notUploaded = new Video("Kommer snart", null, 30, new BigDecimal("49.00"), null, event2026, null);
        ReflectionTestUtils.setField(notUploaded, "id", 2L);
        when(videoRepository.findById(2L)).thenReturn(Optional.of(notUploaded));
        when(purchaseService.hasAccessToVideo(EMAIL, 2L)).thenReturn(true);
        when(purchaseService.getPurchases(EMAIL)).thenReturn(List.of(paid(Purchase.ofYearPass(account, event2026))));

        VideoPlayback playback = service.getPlayback(EMAIL, 2L);

        assertThat(playback.isHasAccess()).isTrue();
        assertThat(playback.isAvailable()).isFalse();
        assertThat(playback.getPlaybackUrl()).isNull();
        verify(videoProvider, never()).createPlaybackUrl(any());
    }

    @Test
    void unknownVideo_throwsNotFound() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getPlayback(EMAIL, 99L)).isInstanceOf(NotFoundException.class);
    }

    // --- Hidden videos (user story #18) ---

    @Test
    void hiddenVideo_withoutAccess_doesNotExist() {
        video.hide();
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(false);

        assertThatThrownBy(() -> service.getPlayback(EMAIL, 1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void hiddenVideo_customerWithAccessCanStillWatchIt() {
        video.hide();
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(true);
        when(purchaseService.getPurchases(EMAIL)).thenReturn(List.of(paid(Purchase.ofVideo(account, video))));

        assertThat(service.getPlayback(EMAIL, 1L).getPlaybackUrl()).isEqualTo("https://signed.example/ref-1?token=abc");
    }
}
