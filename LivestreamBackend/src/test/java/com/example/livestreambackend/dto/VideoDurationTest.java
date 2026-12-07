package com.example.livestreambackend.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VideoDurationTest {

    @Test
    void underAnHour_isMinutesAndSeconds() {
        assertThat(VideoDuration.label(45)).isEqualTo("45:00");
        assertThat(VideoDuration.label(5)).isEqualTo("5:00");
    }

    @Test
    void anHourOrMore_hasHoursAndTwoDigitMinutes() {
        assertThat(VideoDuration.label(60)).isEqualTo("1:00:00");
        assertThat(VideoDuration.label(90)).isEqualTo("1:30:00");
        assertThat(VideoDuration.label(125)).isEqualTo("2:05:00");
    }

    @Test
    void unknownOrZeroLength_hasNoLabel() {
        assertThat(VideoDuration.label(null)).isNull();
        assertThat(VideoDuration.label(0)).isNull();
    }
}
