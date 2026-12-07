package com.example.livestreambackend.dto;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class VideoAccessTest {

    @Test
    void ownVideo_canBeWatched_withoutPurchaseOrYearPass() {
        VideoAccess access = new VideoAccess(false, Set.of(), Set.of(), Set.of(7L));

        assertThat(access.canWatch(7L, 1L)).isTrue();
        assertThat(access.isOwnVideo(7L)).isTrue();
        assertThat(access.canWatch(8L, 1L)).isFalse();
    }

    @Test
    void oldConstructor_hasNoOwnVideos() {
        VideoAccess access = new VideoAccess(false, Set.of(3L), Set.of(2L));

        assertThat(access.isOwnVideo(3L)).isFalse();
        assertThat(access.canWatch(3L, 1L)).isTrue();
        assertThat(access.canWatch(4L, 2L)).isTrue();
        assertThat(access.canWatch(4L, 1L)).isFalse();
    }
}
