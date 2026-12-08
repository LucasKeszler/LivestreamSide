package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.SpeakerInfo;
import com.example.livestreambackend.dto.VideoDetails;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.VideoCatalogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests the video details page (user story #4). The service is a mock, so no database is needed.
 */
@WebMvcTest(VideoController.class)
@Import(SecurityConfig.class)
class VideoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VideoCatalogService videoCatalogService;

    // Mock answers false by default, so nobody has access unless a test says so
    @MockitoBean
    private PurchaseService purchaseService;

    private VideoDetails details(boolean available) {
        return new VideoDetails(1L, "Klimadebat", "Debat om klima",
                List.of(new SpeakerInfo(5L, "Mette Hansen", "Journalist, DR")), 45, new BigDecimal("49.00"), available, "Folkemødet 2026",
                7L, new BigDecimal("299.00"), false);
    }

    @Test
    void guest_canSeeTheDetailsPage() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(details(true));

        mockMvc.perform(get("/videos/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("video"))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(containsString("Folkemødet 2026")))
                .andExpect(content().string(containsString("class=\"speaker-link\" href=\"/speakers/5\">Mette Hansen</a>")))
                .andExpect(content().string(containsString(", Journalist, DR")))
                .andExpect(content().string(containsString("49,00 kr.")))
                // A guest is asked to log in; the button opens the checkout page, which asks for login first
                // and then continues to the payment (LoginRedirectFlowTest)
                .andExpect(content().string(containsString("href=\"/checkout/video/1\">Log ind for at købe</a>")))
                .andExpect(content().string(not(containsString(">Køb video<"))));
    }

    @Test
    @WithMockUser
    void loggedInCustomer_seesBuyLinkToCheckout() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(details(true));

        mockMvc.perform(get("/videos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/checkout/video/1")));
    }

    @Test
    @WithMockUser
    void loggedInCustomer_isAlsoOfferedTheYearPass() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(details(true));

        mockMvc.perform(get("/videos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("299,00 kr.")))
                .andExpect(content().string(containsString("/checkout/year-pass/7")));
    }

    @Test
    void guest_seesYearPassPrice_andLogInToBuy_leadsToTheYearPassCheckout() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(details(true));

        mockMvc.perform(get("/videos/1"))
                .andExpect(content().string(containsString("299,00 kr.")))
                .andExpect(content().string(containsString("href=\"/checkout/year-pass/7\">Log ind for at købe</a>")))
                .andExpect(content().string(not(containsString(">Køb årspas<"))));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void customerWhoBoughtTheVideo_seesWatchButtonInsteadOfBuy() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(details(true));
        when(purchaseService.hasAccessToVideo("kunde@example.com", 1L)).thenReturn(true);

        mockMvc.perform(get("/videos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Du har adgang")))
                .andExpect(content().string(containsString("/videos/1/watch")))
                .andExpect(content().string(not(containsString("/checkout/"))))
                .andExpect(content().string(not(containsString("Som administrator"))));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void admin_seesNoBuyButtons_onlyAWatchLink() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(details(true));
        when(purchaseService.hasAccessToVideo("admin@example.com", 1L)).thenReturn(true);

        mockMvc.perform(get("/videos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/videos/1/watch")))
                .andExpect(content().string(not(containsString("/checkout/"))))
                .andExpect(content().string(not(containsString("Køb video"))));
    }

    @Test
    @WithMockUser
    void videoNotUploadedYet_showsComingSoonAndNoBuyLink() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(details(false));

        mockMvc.perform(get("/videos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("kommer snart")))
                .andExpect(content().string(not(containsString("/checkout/video/1"))));
    }

    @Test
    void unknownVideo_gives404() throws Exception {
        when(videoCatalogService.getVideoDetails(99L)).thenThrow(new NotFoundException("Video not found: 99"));

        mockMvc.perform(get("/videos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void pagesBelowAVideo_areNotPublic() throws Exception {
        // "/videos/*" only opens the details page itself; anything deeper, like the
        // playback page /videos/{id}/watch (user story #13), still requires login.
        mockMvc.perform(get("/videos/1/watch"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // --- Hidden videos (user story #18) ---

    private VideoDetails hiddenDetails() {
        return new VideoDetails(1L, "Klimadebat", "Debat om klima", List.of(), 45, new BigDecimal("49.00"),
                true, "Folkemødet 2026", 7L, new BigDecimal("299.00"), true);
    }

    @Test
    void hiddenVideo_isNotFoundForGuests() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(hiddenDetails());

        mockMvc.perform(get("/videos/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void hiddenVideo_isStillShownToCustomersWithAccess() throws Exception {
        when(videoCatalogService.getVideoDetails(1L)).thenReturn(hiddenDetails());
        when(purchaseService.hasAccessToVideo("kunde@example.com", 1L)).thenReturn(true);

        mockMvc.perform(get("/videos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/videos/1/watch")));
    }
}
