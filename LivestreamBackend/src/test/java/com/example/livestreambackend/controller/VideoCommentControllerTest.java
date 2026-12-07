package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.CommentSection;
import com.example.livestreambackend.dto.CommentView;
import com.example.livestreambackend.dto.VideoPlayback;
import com.example.livestreambackend.dto.VideoPlayback.AccessType;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.ReportReason;
import com.example.livestreambackend.service.CommentService;
import com.example.livestreambackend.service.VideoPlaybackService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VideoCommentController.class)
@Import(SecurityConfig.class)
class VideoCommentControllerTest {

    private static final String EMAIL = "mads@example.com";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommentService commentService;

    @MockitoBean
    private VideoPlaybackService videoPlaybackService;

    private void pageCanBeShownAgain() {
        when(videoPlaybackService.getPlayback(EMAIL, 1L)).thenReturn(
                new VideoPlayback(1L, "Klimadebat", 10L, 2026, "Folkemødet 2026", AccessType.SINGLE_VIDEO, true, "/x"));
        when(commentService.getComments(EMAIL, 1L)).thenReturn(new CommentSection(1L, true, List.of()));
    }

    @Test
    void guest_isRedirectedToLogin_andNothingIsSaved() throws Exception {
        mockMvc.perform(post("/videos/1/comments").with(csrf()).param("text", "Hej"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(commentService);
    }

    @Test
    void withoutCsrf_isRejected() throws Exception {
        mockMvc.perform(post("/videos/1/comments").with(user(EMAIL)).param("text", "Hej"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(commentService);
    }

    @Test
    void addComment_savesWithTheLoggedInEmail_andGoesToTheNewComment() throws Exception {
        when(commentService.addComment(EMAIL, 1L, null, "God debat")).thenReturn(42L);

        mockMvc.perform(post("/videos/1/comments").with(user(EMAIL)).with(csrf()).param("text", "God debat"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/videos/1/watch#comment-42"));
    }

    @Test
    void reply_sendsTheParentId() throws Exception {
        when(commentService.addComment(EMAIL, 1L, 5L, "Enig")).thenReturn(43L);

        mockMvc.perform(post("/videos/1/comments").with(user(EMAIL)).with(csrf())
                        .param("text", "Enig").param("parentId", "5"))
                .andExpect(redirectedUrl("/videos/1/watch#comment-43"));
    }

    @Test
    void blankReply_showsTheErrorAtTheReplyForm_whichIsOpen() throws Exception {
        pageCanBeShownAgain();
        when(commentService.getComments(EMAIL, 1L)).thenReturn(new CommentSection(1L, true, List.of(
                new CommentView(5L, "Anna", false, false, "Spørg løs", "lige nu", false, 0, false, true, false,
                        List.of()))));

        String html = mockMvc.perform(post("/videos/1/comments").with(user(EMAIL)).with(csrf())
                        .param("text", " ").param("parentId", "5"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // The reply form for comment 5 is open and has the error; the main field has none
        org.assertj.core.api.Assertions.assertThat(html)
                .containsPattern("<details class=\"comment-reply\"\\s+open")
                .containsPattern("(?s)reply-5.*Skriv en kommentar</p>");
        org.assertj.core.api.Assertions.assertThat(html.indexOf("class=\"error\""))
                .isGreaterThan(html.indexOf("id=\"comment-5\""));
    }

    @Test
    void blankComment_showsThePageAgainWithAnError_andSavesNothing() throws Exception {
        pageCanBeShownAgain();

        mockMvc.perform(post("/videos/1/comments").with(user(EMAIL)).with(csrf()).param("text", "   "))
                .andExpect(status().isOk())
                .andExpect(view().name("video-playback"))
                .andExpect(content().string(containsString("Skriv en kommentar")))
                .andExpect(content().string(containsString("class=\"error\"")));

        verify(commentService, never()).addComment(anyString(), anyLong(), any(), any());
    }

    @Test
    void tooLongComment_showsAnError() throws Exception {
        pageCanBeShownAgain();

        mockMvc.perform(post("/videos/1/comments").with(user(EMAIL)).with(csrf()).param("text", "a".repeat(1001)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kommentaren må højst være 1000 tegn")));

        verify(commentService, never()).addComment(anyString(), anyLong(), any(), any());
    }

    @Test
    void withoutAccessToTheVideo_isForbidden() throws Exception {
        when(commentService.addComment(EMAIL, 1L, null, "Hej")).thenThrow(new AccessDeniedException("nej"));

        mockMvc.perform(post("/videos/1/comments").with(user(EMAIL)).with(csrf()).param("text", "Hej"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownVideo_gives404() throws Exception {
        when(commentService.addComment(EMAIL, 99L, null, "Hej")).thenThrow(new NotFoundException("nope"));

        mockMvc.perform(post("/videos/99/comments").with(user(EMAIL)).with(csrf()).param("text", "Hej"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteComment_goesBackToTheCommentsOfTheCommentsVideo() throws Exception {
        when(commentService.deleteComment(EMAIL, 5L)).thenReturn(1L);

        mockMvc.perform(post("/videos/1/comments/5/delete").with(user(EMAIL)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/videos/1/watch#comments"));
    }

    @Test
    void deleteSomeoneElsesComment_isForbidden() throws Exception {
        when(commentService.deleteComment(EMAIL, 5L)).thenThrow(new AccessDeniedException("nej"));

        mockMvc.perform(post("/videos/1/comments/5/delete").with(user(EMAIL)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void like_togglesTheLike_andGoesBackToTheComment() throws Exception {
        when(commentService.toggleLike(EMAIL, 5L)).thenReturn(1L);

        mockMvc.perform(post("/videos/1/comments/5/like").with(user(EMAIL)).with(csrf()))
                .andExpect(redirectedUrl("/videos/1/watch#comment-5"));

        verify(commentService).toggleLike(EMAIL, 5L);
    }

    @Test
    void like_byGuest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(post("/videos/1/comments/5/like").with(csrf()))
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(commentService);
    }

    @Test
    void report_withReason_isSaved_andThanksTheUser() throws Exception {
        when(commentService.reportComment(EMAIL, 5L, ReportReason.SPAM)).thenReturn(1L);

        mockMvc.perform(post("/videos/1/comments/5/report").with(user(EMAIL)).with(csrf()).param("reason", "SPAM"))
                .andExpect(redirectedUrl("/videos/1/watch?reported#comment-5"));

        verify(commentService).reportComment(EMAIL, 5L, ReportReason.SPAM);
    }

    @Test
    void report_withoutReason_asksForOne_andSavesNothing() throws Exception {
        mockMvc.perform(post("/videos/1/comments/5/report").with(user(EMAIL)).with(csrf()))
                .andExpect(redirectedUrl("/videos/1/watch?reportMissingReason#comment-5"));

        verifyNoInteractions(commentService);
    }

    @Test
    void report_ownComment_savesNothing_andGoesBack() throws Exception {
        when(commentService.reportComment(EMAIL, 5L, ReportReason.SPAM))
                .thenThrow(new IllegalArgumentException("Du kan ikke rapportere din egen kommentar"));

        mockMvc.perform(post("/videos/1/comments/5/report").with(user(EMAIL)).with(csrf()).param("reason", "SPAM"))
                .andExpect(redirectedUrl("/videos/1/watch#comment-5"));
    }
}
