package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.NotificationRow;
import com.example.livestreambackend.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * The "Notifikationer" page and the red dot in the header (NotificationAdvice runs in this slice
 * because NotificationService is a bean here).
 */
@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/notifications"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(notificationService, never()).openNotifications(any());
    }

    @Test
    void user_seesTheNotifications_newOnesHighlighted_withALink() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        when(notificationService.openNotifications("mads@example.com")).thenReturn(List.of(
                new NotificationRow("Din talerprofil er godkendt", "Admin har godkendt, at du er Mette Lund.",
                        "/my-talks", now.minusMinutes(5), true, now),
                new NotificationRow("Gammel besked", "Tekst", null, now.minusDays(3), false, now)));

        mockMvc.perform(get("/notifications").with(user("mads@example.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("notifications"))
                .andExpect(content().string(containsString("Din talerprofil er godkendt")))
                .andExpect(content().string(containsString("notification-unread")))
                .andExpect(content().string(containsString("href=\"/my-talks\"")))
                .andExpect(content().string(containsString("for 5 minutter siden")));
    }

    @Test
    void noNotifications_showsAMessage() throws Exception {
        when(notificationService.openNotifications("mads@example.com")).thenReturn(List.of());

        mockMvc.perform(get("/notifications").with(user("mads@example.com")))
                .andExpect(content().string(containsString("Du har ingen notifikationer endnu.")));
    }

    @Test
    void notificationsPage_showsNoRedDot_becauseOpeningItReadsThem() throws Exception {
        when(notificationService.countUnread("mads@example.com")).thenReturn(2L);
        when(notificationService.openNotifications("mads@example.com")).thenReturn(List.of());

        mockMvc.perform(get("/notifications").with(user("mads@example.com")))
                .andExpect(content().string(not(containsString("notification-badge"))));
    }
}
