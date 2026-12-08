package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.exception.InvalidResetTokenException;
import com.example.livestreambackend.service.PasswordResetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PasswordResetController.class)
@Import(SecurityConfig.class)
class PasswordResetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @Test
    void forgotPasswordPage_isPublic() throws Exception {
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("forgot-password"));
    }

    @Test
    void postForgotPassword_requestsResetAndShowsSameMessageAlways() throws Exception {
        mockMvc.perform(post("/forgot-password").with(csrf()).param("email", "mads@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/forgot-password?sent"));

        verify(passwordResetService).requestReset("mads@example.com");
    }

    @Test
    void postForgotPassword_invalidEmail_showsError() throws Exception {
        mockMvc.perform(post("/forgot-password").with(csrf()).param("email", "ikke-en-mail"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "email"));

        verifyNoInteractions(passwordResetService);
    }

    @Test
    void resetPage_validToken_showsForm() throws Exception {
        when(passwordResetService.isTokenValid("abc")).thenReturn(true);

        mockMvc.perform(get("/reset-password").param("token", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("reset-password"));
    }

    @Test
    void resetPage_invalidToken_showsInvalidPage() throws Exception {
        mockMvc.perform(get("/reset-password").param("token", "forkert"))
                .andExpect(status().isOk())
                .andExpect(view().name("reset-password-invalid"));
    }

    @Test
    void postReset_valid_changesPasswordAndRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "abc")
                        .param("password", "nyKode123")
                        .param("confirmPassword", "nyKode123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?reset"));

        verify(passwordResetService).resetPassword("abc", "nyKode123");
    }

    @Test
    void postReset_passwordsDiffer_showsErrorAndChangesNothing() throws Exception {
        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "abc")
                        .param("password", "nyKode123")
                        .param("confirmPassword", "andenKode"))
                .andExpect(status().isOk())
                .andExpect(view().name("reset-password"))
                .andExpect(model().attributeHasFieldErrors("form", "confirmPassword"));

        verify(passwordResetService, never()).resetPassword(anyString(), anyString());
    }

    @Test
    void postReset_expiredToken_showsInvalidPage() throws Exception {
        doThrow(new InvalidResetTokenException()).when(passwordResetService).resetPassword("gammel", "nyKode123");

        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "gammel")
                        .param("password", "nyKode123")
                        .param("confirmPassword", "nyKode123"))
                .andExpect(status().isOk())
                .andExpect(view().name("reset-password-invalid"));
    }
}
