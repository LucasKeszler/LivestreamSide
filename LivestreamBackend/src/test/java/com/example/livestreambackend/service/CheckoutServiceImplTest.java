package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CheckoutSummary;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CheckoutServiceImplTest {

    private final VideoRepository videoRepository = mock(VideoRepository.class);
    private final EventRepository eventRepository = mock(EventRepository.class);
    private final CheckoutService service = new CheckoutServiceImpl(videoRepository, eventRepository);

    private final Event event = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);

    @Test
    void videoSummary_usesVideoTitleEventAndPrice() {
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event, "ref");
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        CheckoutSummary summary = service.getVideoSummary(1L);

        assertThat(summary.getTypeLabel()).isEqualTo("Video");
        assertThat(summary.getTitle()).isEqualTo("Klimadebat");
        assertThat(summary.getDetails()).isEqualTo("Folkemødet 2026");
        assertThat(summary.getPrice()).isEqualByComparingTo("49.00");
    }

    @Test
    void yearPassSummary_usesEventYearAndYearPassPrice() {
        when(eventRepository.findById(2L)).thenReturn(Optional.of(event));

        CheckoutSummary summary = service.getYearPassSummary(2L);

        assertThat(summary.getTypeLabel()).isEqualTo("Årspas");
        assertThat(summary.getTitle()).isEqualTo("Årspas 2026");
        assertThat(summary.getPrice()).isEqualByComparingTo("299.00");
    }

    @Test
    void unknownIds_throwNotFound() {
        when(videoRepository.findById(9L)).thenReturn(Optional.empty());
        when(eventRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getVideoSummary(9L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.getYearPassSummary(9L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void hiddenVideo_hasNoCheckoutPage() {
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event, "ref");
        video.hide();
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        assertThatThrownBy(() -> service.getVideoSummary(1L)).isInstanceOf(NotFoundException.class);
    }
}
