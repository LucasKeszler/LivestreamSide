package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.CommentSection;
import com.example.livestreambackend.dto.CommentView;
import com.example.livestreambackend.dto.VideoPlayback;
import com.example.livestreambackend.dto.VideoPlayback.AccessType;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.service.CommentService;
import com.example.livestreambackend.service.VideoPlaybackService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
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

    @MockitoBean
    private CommentService commentService;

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

    // --- Comments ---

    @Test
    void withAccess_showsCommentsNewestFirst_withVerifiedCheck_speakerLabel_andDeleteOnlyWhereAllowed() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L)).thenReturn(playback(AccessType.SINGLE_VIDEO, true, SIGNED_URL));
        when(commentService.getComments(EMAIL, 1L)).thenReturn(new CommentSection(1L, true, java.util.List.of(
                new CommentView(5L, "Anna Holm", true, true, "Tak fordi I kom!", "for 1 time siden", false,
                        3, true, true, false, java.util.List.of(
                        new CommentView(6L, "Per", false, false, "Enig!", "for 5 minutter siden", false,
                                0, false, true, true, java.util.List.of()))),
                new CommentView(4L, "Mads", false, false, "God debat", "for 2 dage siden", true,
                        0, false, false, false, java.util.List.of()))));

        String html = mockMvc.perform(get("/videos/1/watch").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("3 kommentarer", "action=\"/videos/1/comments\"",
                        "Anna Holm", "verified-check", "Taler i", "for 1 time siden", "Tak fordi I kom!",
                        // The reply is under Anna's comment
                        "id=\"comment-6\"", "Per", "Enig!",
                        "Mads", "God debat")))
                .andReturn().getResponse().getContentAsString();
        // Only Mads' own comment can be deleted
        org.assertj.core.api.Assertions.assertThat(html).contains("action=\"/videos/1/comments/4/delete\"")
                .doesNotContain("/videos/1/comments/5/delete");
    }

    @Test
    void withAccess_withoutComments_invitesToWriteTheFirst() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L)).thenReturn(playback(AccessType.YEAR_PASS, true, SIGNED_URL));
        when(commentService.getComments(EMAIL, 1L)).thenReturn(new CommentSection(1L, true, java.util.List.of()));

        mockMvc.perform(get("/videos/1/watch").with(user(EMAIL)))
                .andExpect(content().string(containsString("Ingen kommentarer endnu. Skriv den første!")))
                .andExpect(content().string(containsString("Kommentér")));
    }

    @Test
    void withoutAccess_showsNoComments() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L)).thenReturn(playback(AccessType.NONE, true, null));
        when(commentService.getComments(EMAIL, 1L)).thenReturn(CommentSection.locked(1L));

        mockMvc.perform(get("/videos/1/watch").with(user(EMAIL)))
                .andExpect(content().string(not(containsString("id=\"comments\""))))
                .andExpect(content().string(not(containsString("Kommentér"))));
    }

    @Test
    void comment_hasLikeReplyAndReportActions_andShowsWhatTheViewerHasDone() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L)).thenReturn(playback(AccessType.SINGLE_VIDEO, true, SIGNED_URL));
        when(commentService.getComments(EMAIL, 1L)).thenReturn(new CommentSection(1L, true, java.util.List.of(
                new CommentView(5L, "Anna Holm", true, true, "Tak!", "lige nu", false, 3, true, true, false,
                        java.util.List.of()),
                new CommentView(4L, "Per", false, false, "Hej", "lige nu", false, 0, false, true, true,
                        java.util.List.of()),
                new CommentView(3L, "Mads", false, false, "Min egen", "lige nu", true, 0, false, false, false,
                        java.util.List.of()))));

        String html = mockMvc.perform(get("/videos/1/watch").with(user(EMAIL)))
                .andReturn().getResponse().getContentAsString();

        org.assertj.core.api.Assertions.assertThat(html)
                // Like: Anna's comment is liked by the viewer and has 3 likes
                .contains("action=\"/videos/1/comments/5/like\"")
                .contains("aria-pressed=\"true\"")
                .contains("is-liked")
                // Reply: a hidden parentId per comment
                .contains("name=\"parentId\" value=\"5\"")
                // Report: a form with the reasons on others' comments; "Rapporteret" when already reported
                .contains("action=\"/videos/1/comments/5/report\"")
                .contains("Spam eller reklame")
                .contains("Rapporteret")
                .doesNotContain("/videos/1/comments/4/report")
                .doesNotContain("/videos/1/comments/3/report");
    }

    @Test
    void afterReporting_showsThanks() throws Exception {
        when(videoPlaybackService.getPlayback(EMAIL, 1L)).thenReturn(playback(AccessType.SINGLE_VIDEO, true, SIGNED_URL));
        when(commentService.getComments(EMAIL, 1L)).thenReturn(new CommentSection(1L, true, java.util.List.of()));

        mockMvc.perform(get("/videos/1/watch").param("reported", "").with(user(EMAIL)))
                .andExpect(content().string(containsString("Vi har modtaget din rapportering")));
    }
}
