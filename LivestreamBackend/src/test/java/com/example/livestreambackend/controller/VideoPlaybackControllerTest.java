package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.VideoPlayback;
import com.example.livestreambackend.dto.VideoPlayback.AccessType;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.service.VideoPlaybackService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VideoPlaybackController.class)
@Import(SecurityConfig.class)
class VideoPlaybackControllerTest {

    private static final String EMAIL = "mads@example.com";
    private static final String SIGNED_URL = "/test-stream/ref-1?expires=123&token=abc";

    @Autowired
    private MockMvc mockMvc;

    // The service is a mock, so no database is needed.
    @MockitoBean
    private VideoPlaybackService videoPlaybackService;

    private static VideoPlayback playback(AccessType accessType, boolean available, String url) {
        return new VideoPlayback(1L, "Klimadebat", 10L, 2026, "Folkemødet 2026", accessType, available, url);
    }

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/videos/1/watch"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(videoPlaybackService);
    }

    @Test
    void withYearPass_showsPlayerAndViaYearPass() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L))
                .thenReturn(playback(AccessType.YEAR_PASS, true, SIGNED_URL));

        mockMvc.perform(get("/videos/1/watch").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(view().name("video-playback"))
                .andExpect(content().string(containsString("<iframe")))
                .andExpect(content().string(containsString("/test-stream/ref-1?expires=123&amp;token=abc")))
                .andExpect(content().string(containsString("Via årspas")))
                .andExpect(content().string(not(containsString("Køb video"))));
    }

    @Test
    void withSinglePurchase_showsViaSinglePurchase() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L))
                .thenReturn(playback(AccessType.SINGLE_VIDEO, true, SIGNED_URL));

        mockMvc.perform(get("/videos/1/watch").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Via enkeltkøb")));
    }

    @Test
    void withoutAccess_showsLockedPlayerAndBuyLinks_butNoPlayer() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L))
                .thenReturn(playback(AccessType.NONE, true, null));

        mockMvc.perform(get("/videos/1/watch").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("<iframe"))))
                .andExpect(content().string(not(containsString("test-stream"))))
                .andExpect(content().string(containsString("/checkout/video/1")))
                .andExpect(content().string(containsString("/checkout/year-pass/10")));
    }

    @Test
    void withAccess_butNotUploaded_showsMessage() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L))
                .thenReturn(playback(AccessType.YEAR_PASS, false, null));

        mockMvc.perform(get("/videos/1/watch").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ikke lagt op endnu")))
                .andExpect(content().string(not(containsString("<iframe"))));
    }

    @Test
    void unknownVideo_gives404() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 99L)).thenThrow(new NotFoundException("nope"));

        mockMvc.perform(get("/videos/99/watch").with(user(EMAIL)))
                .andExpect(status().isNotFound())
                .andExpect(view().name("video-not-found"));
    }
}
