package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.*;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class VideoCatalogServiceImplTest {

    private VideoRepository videoRepository;
    private EventRepository eventRepository;
    private VideoCatalogService catalogService;

    private Event event2024;
    private Event event2025;
    private Event event2026;

    @BeforeEach
    void setUp() {
        videoRepository = mock(VideoRepository.class);
        eventRepository = mock(EventRepository.class);
        catalogService = new VideoCatalogServiceImpl(videoRepository, eventRepository);

        event2024 = new Event("Folkemødet 2024", new BigDecimal("199.00"), "Allinge", 2024);
        event2025 = new Event("Folkemødet 2025", new BigDecimal("249.00"), "Allinge", 2025);
        event2026 = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);

        when(eventRepository.findAllByOrderByYearDesc()).thenReturn(List.of(event2026, event2025, event2024));
    }

    private Video video(String title, Event event, String reference, Speaker... speakers) {
        Video video = new Video(title, "Beskrivelse", 45, new BigDecimal("49.00"), "thumb.jpg", event, reference);
        for (Speaker speaker : speakers) {
            video.addSpeaker(speaker);
        }
        // The same fixed upload time for all, so the order does not depend on when the test created them
        if (reference != null) {
            uploadedAt(video, LocalDateTime.of(2026, 6, 14, 12, 0));
        }
        return video;
    }

    private Video uploadedAt(Video video, LocalDateTime publishedAt) {
        ReflectionTestUtils.setField(video, "publishedAt", publishedAt);
        return video;
    }

    private List<String> titles(YearVideoGroup group) {
        return group.getVideos().stream().map(CatalogVideo::getTitle).toList();
    }

    @Test
    void withoutYear_showsTheNewestYear_andButtonsForAllYears() {
        when(videoRepository.findByEventAndHiddenFalse(event2026)).thenReturn(List.of(
                video("Klimadebat", event2026, "vid-2"),
                video("Fremtidens skole", event2026, "vid-3")));

        CatalogPage page = catalogService.getCatalogPage(null);

        assertThat(page.getYears()).containsExactly(2026, 2025, 2024);
        assertThat(page.getSelected().getYear()).isEqualTo(2026);
        assertThat(page.isSelected(2026)).isTrue();
        assertThat(page.isSelected(2025)).isFalse();
        assertThat(titles(page.getSelected())).containsExactlyInAnyOrder("Klimadebat", "Fremtidens skole");
    }

    @Test
    void withYear_showsOnlyThatYearsVideos() {
        when(videoRepository.findByEventAndHiddenFalse(event2025)).thenReturn(List.of(
                video("Sundhed for alle", event2025, "vid-1")));

        CatalogPage page = catalogService.getCatalogPage(2025);

        assertThat(page.getSelected().getYear()).isEqualTo(2025);
        assertThat(titles(page.getSelected())).containsExactly("Sundhed for alle");
        // Only the selected year's videos are fetched
        verify(videoRepository).findByEventAndHiddenFalse(event2025);
        verifyNoMoreInteractions(videoRepository);
    }

    @Test
    void unknownYear_throwsNotFound() {
        assertThatThrownBy(() -> catalogService.getCatalogPage(1999)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void videosWithinAYear_areSortedByUploadTime_newestFirst_andComingSoonLast() {
        when(videoRepository.findByEventAndHiddenFalse(event2026)).thenReturn(List.of(
                uploadedAt(video("Ældst", event2026, "vid-1"), LocalDateTime.of(2026, 6, 12, 10, 0)),
                video("Kommer snart", event2026, null),
                uploadedAt(video("Nyest", event2026, "vid-2"), LocalDateTime.of(2026, 11, 1, 10, 0)),
                uploadedAt(video("Midt", event2026, "vid-3"), LocalDateTime.of(2026, 6, 20, 10, 0))));

        YearVideoGroup group2026 = catalogService.getCatalogPage(2026).getSelected();

        assertThat(titles(group2026)).containsExactly("Nyest", "Midt", "Ældst", "Kommer snart");
    }

    @Test
    void videosUploadedAtTheSameTime_areSortedByTitle_ignoringCase() {
        when(videoRepository.findByEventAndHiddenFalse(event2026)).thenReturn(List.of(
                video("klimadebat", event2026, "vid-1"),
                video("Bæredygtighed", event2026, "vid-2"),
                video("Fremtidens skole", event2026, "vid-3")));

        YearVideoGroup group2026 = catalogService.getCatalogPage(2026).getSelected();

        assertThat(titles(group2026)).containsExactly("Bæredygtighed", "Fremtidens skole", "klimadebat");
    }

    @Test
    void yearWithoutVideos_isShownWithEmptyList() {
        when(videoRepository.findByEventAndHiddenFalse(event2024)).thenReturn(List.of());

        YearVideoGroup group2024 = catalogService.getCatalogPage(2024).getSelected();

        assertThat(group2024.getYear()).isEqualTo(2024);
        assertThat(group2024.getVideos()).isEmpty();
    }

    @Test
    void noEvents_givesAnEmptyPage() {
        when(eventRepository.findAllByOrderByYearDesc()).thenReturn(List.of());

        CatalogPage page = catalogService.getCatalogPage(null);

        assertThat(page.isEmpty()).isTrue();
        assertThat(page.getYears()).isEmpty();
        verifyNoInteractions(videoRepository);
    }

    @Test
    void groupContainsEventInfoAndYearPassPrice() {
        when(videoRepository.findByEventAndHiddenFalse(event2026)).thenReturn(List.of());

        YearVideoGroup group2026 = catalogService.getCatalogPage(null).getSelected();

        assertThat(group2026.getEventTitle()).isEqualTo("Folkemødet 2026");
        assertThat(group2026.getLocation()).isEqualTo("Allinge");
        assertThat(group2026.getYearPassPrice()).isEqualByComparingTo("299.00");
    }

    @Test
    void videoContainsCatalogInfo_speakersSortedByName() {
        when(videoRepository.findByEventAndHiddenFalse(event2025)).thenReturn(List.of(
                video("Sundhed for alle", event2025, null, new Speaker("Mette Hansen"), new Speaker("Ali Khan"))));

        CatalogVideo video = catalogService.getCatalogPage(2025).getSelected().getVideos().getFirst();

        assertThat(video.getTitle()).isEqualTo("Sundhed for alle");
        assertThat(video.getDescription()).isEqualTo("Beskrivelse");
        assertThat(video.getSpeakerNames()).containsExactly("Ali Khan", "Mette Hansen");
        assertThat(video.getDurationMinutes()).isEqualTo(45);
        assertThat(video.getPrice()).isEqualByComparingTo("49.00");
        assertThat(video.getThumbnailUrl()).isEqualTo("thumb.jpg");
        assertThat(video.isAvailable()).isFalse();
    }

    // ---------- getVideoDetails ----------

    @Test
    void videoDetails_containsVideoAndEventInfo() {
        Video video = video("Klimadebat", event2026, "vid-1");
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        VideoDetails details = catalogService.getVideoDetails(1L);

        assertThat(details.getTitle()).isEqualTo("Klimadebat");
        assertThat(details.getDescription()).isEqualTo("Beskrivelse");
        assertThat(details.getDurationMinutes()).isEqualTo(45);
        assertThat(details.getPrice()).isEqualByComparingTo("49.00");
        assertThat(details.getEventTitle()).isEqualTo("Folkemødet 2026");
        assertThat(details.isAvailable()).isTrue();
        // The year pass of the event is offered on the page as an alternative
        assertThat(details.getYearPassPrice()).isEqualByComparingTo("299.00");
    }

    @Test
    void videoDetails_speakersAreDescribedAndSorted_missingFieldsLeftOut() {
        Speaker withEverything = new Speaker("Mette Hansen", "Journalist", "DR", "Lang bio");
        Speaker withoutTitle = new Speaker("Anders Holm", null, "Københavns Universitet", null);
        Speaker nameOnly = new Speaker("Bo Jensen");
        Video video = video("Klimadebat", event2026, "vid-1", withEverything, withoutTitle, nameOnly);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        VideoDetails details = catalogService.getVideoDetails(1L);

        // The bio is not part of the text, and null fields give no extra commas
        assertThat(details.getSpeakers()).extracting(SpeakerInfo::getText).containsExactly(
                "Anders Holm, Københavns Universitet",
                "Bo Jensen",
                "Mette Hansen, Journalist, DR");
    }

    @Test
    void videoDetails_videoWithoutFile_isNotAvailable() {
        Video video = video("Afslutningsdebat", event2026, null);
        when(videoRepository.findById(9L)).thenReturn(Optional.of(video));

        assertThat(catalogService.getVideoDetails(9L).isAvailable()).isFalse();
    }

    @Test
    void videoDetails_unknownVideo_throwsNotFound() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> catalogService.getVideoDetails(99L))
                .isInstanceOf(NotFoundException.class);
    }

    // --- "Alle videoer" ---

    @Test
    void allVideos_showsEveryYear_newestFirst_withEachYearsOwnVideos() {
        when(videoRepository.findAllByHiddenFalse()).thenReturn(List.of(
                video("Sundhed for alle", event2025, "vid-1"),
                video("Klimadebat", event2026, "vid-2"),
                video("Fremtidens skole", event2026, "vid-3")));

        CatalogPage page = catalogService.getAllVideosPage();

        assertThat(page.isShowingAll()).isTrue();
        assertThat(page.getYears()).containsExactly(2026, 2025, 2024);
        assertThat(page.getGroups()).extracting(YearVideoGroup::getYear).containsExactly(2026, 2025, 2024);
        assertThat(titles(page.getGroups().get(0))).containsExactly("Fremtidens skole", "Klimadebat");
        assertThat(titles(page.getGroups().get(1))).containsExactly("Sundhed for alle");
        // A year without videos is still shown, with an empty list
        assertThat(page.getGroups().get(2).getVideos()).isEmpty();
        // No year button is selected while every year is shown
        assertThat(page.getSelected()).isNull();
        assertThat(page.isSelected(2026)).isFalse();
    }

    @Test
    void allVideos_withoutEvents_isEmpty() {
        when(eventRepository.findAllByOrderByYearDesc()).thenReturn(List.of());

        assertThat(catalogService.getAllVideosPage().isEmpty()).isTrue();
    }
}
