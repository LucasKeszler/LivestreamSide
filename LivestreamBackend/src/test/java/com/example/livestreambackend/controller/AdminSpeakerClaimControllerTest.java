package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.MethodSecurityConfig;
import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.AdminClaimRow;
import com.example.livestreambackend.exception.SpeakerClaimException;
import com.example.livestreambackend.service.SpeakerAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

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

@WebMvcTest(AdminSpeakerClaimController.class)
@Import({SecurityConfig.class, MethodSecurityConfig.class})
class AdminSpeakerClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpeakerAccountService speakerAccountService;

    private static RequestPostProcessor admin() {
        return user("admin@example.com").roles("ADMIN");
    }

    @Test
    void onlyAdmin_hasAccess() throws Exception {
        mockMvc.perform(get("/admin/speaker-claims").with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/speaker-claims/5/approve").with(user("kunde@example.com").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(speakerAccountService);
    }

    @Test
    void admin_seesThePendingClaims() throws Exception {
        when(speakerAccountService.getPendingClaims()).thenReturn(List.of(new AdminClaimRow(5L, "Per Olsen",
                "per@example.com", 1L, "Anna Holm", "Klimaforsker", "Jeg holdt klimadebatten.",
                LocalDateTime.of(2026, 12, 7, 10, 30))));

        mockMvc.perform(get("/admin/speaker-claims").with(admin()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/speaker-claims"))
                .andExpect(content().string(containsString("per@example.com")))
                .andExpect(content().string(containsString("Jeg holdt klimadebatten.")))
                .andExpect(content().string(containsString("07-12-2026 10:30")))
                .andExpect(content().string(containsString("action=\"/admin/speaker-claims/5/approve\"")))
                .andExpect(content().string(containsString("action=\"/admin/speaker-claims/5/reject\"")));
    }

    @Test
    void noClaims_showsAMessage() throws Exception {
        when(speakerAccountService.getPendingClaims()).thenReturn(List.of());

        mockMvc.perform(get("/admin/speaker-claims").with(admin()))
                .andExpect(content().string(containsString("Der er ingen anmodninger, der venter.")));
    }

    @Test
    void approve_and_reject_redirectWithAMessage() throws Exception {
        mockMvc.perform(post("/admin/speaker-claims/5/approve").with(admin()).with(csrf()))
                .andExpect(redirectedUrl("/admin/speaker-claims?approved"));
        mockMvc.perform(post("/admin/speaker-claims/6/reject").with(admin()).with(csrf()))
                .andExpect(redirectedUrl("/admin/speaker-claims?rejected"));

        verify(speakerAccountService).approveClaim(5L);
        verify(speakerAccountService).rejectClaim(6L);
    }

    @Test
    void approveThatIsNotAllowed_showsTheReason() throws Exception {
        doThrow(new SpeakerClaimException("Profilen er allerede koblet til en anden konto. Afvis anmodningen."))
                .when(speakerAccountService).approveClaim(5L);

        mockMvc.perform(post("/admin/speaker-claims/5/approve").with(admin()).with(csrf()))
                .andExpect(redirectedUrl("/admin/speaker-claims"))
                .andExpect(flash().attribute("errorMessage",
                        "Profilen er allerede koblet til en anden konto. Afvis anmodningen."));
    }

    // ---------- Red dot on "Anmodninger" ----------

    @Test
    void waitingClaims_giveARedDot_onTheAdminTab_inTheMenu_andOnTheProfileIcon() throws Exception {
        when(speakerAccountService.getPendingClaims()).thenReturn(List.of());
        when(speakerAccountService.countPendingClaims()).thenReturn(3L);

        mockMvc.perform(get("/admin/speaker-claims").with(admin()))
                .andExpect(content().string(containsString("aria-label=\"Profilmenu, 3 nye\"")))
                .andExpect(content().string(containsString("notification-badge profile-badge\" aria-hidden=\"true\">3</span>")))
                .andExpect(content().string(containsString("class=\"notification-badge tab-badge\">3</span>")))
                .andExpect(content().string(containsString("class=\"notification-badge\">3</span>")));
    }

    @Test
    void noWaitingClaims_noRedDot() throws Exception {
        when(speakerAccountService.getPendingClaims()).thenReturn(List.of());
        when(speakerAccountService.countPendingClaims()).thenReturn(0L);

        mockMvc.perform(get("/admin/speaker-claims").with(admin()))
                .andExpect(content().string(not(containsString("notification-badge"))));
    }
}
