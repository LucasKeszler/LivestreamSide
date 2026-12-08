package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.ClaimState;
import com.example.livestreambackend.dto.SpeakerProfile;
import com.example.livestreambackend.exception.SpeakerClaimException;
import com.example.livestreambackend.service.SpeakerAccountService;
import com.example.livestreambackend.service.VideoSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SpeakerClaimController.class)
@Import(SecurityConfig.class)
class SpeakerClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpeakerAccountService speakerAccountService;

    @MockitoBean
    private VideoSearchService videoSearchService;

    @BeforeEach
    void setUp() {
        when(videoSearchService.getSpeakerProfile(1L))
                .thenReturn(new SpeakerProfile(1L, "Anna Holm", "Klimaforsker", null, null, List.of(), false));
    }

    @Test
    void guest_mustLogIn_soTheClaimPageIsNotPublic() throws Exception {
        mockMvc.perform(get("/speakers/1/claim"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(speakerAccountService);
    }

    @Test
    void userWhoCanClaim_seesTheForm() throws Exception {
        when(speakerAccountService.getClaimState("per@example.com", 1L)).thenReturn(ClaimState.CAN_CLAIM);

        mockMvc.perform(get("/speakers/1/claim").with(user("per@example.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("speaker-claim"))
                .andExpect(content().string(containsString("Anna Holm")))
                .andExpect(content().string(containsString("Send anmodning")));
    }

    @Test
    void userWhoCannotClaim_isSentBackToTheProfile() throws Exception {
        when(speakerAccountService.getClaimState("per@example.com", 1L)).thenReturn(ClaimState.VERIFY_EMAIL);

        mockMvc.perform(get("/speakers/1/claim").with(user("per@example.com")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/speakers/1"));
    }

    @Test
    void send_usesTheLoggedInEmail_andReturnsToTheProfile() throws Exception {
        mockMvc.perform(post("/speakers/1/claim").with(user("per@example.com")).with(csrf())
                        .param("message", "Jeg holdt klimadebatten i 2025."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/speakers/1?claimed"));

        verify(speakerAccountService).requestClaim("per@example.com", 1L, "Jeg holdt klimadebatten i 2025.");
    }

    @Test
    void rejectedByTheService_showsTheReason() throws Exception {
        doThrow(new SpeakerClaimException("Du har allerede sendt en anmodning om denne profil. Admin ser på den."))
                .when(speakerAccountService).requestClaim(eq("per@example.com"), eq(1L), any());

        mockMvc.perform(post("/speakers/1/claim").with(user("per@example.com")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("speaker-claim"))
                .andExpect(content().string(containsString("Du har allerede sendt en anmodning")));
    }

    @Test
    void tooLongMessage_showsAnError_andSendsNothing() throws Exception {
        mockMvc.perform(post("/speakers/1/claim").with(user("per@example.com")).with(csrf())
                        .param("message", "x".repeat(501)))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "message"));

        verify(speakerAccountService, never()).requestClaim(any(), any(), any());
    }
}
