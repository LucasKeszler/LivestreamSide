package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.AccountOverview;
import com.example.livestreambackend.service.EmailVerificationService;
import com.example.livestreambackend.service.SpeakerAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
@Import(SecurityConfig.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpeakerAccountService speakerAccountService;

    @MockitoBean
    private EmailVerificationService emailVerificationService;

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/account"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(speakerAccountService);
    }

    @Test
    void unverifiedUser_seesNotVerified_andTheResendButton() throws Exception {
        when(speakerAccountService.getAccountOverview("per@example.com"))
                .thenReturn(new AccountOverview("Per Olsen", "per@example.com", false, false, null, null));

        mockMvc.perform(get("/account").with(user("per@example.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("account"))
                .andExpect(content().string(containsString("Ikke bekræftet")))
                .andExpect(content().string(containsString("action=\"/account/resend-verification\"")))
                .andExpect(content().string(containsString("Ikke koblet til en talerprofil")))
                .andExpect(content().string(not(containsString("verified-check"))));
    }

    @Test
    void linkedSpeaker_seesTheProfileLink() throws Exception {
        when(speakerAccountService.getAccountOverview("anna@example.com"))
                .thenReturn(new AccountOverview("Anna Holm", "anna@example.com", true, false, 1L, "Anna Holm"));

        mockMvc.perform(get("/account").with(user("anna@example.com")))
                .andExpect(content().string(containsString("Bekræftet")))
                .andExpect(content().string(containsString("href=\"/speakers/1\"")))
                .andExpect(content().string(containsString("Verificeret taler</span>")))
                .andExpect(content().string(not(containsString("action=\"/account/resend-verification\""))));
    }

    @Test
    void resend_usesTheLoggedInEmail() throws Exception {
        mockMvc.perform(post("/account/resend-verification").with(user("per@example.com")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?sent"));

        verify(emailVerificationService).resendVerification("per@example.com");
    }
}
