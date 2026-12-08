package com.example.livestreambackend.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class YearVideoGroupTest {

    private static CatalogVideo video(Long id, String title) {
        return new CatalogVideo(id, title, null, List.of(), 45, new BigDecimal("49.00"), null, true);
    }

    private final YearVideoGroup group = new YearVideoGroup(1L, 2025, "Folkemødet 2025", "Allinge",
            new BigDecimal("299.00"), List.of(video(1L, "A"), video(2L, "B"), video(3L, "C"), video(4L, "D")));

    @Test
    void boughtVideos_comeFirst_andTheOrderInsideEachPartIsKept() {
        VideoAccess access = new VideoAccess(false, Set.of(4L, 2L), Set.of());

        assertThat(group.watchableFirst(access)).extracting(CatalogVideo::getTitle)
                .containsExactly("B", "D", "A", "C");
    }

    @Test
    void comingSoon_comesLast_evenWhenTheUserHasAccess() {
        CatalogVideo comingSoon = new CatalogVideo(5L, "Kommer snart", null, List.of(), 45,
                new BigDecimal("49.00"), null, false);
        YearVideoGroup withComingSoon = new YearVideoGroup(1L, 2025, "Folkemødet 2025", "Allinge",
                new BigDecimal("299.00"), List.of(comingSoon, video(1L, "A"), video(2L, "B")));

        assertThat(withComingSoon.watchableFirst(VideoAccess.none())).extracting(CatalogVideo::getTitle)
                .containsExactly("A", "B", "Kommer snart");
        assertThat(withComingSoon.watchableFirst(new VideoAccess(false, Set.of(5L, 2L), Set.of())))
                .extracting(CatalogVideo::getTitle)
                .containsExactly("B", "A", "Kommer snart");
    }

    @Test
    void withoutAccess_orWithYearPass_theOrderIsUnchanged() {
        assertThat(group.watchableFirst(VideoAccess.none())).extracting(CatalogVideo::getTitle)
                .containsExactly("A", "B", "C", "D");
        assertThat(group.watchableFirst(new VideoAccess(false, Set.of(), Set.of(1L)))).extracting(CatalogVideo::getTitle)
                .containsExactly("A", "B", "C", "D");
    }

    @Test
    void heading_hasThePlaceBeforeTheYear() {
        assertThat(group.getHeading()).isEqualTo("Folkemødet Allinge 2025");
    }

    @Test
    void heading_withoutLocation_isTheEventTitle() {
        YearVideoGroup noPlace = new YearVideoGroup(1L, 2025, "Folkemødet 2025", " ", new BigDecimal("299.00"), List.of());

        assertThat(noPlace.getHeading()).isEqualTo("Folkemødet 2025");
    }
}
