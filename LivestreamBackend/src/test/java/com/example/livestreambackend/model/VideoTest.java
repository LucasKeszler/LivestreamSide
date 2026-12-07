package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class VideoTest {

    private final Event event = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);

    private Video video(String reference) {
        return new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event, reference);
    }

    @Test
    void videoWithFile_isPutOnlineWhenCreated() {
        LocalDateTime before = LocalDateTime.now();

        Video video = video("ref-1");

        assertThat(video.getPublishedAt()).isBetween(before, LocalDateTime.now());
    }

    @Test
    void comingSoon_hasNoUploadTime_untilTheFileIsAttached() {
        Video video = video(null);
        assertThat(video.getPublishedAt()).isNull();

        video.attachVideo("ref-1");

        assertThat(video.getPublishedAt()).isNotNull();
    }

    @Test
    void replacingTheFile_keepsTheFirstUploadTime() {
        Video video = video("ref-1");
        LocalDateTime firstUpload = video.getPublishedAt();

        video.attachVideo("ref-2");

        assertThat(video.getPublishedAt()).isEqualTo(firstUpload);
    }

    @Test
    void registerView_countsOneView() {
        Video video = video("ref-1");
        assertThat(video.getViewCount()).isZero();

        video.registerView();
        video.registerView();

        assertThat(video.getViewCount()).isEqualTo(2);
    }
}
