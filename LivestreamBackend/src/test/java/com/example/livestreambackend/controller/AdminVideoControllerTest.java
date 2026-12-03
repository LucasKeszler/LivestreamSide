package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.MethodSecurityConfig;
import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.AdminVideoRow;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.VideoReferenceAlreadyInUseException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.service.EventService;
import com.example.livestreambackend.service.VideoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminVideoController.class)
@Import({SecurityConfig.class, MethodSecurityConfig.class})
class AdminVideoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VideoService videoService;

    @MockitoBean
    private EventService eventService;

    @BeforeEach
    void setUp() {
        when(eventService.findAllEvents())
                .thenReturn(List.of(new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026)));
        when(videoService.findAllForAdmin())
                .thenReturn(List.of(new AdminVideoRow(1L, "Klimadebat", 2026, "Folkemødet 2026",
                        List.of("Mette Hansen"), new BigDecimal("49.00"), false)));
    }

    // --- Access ---

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/videos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void normalUser_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/videos").with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void normalUser_cannotCreateVideo() throws Exception {
        mockMvc.perform(validPost().with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());

        verify(videoService, never()).createVideo(any(), any(), any(), any(), any(), any(), any(), any());
    }

    // --- Admin ---

    @Test
    void admin_seesFormEventsAndExistingVideos() throws Exception {
        mockMvc.perform(get("/admin/videos").with(admin()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/videos"))
                .andExpect(model().attributeExists("form", "events", "videos"))
                .andExpect(content().string(containsString("Folkemødet 2026")))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(containsString("49,00 kr.")))
                .andExpect(content().string(containsString("Mangler videofil")));
    }

    @Test
    void admin_createsVideoAndIsRedirected() throws Exception {
        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/videos?created"));

        verify(videoService).createVideo(1L, "Klimadebat", "Debat om klima", 60,
                new BigDecimal("49.00"), "", List.of("Mette Hansen", " Lars Jensen"), "abc-123");
    }

    @Test
    void admin_invalidForm_showsErrors() throws Exception {
        mockMvc.perform(post("/admin/videos").with(admin()).with(csrf())
                        .param("eventId", "")
                        .param("title", "")
                        .param("price", "0")
                        .param("durationMinutes", "0")
                        .param("speakerNames", " , "))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/videos"))
                .andExpect(model().attributeHasFieldErrors("form", "eventId", "title", "price", "durationMinutes", "speakerNames"));

        verify(videoService, never()).createVideo(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void admin_unknownEvent_showsErrorOnEvent() throws Exception {
        when(videoService.createVideo(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new NotFoundException("Eventet findes ikke"));

        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "eventId"))
                .andExpect(content().string(containsString("Eventet findes ikke")));
    }

    @Test
    void admin_duplicateReference_showsErrorOnReference() throws Exception {
        when(videoService.createVideo(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new VideoReferenceAlreadyInUseException("Video-referencen bruges allerede af en anden video"));

        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "videoReference"))
                .andExpect(content().string(containsString("Video-referencen bruges allerede")));
    }

    private static MockHttpServletRequestBuilder validPost() {
        return post("/admin/videos").with(csrf())
                .param("eventId", "1")
                .param("title", "Klimadebat")
                .param("description", "Debat om klima")
                .param("durationMinutes", "60")
                .param("price", "49.00")
                .param("thumbnailUrl", "")
                .param("speakerNames", "Mette Hansen, Lars Jensen")
                .param("videoReference", "abc-123");
    }

    private static RequestPostProcessor admin() {
        return user("admin@example.com").roles("ADMIN");
    }
}
