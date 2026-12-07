package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.CatalogVideo;
import com.example.livestreambackend.dto.MyTalks;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.service.SpeakerAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MyTalksController.class)
@Import(SecurityConfig.class)
class MyTalksControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpeakerAccountService speakerAccountService;

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/my-talks"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(speakerAccountService);
    }

    @Test
    void linkedSpeaker_seesOwnVideos_linkingToThePlayer() throws Exception {
        CatalogVideo video = new CatalogVideo(7L, "Klimadebat", "Om klima", List.of(new SpeakerRef(1L, "Anna Holm")),
                45, new BigDecimal("49.00"), null, true, 1200, LocalDateTime.now().minusDays(3));
        when(speakerAccountService.getMyTalks("anna@example.com"))
                .thenReturn(MyTalks.of(1L, "Anna Holm", "Klimaforsker", null, List.of(video)));

        mockMvc.perform(get("/my-talks").with(user("anna@example.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("my-talks"))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(containsString("href=\"/videos/7/watch\"")))
                .andExpect(content().string(containsString("1,2 t. visninger")))
                .andExpect(content().string(not(containsString("lock-badge"))));
    }

    @Test
    void notLinked_unverified_isSentToMinKonto() throws Exception {
        when(speakerAccountService.getMyTalks("per@example.com")).thenReturn(MyTalks.notLinked(false));

        mockMvc.perform(get("/my-talks").with(user("per@example.com")))
                .andExpect(content().string(containsString("ikke koblet til en talerprofil")))
                .andExpect(content().string(containsString("href=\"/account\"")));
    }

    @Test
    void notLinked_verified_isSentToTheSpeakerList() throws Exception {
        when(speakerAccountService.getMyTalks("per@example.com")).thenReturn(MyTalks.notLinked(true));

        mockMvc.perform(get("/my-talks").with(user("per@example.com")))
                .andExpect(content().string(containsString("Gør krav på profilen")))
                .andExpect(content().string(containsString("Find din profil")));
    }
}
