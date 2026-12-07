package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.VideoForm;
import com.example.livestreambackend.dto.AdminVideoRow;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.VideoReferenceAlreadyInUseException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VideoServiceImplTest {

    private VideoRepository videoRepository;
    private EventRepository eventRepository;
    private SpeakerRepository speakerRepository;
    private VideoService videoService;

    private Event event2026;
    private Speaker mette;
    private Speaker lars;

    @BeforeEach
    void setUp() {
        videoRepository = mock(VideoRepository.class);
        eventRepository = mock(EventRepository.class);
        speakerRepository = mock(SpeakerRepository.class);
        videoService = new VideoServiceImpl(videoRepository, eventRepository, speakerRepository);

        event2026 = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event2026));
        // save returns the object it was given, like the real repository does
        when(videoRepository.saveAndFlush(any(Video.class))).thenAnswer(inv -> inv.getArgument(0));

        // Two existing speaker profiles (created first under Admin – Talere)
        mette = speaker(1L, "Mette Hansen");
        lars = speaker(2L, "Lars Jensen");
        when(speakerRepository.findAllById(any())).thenAnswer(inv -> {
            List<Speaker> found = new java.util.ArrayList<>();
            for (Object id : (Iterable<?>) inv.getArgument(0)) {
                if (Long.valueOf(1L).equals(id)) found.add(mette);
                if (Long.valueOf(2L).equals(id)) found.add(lars);
            }
            return found;
        });
    }

    private static Speaker speaker(Long id, String name) {
        Speaker speaker = new Speaker(name);
        ReflectionTestUtils.setField(speaker, "id", id);
        return speaker;
    }

    private Video create(List<Long> speakerIds, String videoReference) {
        return videoService.createVideo(1L, "  Klimadebat  ", "Debat om klima", 60,
                new BigDecimal("49.00"), "", speakerIds, videoReference);
    }

    private List<String> names(Video video) {
        return video.getSpeakers().stream().map(Speaker::getName).sorted().toList();
    }

    // --- The video itself ---

    @Test
    void createVideo_savesVideoInEventWithTrimmedTitle() {
        Video video = create(List.of(1L), null);

        assertThat(video.getTitle()).isEqualTo("Klimadebat");
        assertThat(video.getEvent()).isSameAs(event2026);
        assertThat(video.getPrice()).isEqualByComparingTo("49.00");
        assertThat(video.getDurationMinutes()).isEqualTo(60);
        verify(videoRepository).saveAndFlush(video);
    }

    @Test
    void createVideo_blankThumbnailIsStoredAsNull() {
        assertThat(create(List.of(1L), null).getThumbnailUrl()).isNull();
    }

    // --- Reference to the video service ---

    @Test
    void createVideo_storesTrimmedReference_andIsAvailable() {
        Video video = create(List.of(1L), "  abc-123  ");

        assertThat(video.getVideoReference()).isEqualTo("abc-123");
        assertThat(video.isAvailable()).isTrue();
    }

    @Test
    void createVideo_blankReference_isNotAvailableYet() {
        Video video = create(List.of(1L), "   ");

        assertThat(video.getVideoReference()).isNull();
        assertThat(video.isAvailable()).isFalse();
    }

    @Test
    void createVideo_referenceAlreadyUsed_throws_andSavesNothing() {
        when(videoRepository.existsByVideoReference("abc-123")).thenReturn(true);

        assertThatThrownBy(() -> create(List.of(1L), "abc-123"))
                .isInstanceOf(VideoReferenceAlreadyInUseException.class);
        verify(videoRepository, never()).saveAndFlush(any());
    }

    @Test
    void createVideo_translatesUniqueConstraintViolation() {
        when(videoRepository.saveAndFlush(any(Video.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> create(List.of(1L), "abc-123"))
                .isInstanceOf(VideoReferenceAlreadyInUseException.class);
    }

    // --- Speakers ---

    @Test
    void createVideo_usesTheChosenSpeakerProfiles_andCreatesNoNewSpeakers() {
        Video video = create(List.of(1L, 2L), null);

        assertThat(names(video)).containsExactly("Lars Jensen", "Mette Hansen");
        verify(speakerRepository, never()).save(any(Speaker.class));
    }

    @Test
    void createVideo_sameSpeakerChosenTwice_isOnlyAddedOnce() {
        Video video = create(List.of(1L, 1L), null);

        assertThat(video.getSpeakers()).containsExactly(mette);
    }

    @Test
    void createVideo_unknownSpeaker_throws_andSavesNothing() {
        assertThatThrownBy(() -> create(List.of(1L, 99L), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("findes ikke");
        verify(videoRepository, never()).saveAndFlush(any());
    }

    @Test
    void createVideo_withoutSpeakers_throws_andSavesNothing() {
        assertThatThrownBy(() -> create(List.of(), null))
                .isInstanceOf(IllegalArgumentException.class);
        verify(videoRepository, never()).saveAndFlush(any());
    }

    // --- Event ---

    @Test
    void createVideo_unknownEvent_throwsNotFound_andSavesNothing() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.createVideo(99L, "Titel", null, null,
                new BigDecimal("49.00"), null, List.of(1L), null))
                .isInstanceOf(NotFoundException.class);
        verify(videoRepository, never()).saveAndFlush(any());
    }

    // --- Admin list ---

    @Test
    void findAllForAdmin_newestYearFirstThenTitle_withSpeakers() {
        Event event2025 = new Event("Folkemødet 2025", new BigDecimal("249.00"), "Allinge", 2025);
        Video old = new Video("Sundhed", null, null, new BigDecimal("39.00"), null, event2025, "vid-1");
        Video b = new Video("Skole", null, null, new BigDecimal("49.00"), null, event2026, null);
        Video a = new Video("Klima", null, null, new BigDecimal("49.00"), null, event2026, null);
        a.addSpeaker(new Speaker("Mette Hansen"));
        when(videoRepository.findAllBy()).thenReturn(List.of(old, b, a));

        List<AdminVideoRow> rows = videoService.findAllForAdmin();

        assertThat(rows).extracting(AdminVideoRow::getTitle).containsExactly("Klima", "Skole", "Sundhed");
        assertThat(rows.get(0).getSpeakerNames()).containsExactly("Mette Hansen");
        assertThat(rows.get(0).isAvailable()).isFalse();
        assertThat(rows.get(2).isAvailable()).isTrue();
    }

    // --- Edit and hide (user story #18) ---

    private Video existing() {
        Video video = new Video("Klimadebat", "Gammel", 45, new BigDecimal("49.00"), null, event2026, "ref-1");
        video.addSpeaker(mette);
        when(videoRepository.findWithEventAndSpeakersById(5L)).thenReturn(Optional.of(video));
        return video;
    }

    @Test
    void getEditForm_isFilledWithTheCurrentValues() {
        existing();

        VideoForm form = videoService.getEditForm(5L);

        assertThat(form.getTitle()).isEqualTo("Klimadebat");
        assertThat(form.getSpeakerIds()).containsExactly(1L);
        assertThat(form.getPrice()).isEqualByComparingTo("49.00");
        assertThat(form.getVideoReference()).isEqualTo("ref-1");
    }

    @Test
    void updateVideo_changesDetailsSpeakersAndReference() {
        Video video = existing();

        videoService.updateVideo(5L, " Klimadebat (rettet) ", "", 50, new BigDecimal("59.00"),
                "https://img.example/1.jpg", List.of(2L), "ref-2");

        assertThat(video.getTitle()).isEqualTo("Klimadebat (rettet)");
        assertThat(video.getDescription()).isNull();
        assertThat(video.getDurationMinutes()).isEqualTo(50);
        assertThat(video.getPrice()).isEqualByComparingTo("59.00");
        assertThat(video.getThumbnailUrl()).isEqualTo("https://img.example/1.jpg");
        assertThat(names(video)).containsExactly("Lars Jensen");
        assertThat(video.getVideoReference()).isEqualTo("ref-2");
        // The event cannot be changed
        assertThat(video.getEvent()).isSameAs(event2026);
    }

    @Test
    void updateVideo_blankReferenceMakesTheVideoComingSoon() {
        Video video = existing();

        videoService.updateVideo(5L, "Klimadebat", null, 45, new BigDecimal("49.00"), null, List.of(1L), " ");

        assertThat(video.isAvailable()).isFalse();
    }

    @Test
    void updateVideo_referenceUsedByAnotherVideoIsRejected() {
        Video video = existing();
        when(videoRepository.existsByVideoReferenceAndIdNot("ref-2", 5L)).thenReturn(true);

        assertThatThrownBy(() -> videoService.updateVideo(5L, "Ny titel", null, 45, new BigDecimal("49.00"),
                null, List.of(1L), "ref-2"))
                .isInstanceOf(VideoReferenceAlreadyInUseException.class);
        // All or nothing: nothing was changed
        assertThat(video.getTitle()).isEqualTo("Klimadebat");
    }

    @Test
    void updateVideo_withoutSpeakersIsRejected() {
        existing();

        assertThatThrownBy(() -> videoService.updateVideo(5L, "Klimadebat", null, 45, new BigDecimal("49.00"),
                null, List.of(), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateVideo_unknownVideoThrowsNotFound() {
        when(videoRepository.findWithEventAndSpeakersById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.updateVideo(99L, "x", null, 1, BigDecimal.ONE, null, List.of(1L), null))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void setHidden_hidesAndShowsTheVideo() {
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event2026, "ref-1");
        when(videoRepository.findById(5L)).thenReturn(Optional.of(video));

        videoService.setHidden(5L, true);
        assertThat(video.isHidden()).isTrue();

        videoService.setHidden(5L, false);
        assertThat(video.isHidden()).isFalse();
    }
}
