package com.example.livestreambackend.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TimeAgoTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 7, 18, 0);

    @Test
    void underAMinute_isJustNow() {
        assertThat(TimeAgo.label(NOW.minusSeconds(30), NOW)).isEqualTo("lige nu");
    }

    @Test
    void minutesAndHours_useSingularForOne() {
        assertThat(TimeAgo.label(NOW.minusMinutes(1), NOW)).isEqualTo("for 1 minut siden");
        assertThat(TimeAgo.label(NOW.minusMinutes(45), NOW)).isEqualTo("for 45 minutter siden");
        assertThat(TimeAgo.label(NOW.minusHours(1), NOW)).isEqualTo("for 1 time siden");
        assertThat(TimeAgo.label(NOW.minusHours(23), NOW)).isEqualTo("for 23 timer siden");
    }

    @Test
    void daysUnderAWeek_areDays() {
        assertThat(TimeAgo.label(NOW.minusDays(1), NOW)).isEqualTo("for 1 dag siden");
        assertThat(TimeAgo.label(NOW.minusDays(6), NOW)).isEqualTo("for 6 dage siden");
    }

    @Test
    void underAYear_isWeeks() {
        assertThat(TimeAgo.label(NOW.minusDays(7), NOW)).isEqualTo("for 1 uge siden");
        assertThat(TimeAgo.label(NOW.minusWeeks(33), NOW)).isEqualTo("for 33 uger siden");
        assertThat(TimeAgo.label(NOW.minusDays(364), NOW)).isEqualTo("for 52 uger siden");
    }

    @Test
    void aYearOrMore_isYears() {
        assertThat(TimeAgo.label(NOW.minusDays(365), NOW)).isEqualTo("for 1 år siden");
        assertThat(TimeAgo.label(NOW.minusYears(2).minusDays(10), NOW)).isEqualTo("for 2 år siden");
    }

    @Test
    void unknownTime_hasNoLabel() {
        assertThat(TimeAgo.label(null, NOW)).isNull();
    }
}
