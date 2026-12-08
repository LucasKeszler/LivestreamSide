package com.example.livestreambackend.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ViewCountTest {

    @Test
    void noViews_andOneView() {
        assertThat(ViewCount.label(0)).isEqualTo("Ingen visninger");
        assertThat(ViewCount.label(1)).isEqualTo("1 visning");
    }

    @Test
    void underAThousand_isTheExactNumber() {
        assertThat(ViewCount.label(845)).isEqualTo("845 visninger");
    }

    @Test
    void thousands_areShortenedAndRoundedDown_likeYouTube() {
        assertThat(ViewCount.label(1_000)).isEqualTo("1 t. visninger");
        assertThat(ViewCount.label(1_299)).isEqualTo("1,2 t. visninger");
        assertThat(ViewCount.label(45_900)).isEqualTo("45 t. visninger");
    }

    @Test
    void millions_areShortened() {
        assertThat(ViewCount.label(3_480_000)).isEqualTo("3,4 mio. visninger");
        assertThat(ViewCount.label(12_000_000)).isEqualTo("12 mio. visninger");
    }
}
