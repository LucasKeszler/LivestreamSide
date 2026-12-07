package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.service.EmailVerificationService;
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

@WebMvcTest(EmailVerificationController.class)
@Import(SecurityConfig.class)
class EmailVerificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmailVerificationService emailVerificationService;

    @Test
    void validLink_isPublic_andShowsTheConfirmation() throws Exception {
        when(emailVerificationService.verify("abc")).thenReturn(true);

        mockMvc.perform(get("/verify-email").param("token", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("email-verified"))
                .andExpect(content().string(containsString("Din e-mail er bekræftet")));
    }

    @Test
    void invalidOrUsedLink_showsTheErrorPage() throws Exception {
        when(emailVerificationService.verify(any())).thenReturn(false);

        mockMvc.perform(get("/verify-email").param("token", "brugt"))
                .andExpect(status().isOk())
                .andExpect(view().name("email-verification-invalid"))
                .andExpect(content().string(containsString("ugyldigt, allerede brugt eller udløbet")));
    }

    @Test
    void missingToken_showsTheErrorPage() throws Exception {
        mockMvc.perform(get("/verify-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("email-verification-invalid"));
    }

    @Test
    void resendPage_isPublic() throws Exception {
        mockMvc.perform(get("/verify-email/resend"))
                .andExpect(status().isOk())
                .andExpect(view().name("verify-email-resend"));
    }

    @Test
    void resend_withoutLogin_sendsANewLink_andAnswersTheSameForEveryEmail() throws Exception {
        mockMvc.perform(post("/verify-email/resend").with(csrf()).param("email", "ny@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email/resend?sent"));

        verify(emailVerificationService).resendVerification("ny@example.com");

        mockMvc.perform(get("/verify-email/resend").param("sent", ""))
                .andExpect(content().string(containsString("Hvis der findes en konto med e-mailen")));
    }
}
