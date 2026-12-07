package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.MethodSecurityConfig;
import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.ReportedComment;
import com.example.livestreambackend.service.CommentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminCommentReportController.class)
@Import({SecurityConfig.class, MethodSecurityConfig.class})
class AdminCommentReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommentService commentService;

    private static ReportedComment spam() {
        return new ReportedComment(5L, 1L, "Klimadebat", "Mads", "mads@example.com", "Køb billige ure", false,
                "for 2 dage siden", 2, List.of("Spam eller reklame (2)"), "for 1 time siden");
    }

    @Test
    void admin_seesTheReportedComments_withActions() throws Exception {
        when(commentService.getReportedComments()).thenReturn(List.of(spam()));

        mockMvc.perform(get("/admin/comment-reports").with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/comment-reports"))
                .andExpect(content().string(stringContainsInOrder("Køb billige ure", "Mads", "mads@example.com",
                        "/videos/1/watch#comment-5", "Klimadebat", "2 gange", "Spam eller reklame (2)")))
                .andExpect(content().string(containsString("action=\"/admin/comment-reports/5/delete\"")))
                .andExpect(content().string(containsString("action=\"/admin/comment-reports/5/dismiss\"")));
    }

    @Test
    void withoutReports_saysSo() throws Exception {
        when(commentService.getReportedComments()).thenReturn(List.of());

        mockMvc.perform(get("/admin/comment-reports").with(user("admin@example.com").roles("ADMIN")))
                .andExpect(content().string(containsString("Der er ingen rapporterede kommentarer.")));
    }

    @Test
    void redDot_showsTheNumberOfReportedComments() throws Exception {
        when(commentService.getReportedComments()).thenReturn(List.of(spam()));
        when(commentService.countReportedComments()).thenReturn(3L);

        mockMvc.perform(get("/admin/comment-reports").with(user("admin@example.com").roles("ADMIN")))
                .andExpect(content().string(stringContainsInOrder("Rapporteringer", "tab-badge", ">3<")))
                .andExpect(content().string(containsString("Profilmenu, 3 nye")));
    }

    @Test
    void user_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/comment-reports").with(user("mads@example.com")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(commentService);
    }

    @Test
    void delete_deletesTheComment() throws Exception {
        mockMvc.perform(post("/admin/comment-reports/5/delete").with(user("admin@example.com").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/comment-reports?deleted"));

        verify(commentService).deleteReportedComment(5L);
    }

    @Test
    void dismiss_removesTheReports() throws Exception {
        mockMvc.perform(post("/admin/comment-reports/5/dismiss").with(user("admin@example.com").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/comment-reports?dismissed"));

        verify(commentService).dismissReports(5L);
    }

    @Test
    void user_cannotDelete() throws Exception {
        mockMvc.perform(post("/admin/comment-reports/5/delete").with(user("mads@example.com")).with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(commentService);
    }
}
