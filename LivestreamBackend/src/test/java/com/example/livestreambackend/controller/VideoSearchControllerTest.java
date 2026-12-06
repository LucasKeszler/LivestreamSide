package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.VideoAccess;
import com.example.livestreambackend.dto.VideoSearchResult;
import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.VideoSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VideoSearchController.class)
@Import(SecurityConfig.class)
class VideoSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // The controller is tested on its own: the service is a mock, so no database is needed.
    @MockitoBean
    private VideoSearchService videoSearchService;

    @MockitoBean
    private PurchaseService purchaseService;

    @BeforeEach
    void noAccessByDefault() {
        when(purchaseService.getVideoAccess(any())).thenReturn(VideoAccess.none());
    }

    private VideoSearchResult klimadebat() {
        return new VideoSearchResult(1L, 10L, "Klimadebat", 2026, "Folkemødet 2026",
                List.of("Mette Hansen"), new BigDecimal("49.00"), true, "https://cdn.example/klima.jpg");
    }

    @Test
    void results_linkToTheVideosPage() throws Exception {
        when(videoSearchService.search("klima", null)).thenReturn(List.of(klimadebat()));

        mockMvc.perform(get("/search").param("q", "klima"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/videos/1\"")));
    }

    @Test
    void partialSearch_returnsOnlyTheResultList_forLiveSearchWhileTyping() throws Exception {
        when(videoSearchService.search("afs", null)).thenReturn(List.of(
                new VideoSearchResult(7L, 20L, "Afslutningsdebat 2025", 2025, "Folkemødet 2025",
                        List.of(), new BigDecimal("49.00"), true, null)));

        mockMvc.perform(get("/search").param("partial", "").param("q", "afs"))
                .andExpect(status().isOk())
                .andExpect(view().name("search :: results"))
                .andExpect(content().string(containsString("Afslutningsdebat 2025")))
                .andExpect(content().string(containsString("href=\"/videos/7\"")))
                // Only the list, not the whole page with header, form and footer
                .andExpect(content().string(not(containsString("<form"))))
                .andExpect(content().string(not(containsString("<footer"))));
    }

    @Test
    void result_showsThumbnail_orPlaceholderWithoutOne() throws Exception {
        when(videoSearchService.search("klima", null)).thenReturn(List.of(klimadebat()));
        when(videoSearchService.search("afs", null)).thenReturn(List.of(
                new VideoSearchResult(7L, 20L, "Afslutningsdebat 2025", 2025, "Folkemødet 2025",
                        List.of(), new BigDecimal("59.00"), false, null)));

        mockMvc.perform(get("/search").param("q", "klima"))
                .andExpect(content().string(containsString("src=\"https://cdn.example/klima.jpg\"")));
        mockMvc.perform(get("/search").param("q", "afs"))
                .andExpect(content().string(containsString("thumbnail-placeholder")));
    }

    @Test
    void wholeResultBox_isTheLink() throws Exception {
        when(videoSearchService.search("klima", null)).thenReturn(List.of(klimadebat()));

        mockMvc.perform(get("/search").param("q", "klima"))
                .andExpect(content().string(containsString("class=\"search-result\" href=\"/videos/1\"")));
    }

    @Test
    void partialSearch_isPublicForGuests_andShowsNoResultsMessage() throws Exception {
        when(videoSearchService.search("xyz", null)).thenReturn(List.of());

        mockMvc.perform(get("/search").param("partial", "").param("q", "xyz"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ingen videoer matcher")));
    }

    @Test
    void searchPage_loadsTheLiveSearchScript() throws Exception {
        mockMvc.perform(get("/search"))
                .andExpect(content().string(containsString("/js/search.js")));
    }

    @Test
    void search_isPublicForGuests() throws Exception {
        when(videoSearchService.search(null, null)).thenReturn(List.of(klimadebat()));

        mockMvc.perform(get("/search"))
                .andExpect(status().isOk())
                .andExpect(view().name("search"));
    }

    @Test
    void search_passesTextAndYearToService_andShowsResults() throws Exception {
        when(videoSearchService.search("klima", 2026)).thenReturn(List.of(klimadebat()));
        when(videoSearchService.getAvailableYears()).thenReturn(List.of(2026, 2025));

        mockMvc.perform(get("/search").param("q", "klima").param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("q", "klima"))
                .andExpect(model().attribute("year", 2026))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(containsString("Mette Hansen")));

        verify(videoSearchService).search("klima", 2026);
    }

    @Test
    void emptyYear_meansAllYears() throws Exception {
        mockMvc.perform(get("/search").param("q", "klima").param("year", ""))
                .andExpect(status().isOk());

        verify(videoSearchService).search("klima", null);
    }

    @Test
    void noResults_showsClearMessage() throws Exception {
        when(videoSearchService.search("findes ikke", null)).thenReturn(List.of());

        mockMvc.perform(get("/search").param("q", "findes ikke"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ingen videoer matcher din søgning")));
    }

    // --- Lock on the picture: same rule as the front page ---

    @Test
    void guest_seesALockAndThePrice_andTheResultLinksToTheDetailsPage() throws Exception {
        when(videoSearchService.search("klima", null)).thenReturn(List.of(klimadebat()));

        mockMvc.perform(get("/search").param("q", "klima"))
                .andExpect(content().string(containsString("class=\"lock-badge lock-badge-small\"")))
                .andExpect(content().string(containsString("49,00 kr.")))
                .andExpect(content().string(containsString("href=\"/videos/1\"")));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void boughtVideo_hasNoLockAndNoPrice_andLinksToThePlayer() throws Exception {
        when(videoSearchService.search("klima", null)).thenReturn(List.of(klimadebat()));
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(1L), Set.of()));

        mockMvc.perform(get("/search").param("q", "klima"))
                .andExpect(content().string(not(containsString("lock-badge"))))
                .andExpect(content().string(not(containsString("49,00 kr."))))
                .andExpect(content().string(containsString("class=\"search-result\" href=\"/videos/1/watch\"")));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void yearPass_removesTheLockOnlyForThatYearsVideos() throws Exception {
        when(videoSearchService.search("debat", null)).thenReturn(List.of(klimadebat(),
                new VideoSearchResult(7L, 20L, "Afslutningsdebat 2025", 2025, "Folkemødet 2025",
                        List.of(), new BigDecimal("59.00"), true, null)));
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(), Set.of(10L))); // year pass for Klimadebat's event

        String html = mockMvc.perform(get("/search").param("q", "debat"))
                .andReturn().getResponse().getContentAsString();

        assertEquals(1, html.split("class=\"lock-badge", -1).length - 1);
        assertTrue(html.contains("href=\"/videos/1/watch\""));
        assertTrue(html.contains("href=\"/videos/7\""));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void partialSearch_alsoShowsTheLocks() throws Exception {
        when(videoSearchService.search("klima", null)).thenReturn(List.of(klimadebat()));

        mockMvc.perform(get("/search").param("partial", "").param("q", "klima"))
                .andExpect(content().string(containsString("lock-badge")));
    }
}
